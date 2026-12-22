#!/usr/bin/env python3
"""Converts the assets and data of Extreme Reactors 2 (MIT, (c) ZeroNoRyouki and contributors) from their
Minecraft 1.21.1 layout to 26.1.2 and writes the block states of this rewrite.

    convert_resources.py <checkout of ZeroNoRyouki/ExtremeReactors2, branch 1.21> <resources output folder>
"""
import json, os, re, shutil, sys

SRC, OUT = sys.argv[1], sys.argv[2]
GEN, MAIN = SRC + '/src/generated/resources', SRC + '/src/main/resources'
NS = 'bigreactors'


def load(path):
    with open(path, encoding='utf-8') as f:
        return json.load(f)


def save(rel, data):
    path = os.path.join(OUT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')


def copy_tree(src, rel, keep=lambda p: True):
    for root, _, files in os.walk(src):
        for name in files:
            path = os.path.join(root, name)
            inner = os.path.relpath(path, src)
            if keep(inner):
                target = os.path.join(OUT, rel, inner)
                os.makedirs(os.path.dirname(target), exist_ok=True)
                shutil.copyfile(path, target)


shutil.rmtree(os.path.join(OUT, 'assets'), ignore_errors=True)
shutil.rmtree(os.path.join(OUT, 'data'), ignore_errors=True)

# --- assets ---------------------------------------------------------------------------------------------------------
A = f'assets/{NS}'
copy_tree(f'{MAIN}/{A}/textures', f'{A}/textures', lambda p: not re.search(r'^book|gui/jei', p))
copy_tree(f'{MAIN}/{A}/models/block', f'{A}/models/block')
copy_tree(f'{GEN}/{A}/models/block', f'{A}/models/block')
copy_tree(f'{MAIN}/{A}/blockstates', f'{A}/blockstates')
save('assets/minecraft/atlases/blocks.json', {'sources': [
    {'type': 'minecraft:single', 'resource': f'{NS}:fluid/fluid.fuelcolumn.{s}'} for s in ('still', 'flowing')]})

ROT = {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}
MODELS = os.path.join(OUT, A, 'models/block')


def model_texture(folder, name):
    textures = load(f'{MODELS}/{folder}/{name}.json')['textures']
    return textures.get('all') or next(iter(textures.values()))


def front(folder, name):
    """A cube with the given device on its north side and plating everywhere else."""
    save(f'{A}/models/block/{folder}/front/{name}.json', {'parent': 'minecraft:block/cube', 'textures': {
        'north': model_texture(folder, name), 'particle': model_texture(folder, 'assembledplating'),
        **{side: model_texture(folder, 'assembledplating') for side in ('south', 'east', 'west', 'up', 'down')}}})
    return f'{NS}:block/{folder}/front/{name}'


def variants(block, table):
    save(f'{A}/blockstates/{block}.json', {'variants': table})


def device(block, folder, loose, assembled):
    """assembled: {extra properties: model name}"""
    table = {}
    for extra, name in assembled.items():
        model = front(folder, name)
        tail = ',' + extra if extra else ''
        for side, rotation in ROT.items():
            table[f'assembled=true,facing={side}{tail}'] = {'model': model, **rotation}
            table[f'assembled=false,facing={side}{tail}'] = {'model': f'{NS}:block/{folder}/{loose}'}
    variants(block, table)


def casing(block, folder):
    names = sorted(n[:-5] for n in os.listdir(f'{MODELS}/{folder}') if re.match(r'casing_\d\d_', n))
    assert len(names) == 22
    variants(block, {f'shape={i}': {'model': f'{NS}:block/{folder}/{n}'} for i, n in enumerate(names)})


def glass(block, folder, source):
    table = {}
    for key, value in load(f'{GEN}/{A}/blockstates/{source}.json')['variants'].items():
        shape = key.split('=')[1]
        letters = {'none': '', 'all': 'dunswe'}.get(shape, shape.split('_')[-1])
        bits = sum(1 << 'dunswe'.index(c) for c in letters)
        table[f'sides={bits}'] = value
    assert len(table) == 64, len(table)
    variants(block, table)


def io(folder, block, name_in, name_out, loose):
    device(block, folder, loose, {
        'linked=false,output=false': name_in, 'linked=true,output=false': name_in + '_connected',
        'linked=false,output=true': name_out, 'linked=true,output=true': name_out + '_connected'})


def controller(block, folder):
    device(block, folder, 'controller', {'active=false': 'controller_off', 'active=true': 'controller_on'})


for tier in ('basic', 'reinforced'):
    for kind in ('reactor', 'turbine'):
        folder, pre = f'{kind}/{tier}', f'{tier}_{kind}'
        casing(pre + 'casing', folder)
        glass(pre + 'glass', folder, pre + 'glass')
        controller(pre + 'controller', folder)
        for mode in ('active', 'passive'):
            device(f'{pre}powertapfe_{mode}', folder, f'powertap_fe_{mode}', {'': f'powertap_fe_{mode}'})
            if kind == 'turbine' or tier == 'reinforced':
                stem = f'fluidport_forge_{mode}'
                cold, hot = stem + '_cold', stem + '_hot'
                # Reactors take coolant in and give vapor out, turbines the other way round.
                io(folder, f'{pre}{stem}', *((cold, hot, cold) if kind == 'reactor' else (hot, cold, hot)))
        device(f'{pre}redstoneport', folder, 'redstoneport', {'lit=false': 'redstoneport', 'lit=true': 'redstoneport_on'})
        device(f'{pre}chargingportfe', folder, 'charging', {'': 'charging'})
    folder, pre = f'reactor/{tier}', f'{tier}_reactor'
    device(pre + 'controlrod', folder, 'controlrod', {'': 'controlrod'})
    io(folder, pre + 'solidaccessport', 'accessport_solid_in', 'accessport_solid_out', 'accessport_solid_in')
    shutil.copyfile(f'{GEN}/{A}/blockstates/{pre}fuelrod.json', f'{OUT}/{A}/blockstates/{pre}fuelrod.json')
    folder, pre = f'turbine/{tier}', f'{tier}_turbine'
    device(pre + 'creativesteamgenerator', folder, 'creative_steam_generator', {'': 'creative_steam_generator'})
    device(pre + 'rotorbearing', folder, 'bearing', {'': 'bearing'})
    for part in ('shaft', 'blade'):
        table = {}
        for key, value in load(f'{GEN}/{A}/blockstates/{pre}rotor{part}.json')['variants'].items():
            shape = key.split('=')[1]
            if shape != 'hidden':
                table[f'shape={shape},spinning=false'] = value
                table[f'shape={shape},spinning=true'] = {'model': f'{NS}:block/transparentblock'}
        variants(f'{pre}rotor{part}', table)
for kind in ('reactor', 'turbine'):
    device(f'reinforced_{kind}computerport', f'{kind}/reinforced', 'computerport', {'': 'computerport_connected'})
device('reinforced_reactorfluidport_mekanism_passive', 'reactor/reinforced', 'fluidport_mekanism_passive_cold', {
    'linked=false': 'fluidport_mekanism_passive_hot', 'linked=true': 'fluidport_mekanism_passive_hot_connected'})
io('reactor/reinforced', 'reinforced_reactorfluidaccessport', 'accessport_fluid_in', 'accessport_fluid_out', 'accessport_fluid_in')
device('reinforced_reactorcreativewatergenerator', 'reactor/reinforced', 'creative_water_generator', {'': 'creative_water_generator'})

for kind, injectors in (('reprocessor', ('wasteinjector', 'fluidinjector', 'outputport')),
                        ('fluidizer', ('solidinjector', 'fluidinjector', 'outputport'))):
    casing(kind + 'casing', kind)
    glass(kind + 'glass', kind, kind + 'glass')
    controller(kind + 'controller', kind)
    device(kind + 'powerport', kind, 'powerport', {'': 'powerport'})
    for name in injectors:
        device(kind + name, kind, name, {'linked=false': name, 'linked=true': name + '_connected'})
device('reprocessorcollector', 'reprocessor', 'collector', {'': 'collector'})
casing('energizercasing', 'energizer')
controller('energizercontroller', 'energizer')
device('energizerchargingportfe', 'energizer', 'charging', {'': 'charging_assembled'})
device('energizercomputerport', 'energizer', 'computerport', {'': 'computerport_assembled_connected'})
for name in ('powerportfe', 'powerportfe_active'):
    io('energizer', 'energizer' + name, name + '_assembled_input', name + '_assembled_output', name + '_input')

METALS = ('yellorium', 'cyanite', 'blutonium', 'magentite', 'graphite', 'ludicrite', 'ridiculite', 'inanite', 'insanite')
SIMPLE = [m + '_block' for m in METALS] + ['raw_yellorium_block', 'energizercell', 'yellorite_ore',
                                           'deepslate_yellorite_ore', 'anglesite_ore', 'benitoite_ore']
for block in SIMPLE:
    shutil.copyfile(f'{GEN}/{A}/blockstates/{block}.json', f'{OUT}/{A}/blockstates/{block}.json')

# The original registers the status display but never finished it: it has no model, no recipe and no function.
states = load(f'{OUT}/{A}/blockstates/energizercontroller.json')['variants']
save(f'{A}/blockstates/energizerstatus.json', {'variants': {
    key.replace(',active=false', ''): {k: v.replace('controller_off', 'status').replace('controller', 'status') if k == 'model' else v
                                       for k, v in value.items()}
    for key, value in states.items() if 'active=false' in key}})
for name, target in (('controller', 'status'), ('front/controller_off', 'front/status')):
    model = json.dumps(load(f'{OUT}/{A}/models/block/energizer/{name}.json'))
    save(f'{A}/models/block/energizer/{target}.json',
         json.loads(re.sub(r'textures?/?block/energizer/controller\w*|block/energizer/controller\w*', 'block/energizer/status', model)))
shutil.copyfile(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'status.png'), f'{OUT}/{A}/textures/block/energizer/status.png')
save(f'data/{NS}/recipe/energizer/status.json', {
    'type': 'minecraft:crafting_shaped', 'category': 'building',
    'key': {'C': f'{NS}:energizercasing', 'D': 'minecraft:glowstone_dust', 'G': '#c:glass_panes', 'R': 'minecraft:redstone'},
    'pattern': ['CGC', 'DRD', 'CGC'], 'result': {'count': 1, 'id': f'{NS}:energizerstatus'}})

