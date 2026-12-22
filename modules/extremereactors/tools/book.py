"""Converts the handbook of Extreme Reactors 2 (MIT) so that Patchouli alone can show it: the original uses page
components of ZeroCore. Statements that do not hold for this rewrite are corrected, and a Traditional Chinese
translation (book_zh.json) is added.
"""
import json, os, re

HERE = os.path.dirname(os.path.abspath(__file__))
NS = 'bigreactors'
MULTIBLOCKS = json.load(open(HERE + '/book_multiblocks.json', encoding='utf-8'))
EXTRA = json.load(open(HERE + '/book_extra.json', encoding='utf-8'))

# (part of the original text, what this rewrite says instead)
FIXES = [
    ('$(br2)Other mods or mod packs can add their own fluids or modify/remove the default ones.', ''),
    ('$(br)Other mods or mod packs can add their own moderators or modify/remove the default ones.', ''),
    ('$(br2)Other mods or mod packs can add their own Inductor Coils or modify/remove the default ones.', ''),
    ('$(br2)Other mods or mod packs can add their own reactants, fuel types and reactants source or modify/remove the default ones.', ''),
    ('$(br2)Other power systems can easily be supported by adding new types of Power Taps.', ''),
    ('Extreme Reactors register, by default, four reactants: the fuels named Yellorium and Blutonium and their associated wastes, Cyanite and Magentite.',
     'There are three fuels, Yellorium, Blutonium and Verderium, and each has its own waste: Cyanite, Magentite and Rossinite.'),
    ('The maximum size can be configured by players, mod pack creators or server admins in the config file of Extreme Reactors (up to 256 blocks).',
     'The maximum size is 32x48x32 blocks (external dimensions). It can be made smaller in the config file.'),
    ('The maximum size, up to 256 blocks, can be set by players, mod packs makers or server admins in the config file of Extreme Reactors.$(br2)Basic Turbines',
     'The maximum size is 32x32x32 blocks (external dimensions). It can be made smaller in the config file.$(br2)Reinforced Turbines'),
    ('The Solid Access Port is a quick solution to add fuel to your Reactor but, like every quick solution ever, it is not perfect and a small material loss is unavoidable.',
     'The Solid Access Port only moves whole ingots, so waste worth less than one ingot (1000 mB) stays inside the Reactor.'),
    ('Unlike with the Solid Access Port, there is no loss of material using the Fuel Injection Port.',
     'Unlike the Solid Access Port, the Fuel Injection Port can move any amount, not only whole ingots.'),
    ('Hover on a Blade in your inventory to see it\'s capacity.', 'It is 15 mB/t for a Basic Blade and 25 mB/t for a Reinforced one.'),
    ('bigreactors:reprocessor/reprocessing', 'bigreactors:reprocessor/howtobuild'),  # a page that does not exist
]
# These parts have a screen in this rewrite.
SCREENS = re.compile(r'part-(forgefluidport|fluidinjector)$')
USAGE = 'Part usage'
GHOST = 'In the world'
GHOST_TEXT = 'The eye shows this structure in the world, as a ghost. Right-click a block to put the ghost there. Click the eye again to remove it.'
LAYERS = 'The layers are drawn apart.'
PICTURE = {'bookfirstbasicreactor': LAYERS, 'bookreprocessor': 'The layers are drawn apart: the upper four on the left, the lower three on the right.',
           'bookfluidizer': LAYERS, 'bookenergizer': LAYERS}
# air between the layers and number of columns
LAYOUT = {'bookfirstbasicreactor': (2, 1), 'bookreprocessor': (1.4, 2), 'bookfluidizer': (2.4, 1), 'bookenergizer': (1.9, 1),
          'bookturbinerotor': (0, 1), 'bookturbinerotor_coil': (0, 1)}


