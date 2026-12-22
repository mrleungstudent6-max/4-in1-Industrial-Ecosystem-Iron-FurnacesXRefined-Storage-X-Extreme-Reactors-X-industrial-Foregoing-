"""Draws the pictures of the multiblocks for the handbook from the block models of the mod: seen from the south-east, the
layers of a machine pulled apart. Patchouli draws multiblocks itself, but its 26.1 beta cuts everything off that is larger
than two or three blocks.
"""
import json, math, os, re
import numpy as np
from PIL import Image

SIZE = 400  # Patchouli shows 200 of 256 pixels; drawn at twice that
SAMPLES = 3
CUBE = [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#' + f} for f in ('up', 'down', 'north', 'south', 'west', 'east')}}]
VANILLA = {'minecraft:block/cube': {'elements': CUBE}, 'minecraft:block/block': {},
           'minecraft:block/cube_all': {'elements': CUBE, 'textures': {f: '#all' for f in ('up', 'down', 'north', 'south', 'west', 'east')}},
           'minecraft:block/cube_column': {'elements': CUBE, 'textures': {**{f: '#end' for f in ('up', 'down')}, **{f: '#side' for f in ('north', 'south', 'west', 'east')}}}}
LIGHT = {0: 0.62, 1: 1.0, 2: 0.82}
VIEW = np.array([[math.cos(math.pi / 6), 0, -math.cos(math.pi / 6)], [0.5, -1, 0.5], [1, 1, 1]])  # right, down, towards the eye


class Pictures:
    def __init__(self, assets):
        self.assets = assets
        self.textures = {}

    def load(self, kind, name):
        name = name if ':' in name else 'minecraft:' + name
        if kind == 'models' and name in VANILLA:
            return VANILLA[name]
        space, path = name.split(':')
        return json.load(open(f'{self.assets}/{space}/{kind}/{path}.json', encoding='utf-8'))

    def texture(self, name):
        if name not in self.textures and 'glass' in name:  # its texture can hardly be seen when small: a pale pane with a border
            pane = np.zeros((16, 16, 4))
            pane[:] = (120, 135, 145, 255)
            pane[1:-1, 1:-1] = (214, 232, 238, 255)
            self.textures[name] = pane
        if name not in self.textures:
            space, path = name.split(':')
            image = Image.open(f'{self.assets}/{space}/textures/{path}.png').convert('RGBA')
            self.textures[name] = np.asarray(image.crop((0, 0, image.width, image.width)), float)
        return self.textures[name]

    def model(self, name):
        elements, textures = None, {}
        while name:
            data = self.load('models', name)
            textures = {**data.get('textures', {}), **textures}
            elements = elements or data.get('elements')
            name = data.get('parent')
        return elements or [], textures

    def quads(self, block):
        """[(corner, edge u, edge v, texture)], the block being the cube from 0 to 1"""
        name, props = re.fullmatch(r'([^\[]+)(?:\[(.*)\])?', block).groups()
        wanted = {'assembled=false', 'spinning=false', *(props or '').split(',')} - {''}
        variants = self.load('blockstates', name)['variants']
        names = {p.split('=')[0] for p in wanted}
        found = next(v for k, v in variants.items() if all(p in wanted or p.split('=')[0] not in names for p in k.split(',') if p))
        found = found[0] if isinstance(found, list) else found
        elements, textures = self.model(found['model'])
        turn = rotation(1, -found.get('y', 0)) @ rotation(0, -found.get('x', 0))
        result = []
        for element in elements:
            a, b = np.array(element['from'], float) / 16, np.array(element['to'], float) / 16
            spin, origin = np.eye(3), np.zeros(3)
            if 'rotation' in element:
                r = element['rotation']
                spin, origin = rotation('xyz'.index(r['axis']), r['angle']), np.array(r['origin'], float) / 16
            for side, face in element['faces'].items():
                texture = face['texture']
                while texture.startswith('#'):
                    texture = textures[texture[1:]]
                # upper left corner, upper right corner, lower left corner of the picture on this side
                corners = {'up': ('aba', 'bba', 'abb'), 'down': ('aab', 'bab', 'aaa'), 'north': ('bba', 'aba', 'baa'),
                           'south': ('abb', 'bbb', 'aab'), 'west': ('aba', 'abb', 'aaa'), 'east': ('bbb', 'bba', 'bab')}[side]
                p, q, s = (np.array([(a if c in 'aA' else b)[i] for i, c in enumerate(corner)]) for corner in corners)
                x0, y0, x1, y1 = face.get('uv') or {'up': (a[0], a[2], b[0], b[2]), 'down': (a[0], 1 - b[2], b[0], 1 - a[2]),
                                                   'north': (1 - b[0], 1 - b[1], 1 - a[0], 1 - a[1]), 'south': (a[0], 1 - b[1], b[0], 1 - a[1]),
                                                   'west': (a[2], 1 - b[1], b[2], 1 - a[1]), 'east': (1 - b[2], 1 - b[1], 1 - a[2], 1 - a[1])}[side]
                uv = np.array([x0, y0, x1, y1], float) / (16 if 'uv' in face else 1)
                p, q, s = (turn @ (spin @ (c - origin) + origin - 0.5) + 0.5 for c in (p, q, s))
                result.append((p, q - p, s - p, self.texture(texture), uv, face.get('rotation', 0)))
        return result

    def draw(self, multiblock, gap, columns=1):
        """gap: air between two layers, in blocks"""
        pattern, mapping = multiblock['pattern'], multiblock['mapping']
        per_column, quads = math.ceil(len(pattern) / columns), []
        known = {k: self.quads(v) for k, v in mapping.items()}
        for i, layer in enumerate(pattern):
            up, column = -(i % per_column) * (1 + gap), i // per_column
            side = column * (len(layer) + 1)
            for x, row in enumerate(layer):
                for z, char in enumerate(row):
                    # a step to the right of the picture is one block of x and one of -z
                    quads += [(p + (x + side, up, z - side), *rest) for p, *rest in known.get(char, [])]
        flat = np.array([VIEW @ c for p, u, v, *_ in quads for c in (p, p + u, p + v, p + u + v)])
        low, high = flat[:, :2].min(0), flat[:, :2].max(0)
        size = SIZE * SAMPLES
        scale = (size - 12 * SAMPLES) / (high - low).max()
        shift = size / 2 - (low + high) / 2 * scale
        color, depth = np.zeros((size, size, 4)), np.full((size, size), -1e9)
        for p, u, v, texture, uv, turned in quads:
            normal = np.cross(v, u)
            if (VIEW[2] @ normal) <= 1e-9:
                continue
            o, du, dv = VIEW @ p, VIEW @ u, VIEW @ v
            o2, m = o[:2] * scale + shift, np.stack([du[:2], dv[:2]], 1) * scale
            if abs(np.linalg.det(m)) < 1e-6:
                continue
            box = np.array([o2, o2 + m[:, 0], o2 + m[:, 1], o2 + m.sum(1)])
            (x0, y0), (x1, y1) = np.floor(box.min(0)).astype(int), np.ceil(box.max(0)).astype(int)
            ys, xs = np.mgrid[y0:y1, x0:x1]
            st = np.linalg.inv(m) @ np.stack([xs.ravel() + 0.5 - o2[0], ys.ravel() + 0.5 - o2[1]])
            s, t = st
            inside = (s >= 0) & (s < 1) & (t >= 0) & (t < 1)
            z = o[2] + du[2] * s + dv[2] * t
            for _ in range(turned // 90):
                s, t = t, 1 - s
            n = texture.shape[0]
            texel = texture[np.clip((uv[1] + (uv[3] - uv[1]) * t) * n, 0, n - 1).astype(int), np.clip((uv[0] + (uv[2] - uv[0]) * s) * n, 0, n - 1).astype(int)]
            ys, xs = ys.ravel(), xs.ravel()
            use = inside & (texel[:, 3] > 25) & (z > depth[ys, xs])
            ys, xs = ys[use], xs[use]
            color[ys, xs, :3] = texel[use, :3] * LIGHT[int(np.abs(normal).argmax())]
            color[ys, xs, 3] = 255
            depth[ys, xs] = z[use]
        color = color.reshape(SIZE, SAMPLES, SIZE, SAMPLES, 4)
        alpha = color[..., 3].mean((1, 3))
        rgb = color[..., :3].sum((1, 3)) / np.maximum(alpha * SAMPLES ** 2 / 255, 1e-9)[..., None]
        page = np.zeros((512, 512, 4), np.uint8)
        page[:SIZE, :SIZE] = np.dstack([np.clip(rgb * 1.08, 0, 255), alpha]).round()
        return Image.fromarray(page)


def rotation(axis, degrees):
    c, s = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
    m = np.eye(3)
    i, j = (axis + 1) % 3, (axis + 2) % 3
    m[i, i], m[i, j], m[j, i], m[j, j] = c, -s, s, c
    return m