# These items are named differently from their blocks in the original.
ITEM_NAMES = {'energizerpowerportfe': 'energizerpowerport_fe', 'energizerpowerportfe_active': 'energizerpowerport_fe_active',
              'energizerchargingportfe': 'energizerchargingport_fe'}
FLUIDS = ('steam', 'yellorium', 'cyanite', 'blutonium', 'magentite', 'verderium', 'rossinite', 'cryomisi', 'tangerium', 'redfrigium')
for name in sorted(os.listdir(f'{OUT}/{A}/blockstates')):
    block = name[:-5]
    if block == 'steam' or block.endswith('_fluid'):
        continue
    item = ITEM_NAMES.get(block, block)
    source = f'{GEN}/{A}/models/item/{item}.json'
    if os.path.exists(source):
        model = load(source)
    else:  # the loose look of the block, or the single one there is
        states = load(f'{OUT}/{A}/blockstates/{name}')['variants']
        first = next((v for k, v in states.items() if 'assembled=false' in k), next(iter(states.values())))
        model = {'parent': first['model']}
    save(f'{A}/models/item/{item}.json', model)
    save(f'{A}/items/{item}.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:item/{item}'}})
for item in [m + '_ingot' for m in METALS] + ['raw_yellorium', 'anglesite_crystal', 'benitoite_crystal', 'energycore', 'wrench']:
    parent = 'handheld' if item == 'wrench' else 'generated'
    save(f'{A}/models/item/{item}.json', {'parent': f'minecraft:item/{parent}', 'textures': {'layer0': f'{NS}:item/{item}'}})
    save(f'{A}/items/{item}.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:item/{item}'}})