class Book:
    def __init__(self, src, recipes):
        """recipes: ids of all recipes of the mod"""
        self.recipes = recipes
        self.root = src
        self.entries = [os.path.relpath(os.path.join(r, f), src + '/entries')[:-5]
                        for r, _, files in os.walk(src + '/entries') for f in files]
        self.used = set()

    def link(self, match, folder):
        target = match[1]
        if target.startswith('http'):
            return match[0]
        if target.split(':')[-1] in self.entries:
            return f'$(l:{NS}:{target.split(":")[-1]})'
        name = target.replace(':', '/').split('/')[-1]
        found = [e for e in self.entries if e == f'{folder}/{name}'] or [e for e in self.entries if e.split('/')[-1] == name]
        assert found, target
        return f'$(l:{NS}:{found[0]})'

    def text(self, value, folder):
        for old, new in FIXES:
            if old in value:
                self.used.add(old)
                value = value.replace(old, new)
        value = re.sub(r'\$\(l:([^)]+)\)', lambda m: self.link(m, folder), value)
        return re.sub(r'(\$\(br2?\)|\s)+$', '', value)

    def crafting(self, ids, text=None):
        """Many reinforced parts have one recipe for packs with steel and one for packs without."""
        pairs = []
        for recipe in ids:
            path = recipe.split(':')[1].replace('_uranium', '_yellorium')
            alt = path.replace('fuelrod_', 'fuelrod_alt_') if 'fuelrod_' in path else path + '_alt'
            assert path in self.recipes, path
            pairs.append((path, alt if alt in self.recipes else None))
        if len(pairs) == 2 and not pairs[0][1] and not pairs[1][1]:
            pages = [{'type': 'patchouli:crafting', 'recipe': f'{NS}:{pairs[0][0]}', 'recipe2': f'{NS}:{pairs[1][0]}'}]
            return pages + ([{'type': 'patchouli:text', 'title': USAGE, 'text': text}] if text else [])
        pages = []
        for path, alt in pairs:
            page = {'type': 'patchouli:crafting', 'recipe': f'{NS}:{path}'}
            if alt:
                page['recipe2'] = f'{NS}:{alt}'
            pages.append(page)
        if text:
            pages[-1]['text'] = text
        return pages

    def page(self, page, entry):
        folder = entry.split('/')[0]
        page = {k: self.text(v, folder) if k.lower().endswith('text') else v for k, v in page.items()}
        usage = page.get('usage.text') or (page['type'].endswith('part_usage') and page.get('text'))
        if usage and SCREENS.search(entry):
            usage = usage.replace('$(l)Graphical interface:$() no', '$(l)Graphical interface:$() yes')
        kind = page['type'].split(':')[-1]
        if kind == 'text':
            return [{'type': 'patchouli:text', 'text': page['text']}]
        if kind == 'spotlight':
            return [{**page, 'type': 'patchouli:spotlight'}]
        if kind == 'spotlight-item':
            return [{'type': 'patchouli:spotlight', 'item': page['spotlightItem'] + ',' + page['smallItem'], 'text': page['spotlightText']}]
        if kind == 'spotlight-smelting':
            return [{'type': 'patchouli:spotlight', 'item': page['spotlightItem'], 'text': page['spotlightText']},
                    {'type': 'patchouli:smelting', 'recipe': page['recipe']}]
        if kind == 'zcmultiblock':
            name = page['multiblock_id'].split(':')[1]
            return [{'type': 'patchouli:image', 'images': [f'{NS}:textures/gui/guide/{name}.png'], 'border': True, 'text': PICTURE.get(name, '')}]
        if kind == 'part_usage':
            return [{'type': 'patchouli:text', 'title': USAGE, 'text': usage}]
        if kind == 'crafting1x':
            return self.crafting([page['recipe1'], page['recipe2']])
        if kind == 'crafting-text':
            return self.crafting([page['recipe']], page['text'])
        if kind == 'crafting-part_usage':
            return self.crafting([page['crafting.recipe1']], usage)
        raise ValueError(page['type'])

    def english(self):
        """{relative path: file}"""
        files = {}
        for name in sorted(os.listdir(self.root + '/categories')):
            data = json.load(open(f'{self.root}/categories/{name}', encoding='utf-8'))
            data['description'] = self.text(data['description'], name.split('-')[0].split('.')[0])
            files['categories/' + name[:-5]] = data
        for entry in sorted(self.entries):
            data = json.load(open(f'{self.root}/entries/{entry}.json', encoding='utf-8'))
            data['pages'] = [new for old in data['pages'] for new in self.page(old, entry)]
            shown = [p['images'][0].split('/')[-1][:-4] for p in data['pages'] if 'images' in p]
            if shown:  # the last one is the most complete one
                data['pages'].append({'type': 'patchouli:multiblock', 'name': GHOST, 'multiblock': MULTIBLOCKS[shown[-1]], 'text': GHOST_TEXT})
            data['pages'] += EXTRA['pages'].get(entry, [])
            if 'mekanism' in entry:
                data['flag'] = 'mod:mekanism'
                next(p for p in data['pages'] if p['type'] == 'patchouli:crafting')['title'] = data['name']  # the block's is too long
            files['entries/' + entry] = data
        files.update(EXTRA['files'])
        missing = [old for old, new in FIXES if old != new and old not in self.used]
        assert not missing, missing
        return files


def strings(data):
    """The places of a file that hold text to translate."""
    for key in ('name', 'description'):
        if key in data:
            yield data, key
    for page in data.get('pages', []):
        for key in ('title', 'text') if page['type'] != 'patchouli:multiblock' else ('name', 'text'):
            if page.get(key):
                yield page, key


def chinese(files, zh):
    files = json.loads(json.dumps(files))
    for path, data in files.items():
        texts = iter(zh['texts'].get(path, []))
        for holder, key in strings(data):
            value = holder[key]
            if value in zh['names']:
                holder[key] = zh['names'][value]
            elif value.startswith('$(l)Mandatory:$()'):
                parts = []
                for part in value.split('$(br)'):
                    label, rest = part.split('$() ', 1)
                    parts.append(zh['usage'][label[4:]].join(('$(l)', '$() ')) + zh['usage'][re.sub(r'\$\(l:[^)]*\)', '$(l:)', rest)])
                    links = re.findall(r'\$\(l:[^)]*\)', rest)
                    for link in links:
                        parts[-1] = parts[-1].replace('$(l:)', link, 1)
                holder[key] = '$(br)'.join(parts)
            else:
                new = next(texts, None)
                assert new, (path, value)
                assert sorted(re.findall(r'\$\(l:[^)]*\)', value)) == sorted(re.findall(r'\$\(l:[^)]*\)', new)), (path, value, new)
                holder[key] = new
        assert next(texts, None) is None, path
    return files