for fluid in FLUIDS:
    save(f'{A}/items/{fluid}_bucket.json', {'model': {'type': 'neoforge:fluid_container', 'fluid': f'{NS}:{fluid}', 'textures': {
        'base': 'minecraft:item/bucket', 'fluid': 'neoforge:item/mask/bucket_fluid'}}})

# --- languages ------------------------------------------------------------------------------------------------------
HERE = os.path.dirname(os.path.abspath(__file__))
extra = {code: {k if k.startswith('bigreactors.') else f'gui.bigreactors.rewrite.{k}': v for k, v in lang.items()} for code, lang in load(HERE + '/extra_lang.json').items()}
for name in sorted(os.listdir(f'{MAIN}/{A}/lang')):
    lang = {k: v for k, v in load(f'{MAIN}/{A}/lang/{name}').items()
            if k != '_comment' and not re.search(r'patchouli|erguide', k)}
    code = name[:-5]
    if code == 'zh_cn':
        from opencc import OpenCC
        simplified = OpenCC('s2hk').convert
        convert = lambda text: simplified(text).replace('調節劑', '慢化劑')  # the word of the handbook
        save(f'{A}/lang/zh_tw.json', {**{k: convert(v) for k, v in lang.items()}, **extra['zh_tw']})
        save(f'{A}/lang/zh_hk.json', {**{k: convert(v) for k, v in lang.items()}, **extra['zh_tw']})
    save(f'{A}/lang/{name}', {**lang, **extra['en_us']})


# --- data -----------------------------------------------------------------------------------------------------------
def ingredient(value):
    if isinstance(value, list):
        return [ingredient(v) for v in value]
    if set(value) == {'item'}:
        return value['item']
    if set(value) == {'tag'}:
        return '#' + value['tag']
    raise ValueError(value)


def recipe(data):
    kind = data['type'].split(':')[1]
    if kind == 'crafting_shaped':
        data['key'] = {k: ingredient(v) for k, v in data['key'].items()}
    elif kind == 'crafting_shapeless':
        data['ingredients'] = [ingredient(v) for v in data['ingredients']]
    elif kind in ('smelting', 'blasting'):
        data['ingredient'] = ingredient(data['ingredient'])
    elif data['type'].startswith(NS):
        for key in ('waste', 'fluid', 'ingredient', 'ingredient1', 'ingredient2'):
            if key in data:
                v = data[key]
                data[key] = ({'ingredient': v['id'], 'amount': v['amount']} if 'id' in v
                             else {'ingredient': ingredient(v['ingredient']), 'count': v['count']})
    else:
        raise ValueError(data['type'])
    return data


D = f'data/{NS}'
kept = set()
for root, _, files in os.walk(f'{GEN}/{D}/recipe'):
    for name in files:
        rel = os.path.relpath(os.path.join(root, name), f'{GEN}/{D}/recipe')
        save(f'{D}/recipe/{rel}', recipe(load(os.path.join(root, name))))
        kept.add(f'{NS}:{rel[:-5]}')
for root, _, files in os.walk(f'{GEN}/{D}/advancement'):
    for name in files:
        data = load(os.path.join(root, name))
        if set(data.get('rewards', {}).get('recipes', [])) <= kept:
            save(f'{D}/advancement/' + os.path.relpath(os.path.join(root, name), f'{GEN}/{D}/advancement'), data)
for root, _, files in os.walk(f'{GEN}/{D}/loot_table'):
    for name in files:
        rel = os.path.relpath(os.path.join(root, name), f'{GEN}/{D}/loot_table')
        table = load(os.path.join(root, name))
        for pool in table['pools']:
            for entry in pool['entries']:
                # Item components of the original code; the blocks of this rewrite drop what they hold instead.
                if 'minecraft:copy_components' in [f['function'] for f in entry.get('functions', [])]:
                    del entry['functions']
        save(f'{D}/loot_table/{rel}', table)
        if name == 'reinforced_reactorfluidport_forge_passive.json':  # the original has no table for the port for Mekanism either
            save(f'{D}/loot_table/blocks/reinforced_reactorfluidport_mekanism_passive.json',
                 json.loads(json.dumps(table).replace('fluidport_forge', 'fluidport_mekanism')))
        if name == 'energizerpowerportfe.json':  # the original has no table for the active port, so it drops nothing
            save(f'{D}/loot_table/blocks/energizerpowerportfe_active.json',
                 json.loads(json.dumps(table).replace('powerport_fe', 'powerport_fe_active').replace('powerportfe', 'powerportfe_active')))


def tags(src, rel):
    for root, _, files in os.walk(src):
        for name in files:
            data = load(os.path.join(root, name))
            values = data['values'] = [v for v in dict.fromkeys(json.dumps(v) for v in data['values'])
                                       if not re.search(r'erguide', v)]
            data['values'] = [json.loads(v) for v in values]
            if data['values']:
                save(f'{rel}/' + os.path.relpath(os.path.join(root, name), src), data)


tags(f'{GEN}/{D}/tags', f'{D}/tags')
tags(f'{GEN}/data/c/tags', 'data/c/tags')
tags(f'{GEN}/data/minecraft/tags', 'data/minecraft/tags')

W = f'{D}/worldgen'
copy_tree(f'{MAIN}/{W}/configured_feature', f'{W}/configured_feature')
for name in os.listdir(f'{MAIN}/{W}/placed_feature'):
    data = load(f'{MAIN}/{W}/placed_feature/{name}')
    for step in data['placement']:
        if 'count' in step:
            step['count'] = step['count']['value']
        if 'height' in step:
            for end in ('min_inclusive', 'max_inclusive'):
                step['height'][end] = {'absolute': step['height'][end]['absolute']}
    save(f'{W}/placed_feature/{name}', data)
for name in os.listdir(f'{MAIN}/{D}/neoforge/biome_modifier'):
    data = load(f'{MAIN}/{D}/neoforge/biome_modifier/{name}')
    save(f'{D}/neoforge/biome_modifier/{name}', {'type': 'neoforge:add_features', 'biomes': data['biomes'],
                                                 'features': data['feature'], 'step': 'underground_ores'})
copy_tree(f'{MAIN}/{D}/tags/blocks', f'{D}/tags/block')

# --- handbook, shown by Patchouli -----------------------------------------------------------------------------------
sys.path.insert(0, HERE)
import book

import book_pictures

pictures = book_pictures.Pictures(f'{OUT}/assets')
os.makedirs(f'{OUT}/{A}/textures/gui/guide', exist_ok=True)
for name, content in book.MULTIBLOCKS.items():
    pictures.draw(content, *book.LAYOUT[name]).save(f'{OUT}/{A}/textures/gui/guide/{name}.png', optimize=True)
guide = book.Book(f'{MAIN}/{A}/patchouli_books/erguide/en_us', {r.split(':')[1] for r in kept} | {'energizer/status'})
english = guide.english()
translated = book.chinese(english, load(HERE + '/book_zh.json'))
for code, files in (('en_us', english), ('zh_tw', translated), ('zh_hk', translated)):
    for name, content in files.items():
        save(f'{A}/patchouli_books/erguide/{code}/{name}.json', content)
save(f'{D}/patchouli_books/erguide/book.json', {
    **load(f'{MAIN}/{D}/patchouli_books/erguide/book.json'), 'name': 'gui.bigreactors.rewrite.book.name',
    'landing_text': 'gui.bigreactors.rewrite.book.landing', 'version': '1', 'creative_tab': f'{NS}:general', 'i18n': True,
    'text_overflow_mode': 'resize'})
os.makedirs(f'{OUT}/{A}/textures/item', exist_ok=True)
shutil.copyfile(f'{MAIN}/{A}/textures/book/erguide/book.png', f'{OUT}/{A}/textures/item/erguide.png')
save(f'{A}/models/item/erguide.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}:item/erguide'}})
save(f'{A}/items/erguide.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:item/erguide'}})
