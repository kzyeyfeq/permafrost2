import json, os, random, copy
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, 'data')
ROOT = os.path.normpath(os.path.join(HERE, '..', 'src', 'main', 'resources'))
MOD = 'permafrost'

def w(path, data, raw=False):
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, 'w', encoding='utf-8') as f:
        f.write(data if raw else json.dumps(data, indent=2, ensure_ascii=False))

# ---------------------------------------------------------------- textures
def tex_path(kind, name):
    p = os.path.join(ROOT, f'assets/{MOD}/textures/{kind}/{name}.png')
    os.makedirs(os.path.dirname(p), exist_ok=True)
    return p

def noisy(base, var, seed, size=16):
    r = random.Random(seed)
    img = Image.new('RGBA', (size, size))
    for y in range(size):
        for x in range(size):
            d = r.randint(-var, var)
            img.putpixel((x, y), (max(0, min(255, base[0]+d)), max(0, min(255, base[1]+d)), max(0, min(255, base[2]+d)), 255))
    return img

def frost(img, seed, amount=0.12):
    r = random.Random(seed)
    for y in range(img.height):
        for x in range(img.width):
            if img.getpixel((x, y))[3] == 0: continue
            if r.random() < amount:
                c = r.choice([(225, 240, 250), (200, 225, 242), (240, 248, 255)])
                img.putpixel((x, y), c + (255,))
    return img

def blobs(img, color, seed, count, radius=2):
    r = random.Random(seed)
    for _ in range(count):
        cx, cy = r.randint(1, img.width-2), r.randint(1, img.height-2)
        for dy in range(-radius, radius+1):
            for dx in range(-radius, radius+1):
                if dx*dx + dy*dy <= radius*radius and r.random() < 0.85:
                    x, y = cx+dx, cy+dy
                    if 0 <= x < img.width and 0 <= y < img.height:
                        d = r.randint(-12, 12)
                        img.putpixel((x, y), (max(0, min(255, color[0]+d)), max(0, min(255, color[1]+d)), max(0, min(255, color[2]+d)), 255))
    return img

STONE = (122, 128, 138)
DIRT = (104, 82, 62)

# blocks
frost(noisy(DIRT, 14, 1), 11, 0.16).save(tex_path('block', 'frozen_dirt'))
frost(noisy(STONE, 12, 2), 12, 0.12).save(tex_path('block', 'frozen_stone'))
frost(blobs(noisy(STONE, 12, 3), (30, 30, 34), 21, 5, 2), 13, 0.08).save(tex_path('block', 'frozen_coal_ore'))
frost(blobs(noisy(STONE, 12, 4), (176, 128, 96), 22, 5, 2), 14, 0.08).save(tex_path('block', 'frozen_iron_ore'))

# log: side with vertical streaks, top with rings
side = Image.new('RGBA', (16, 16))
r = random.Random(5)
col = [r.randint(-18, 18) for _ in range(16)]
for x in range(16):
    for y in range(16):
        d = col[x] + r.randint(-6, 6)
        side.putpixel((x, y), (118+d, 112+d, 108+d, 255))
frost(side, 15, 0.10).save(tex_path('block', 'frozen_log'))
top = Image.new('RGBA', (16, 16))
for x in range(16):
    for y in range(16):
        dist = ((x-7.5)**2 + (y-7.5)**2) ** 0.5
        ring = int(dist) % 2
        c = 150 if ring == 0 else 128
        top.putpixel((x, y), (c, c-6, c-12, 255))
frost(top, 16, 0.10).save(tex_path('block', 'frozen_log_top'))

# scatter decals (transparent background)
def decal(draw_fn, seed):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw_fn(img, random.Random(seed))
    return img

def sticks(img, r):
    for _ in range(7):
        x, y = r.randint(1, 12), r.randint(1, 14)
        ln = r.randint(3, 6)
        horiz = r.random() < 0.5
        c = (r.randint(96, 128), r.randint(70, 92), r.randint(40, 58), 255)
        for i in range(ln):
            xx, yy = (x+i, y) if horiz else (x, min(15, y+i))
            if 0 <= xx < 16 and 0 <= yy < 16: img.putpixel((xx, yy), c)

def pebbles(img, r):
    for _ in range(9):
        cx, cy = r.randint(2, 13), r.randint(2, 13)
        g = r.randint(95, 150)
        for dx, dy in [(0, 0), (1, 0), (0, 1), (1, 1)]:
            img.putpixel((cx+dx, cy+dy), (g, g+4, g+10, 255))
        img.putpixel((cx, cy), (g+40, g+44, g+50, 255))

def coal(img, r):
    for _ in range(7):
        cx, cy = r.randint(2, 13), r.randint(2, 13)
        for dx, dy in [(0, 0), (1, 0), (0, 1)]:
            v = r.randint(20, 45)
            img.putpixel((cx+dx, cy+dy), (v, v, v+4, 255))

decal(sticks, 31).save(tex_path('block', 'stick_pile'))
decal(pebbles, 32).save(tex_path('block', 'pebble_pile'))
decal(coal, 33).save(tex_path('block', 'coal_scrap'))

# items (round-ish blobs on transparent)
def item_blob(color, seed, ice=0.0, shape='lump'):
    r = random.Random(seed)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    pts = []
    if shape == 'lump':
        for y in range(16):
            for x in range(16):
                if ((x-7.5)/5.0)**2 + ((y-8.5)/4.5)**2 <= 1.0 + r.uniform(-0.15, 0.15):
                    pts.append((x, y))
    else:
        for _ in range(4):
            cx, cy = r.randint(4, 11), r.randint(4, 11)
            for dy in range(-2, 3):
                for dx in range(-2, 3):
                    if dx*dx + dy*dy <= 4:
                        pts.append((cx+dx, cy+dy))
    for (x, y) in set(pts):
        d = r.randint(-16, 16) - (8 if y > 10 else 0) + (10 if y < 7 else 0)
        c = tuple(max(0, min(255, color[i]+d)) for i in range(3)) + (255,)
        if r.random() < ice:
            c = r.choice([(225, 240, 250, 255), (200, 225, 242, 255)])
        img.putpixel((x, y), c)
    return img

item_blob((130, 134, 142), 41, 0.0, 'cluster').save(tex_path('item', 'pebble'))
item_blob(DIRT, 42, 0.22).save(tex_path('item', 'frozen_clod'))
item_blob((126, 132, 142), 43, 0.25, 'cluster').save(tex_path('item', 'frozen_pebbles'))
item_blob((38, 38, 44), 44, 0.22).save(tex_path('item', 'frozen_coal'))
item_blob((176, 128, 96), 45, 0.22).save(tex_path('item', 'frozen_raw_iron'))

# GUI: шкала температуры из спрайта пользователя (81x39): 0..8 цветная полоса, 10..18 пустая
src = Image.open(os.path.join(DATA, 'warmth_bar.png')).convert('RGBA')
sheet = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
sheet.paste(src, (0, 0))
sheet.save(tex_path('gui', 'warmth'))

# новые предметы
def draw_stick(img, frosty, seed, p0=(3, 13), p1=(12, 3)):
    r = random.Random(seed)
    n = 14
    for i in range(n + 1):
        x = round(p0[0] + (p1[0] - p0[0]) * i / n)
        y = round(p0[1] + (p1[1] - p0[1]) * i / n)
        d = r.randint(-10, 10)
        c = (108 + d, 80 + d, 48 + d, 255)
        img.putpixel((x, y), c)
        if x + 1 < 16: img.putpixel((x + 1, y), (c[0] - 18, c[1] - 14, c[2] - 10, 255))
        if frosty and r.random() < 0.45:
            img.putpixel((x, y), r.choice([(225, 240, 250, 255), (200, 225, 242, 255)]))

st = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); draw_stick(st, True, 51); st.save(tex_path('item', 'frozen_stick'))
fs = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
draw_stick(fs, False, 52, (2, 13), (13, 4)); draw_stick(fs, False, 53, (2, 5), (13, 12))
for x in range(4, 12): fs.putpixel((x, 8), (210, 196, 150, 255))   # шнур лучка
fs.putpixel((7, 8), (255, 130, 40, 255)); fs.putpixel((8, 9), (255, 200, 60, 255))
fs.save(tex_path('item', 'fire_starter'))

# ---------------------------------------------------------------- models / blockstates
for n in ['frozen_dirt', 'frozen_stone', 'frozen_coal_ore', 'frozen_iron_ore']:
    w(f'assets/{MOD}/blockstates/{n}.json', {"variants": {"": {"model": f"{MOD}:block/{n}_model"}}})
    w(f'assets/{MOD}/models/block/{n}_model.json', {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/{n}"}})
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": f"{MOD}:block/{n}_model"})

w(f'assets/{MOD}/blockstates/frozen_log.json', {"variants": {
    "axis=y": {"model": f"{MOD}:block/frozen_log_model"},
    "axis=z": {"model": f"{MOD}:block/frozen_log_model", "x": 90},
    "axis=x": {"model": f"{MOD}:block/frozen_log_model", "x": 90, "y": 90}}})
w(f'assets/{MOD}/models/block/frozen_log_model.json', {"parent": "minecraft:block/cube_column",
    "textures": {"end": f"{MOD}:block/frozen_log_top", "side": f"{MOD}:block/frozen_log"}})
w(f'assets/{MOD}/models/item/frozen_log.json', {"parent": f"{MOD}:block/frozen_log_model"})

for n in ['stick_pile', 'pebble_pile', 'coal_scrap']:
    w(f'assets/{MOD}/blockstates/{n}.json', {"variants": {"": {"model": f"{MOD}:block/{n}_model"}}})
    w(f'assets/{MOD}/models/block/{n}_model.json', {
        "textures": {"all": f"{MOD}:block/{n}", "particle": f"{MOD}:block/{n}"},
        "elements": [{"from": [0, 0, 0], "to": [16, 0.25, 16], "faces": {
            "up": {"uv": [0, 0, 16, 16], "texture": "#all"},
            "down": {"uv": [0, 0, 16, 16], "texture": "#all", "cullface": "down"}}}]})
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:block/{n}"}})

for n in ['pebble', 'frozen_clod', 'frozen_pebbles', 'frozen_coal', 'frozen_raw_iron']:
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{n}"}})

# костёр: ванильные модели; очаг: старые модели прототипа
variants = {}
for facing, y in (('east', 270), ('north', 180), ('south', 0), ('west', 90)):
    for lit, model in (('false', 'campfire_off'), ('true', 'campfire')):
        v = {"model": f"minecraft:block/{model}"}
        if y: v["y"] = y
        variants[f"facing={facing},lit={lit}"] = v
w(f'assets/{MOD}/blockstates/campfire.json', {"variants": variants})
w(f'assets/{MOD}/models/item/campfire.json', {"parent": "minecraft:item/generated", "textures": {"layer0": "minecraft:item/campfire"}})

import shutil
OLD = DATA
for src_name, dst_name in (('hearth_unlit', 'stone_hearth_unlit_model'), ('hearth_lit', 'stone_hearth_lit_model')):
    d = json.load(open(f'{OLD}/{src_name}.json'))
    w(f'assets/{MOD}/models/block/{dst_name}.json', d)
w(f'assets/{MOD}/blockstates/stone_hearth.json', {"variants": {
    "lit=false": {"model": f"{MOD}:block/stone_hearth_unlit_model"},
    "lit=true": {"model": f"{MOD}:block/stone_hearth_lit_model"}}})
w(f'assets/{MOD}/models/item/stone_hearth.json', {"parent": f"{MOD}:block/stone_hearth_unlit_model"})

for n in ['frozen_stick', 'fire_starter']:
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{n}"}})

# ---------------------------------------------------------------- loot tables
def loot_item(item, count=None, chance=None, extra=None):
    entry = {"type": "minecraft:item", "name": item}
    if count: entry["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": count[0], "max": count[1]}}]
    conds = []
    if chance is not None: conds.append({"condition": "minecraft:random_chance", "chance": chance})
    return {"rolls": 1, "entries": [entry], **({"conditions": conds} if conds else {})}

def block_loot(name, pools):
    w(f'data/{MOD}/loot_tables/blocks/{name}.json', {"type": "minecraft:block", "pools": pools})

surv = [{"condition": "minecraft:survives_explosion"}]
def pool(item, count=None, chance=None):
    p = loot_item(item, count, chance)
    conds = surv + p.get("conditions", [])
    p["conditions"] = conds
    return p

block_loot('frozen_dirt', [pool(f'{MOD}:frozen_clod')])
block_loot('frozen_stone', [pool(f'{MOD}:frozen_pebbles', (2, 4))])
block_loot('frozen_coal_ore', [pool(f'{MOD}:frozen_coal')])
block_loot('frozen_iron_ore', [pool(f'{MOD}:frozen_raw_iron')])
block_loot('frozen_log', [pool(f'{MOD}:frozen_log')])
block_loot('stick_pile', [pool(f'{MOD}:frozen_stick', (1, 2))])
block_loot('pebble_pile', [pool(f'{MOD}:frozen_pebbles', (1, 1))])
block_loot('campfire', [pool(f'{MOD}:campfire')])
block_loot('stone_hearth', [pool(f'{MOD}:stone_hearth')])
block_loot('coal_scrap', [pool('minecraft:coal', (1, 1))])

# ---------------------------------------------------------------- tags
def tag(path, values):
    w(path, {"replace": False, "values": values})

tag('data/minecraft/tags/blocks/mineable/shovel.json', [f'{MOD}:frozen_dirt'])
tag('data/minecraft/tags/blocks/mineable/pickaxe.json', [f'{MOD}:frozen_stone', f'{MOD}:frozen_coal_ore', f'{MOD}:frozen_iron_ore', f'{MOD}:stone_hearth'])
tag('data/minecraft/tags/blocks/mineable/axe.json', [f'{MOD}:frozen_log', f'{MOD}:campfire'])
tag('data/minecraft/tags/blocks/campfires.json', [f'{MOD}:campfire', f'{MOD}:stone_hearth'])
tag(f'data/{MOD}/tags/items/campfire_sticks.json', ['minecraft:stick', f'{MOD}:frozen_stick'])
tag('data/minecraft/tags/blocks/needs_stone_tool.json', [f'{MOD}:frozen_stone', f'{MOD}:frozen_iron_ore'])
tag('data/minecraft/tags/blocks/overworld_carver_replaceables.json',
    [f'{MOD}:frozen_stone', f'{MOD}:frozen_dirt', f'{MOD}:frozen_coal_ore', f'{MOD}:frozen_iron_ore', 'minecraft:snow_block'])
BIOMES = ['tundra', 'ice_spikes', 'frozen_peaks', 'frozen_ocean']
tag('data/minecraft/tags/worldgen/biome/is_overworld.json', [f'{MOD}:{b}' for b in BIOMES])
tag('data/minecraft/tags/worldgen/world_preset/normal.json', [f'{MOD}:permafrost'])

# ---------------------------------------------------------------- recipes
def recipe(name, data):
    w(f'data/{MOD}/recipes/{name}.json', data)
STICKS = {"tag": f"{MOD}:campfire_sticks"}
recipe('craft_campfire', {"type": "minecraft:crafting_shaped", "pattern": ["SS", "SS"], "key": {"S": STICKS},
                          "result": {"item": f"{MOD}:campfire"}})
recipe('craft_fire_starter', {"type": "minecraft:crafting_shapeless", "ingredients": [STICKS, STICKS],
                              "result": {"item": f"{MOD}:fire_starter"}})
recipe('craft_stone_hearth', {"type": "minecraft:crafting_shaped", "pattern": ["PPP", "PCP", "PPP"],
                              "key": {"P": {"item": f"{MOD}:pebble"}, "C": {"item": f"{MOD}:campfire"}},
                              "result": {"item": f"{MOD}:stone_hearth"}})
recipe('craft_sticks_from_log', {"type": "minecraft:crafting_shapeless", "ingredients": [{"tag": "minecraft:logs"}],
                                 "result": {"item": "minecraft:stick", "count": 4}})

# ---------------------------------------------------------------- noise settings
ns = json.load(open(os.path.join(DATA, 'ns_1.19.2.json')))
ns['default_block'] = {"Name": f"{MOD}:frozen_stone"}
ns['ore_veins_enabled'] = False
SNOW_OFFSET, DIRT_OFFSET, RANGE = 9, 12, 5   # снег 10-15 блоков, под ним 3 блока мёрзлой земли
def stone_depth(offset, rng, add=False):
    return {"type": "minecraft:stone_depth", "offset": offset, "add_surface_depth": add,
            "secondary_depth_range": rng, "surface_type": "floor"}
def block(name):
    return {"type": "minecraft:block", "result_state": {"Name": name}}
def cond(c, then):
    return {"type": "minecraft:condition", "if_true": c, "then_run": then}
ns['surface_rule'] = {"type": "minecraft:sequence", "sequence": [
    cond({"type": "minecraft:vertical_gradient", "random_name": "minecraft:bedrock_floor",
          "true_at_and_below": {"above_bottom": 0}, "false_at_and_above": {"above_bottom": 5}},
         block("minecraft:bedrock")),
    cond({"type": "minecraft:above_preliminary_surface"}, {"type": "minecraft:sequence", "sequence": [
        cond({"type": "minecraft:water", "offset": -1, "surface_depth_multiplier": 0, "add_stone_depth": False},
             {"type": "minecraft:sequence", "sequence": [
                 cond(stone_depth(SNOW_OFFSET, RANGE), block("minecraft:snow_block")),
                 cond(stone_depth(DIRT_OFFSET, RANGE), block(f"{MOD}:frozen_dirt"))]}),
        cond(stone_depth(2, 0), block(f"{MOD}:frozen_dirt"))]})]}
w(f'data/{MOD}/worldgen/noise_settings/permafrost_noise.json', ns)

# ---------------------------------------------------------------- features
def cfg(name, typ, config):
    w(f'data/{MOD}/worldgen/configured_feature/cf_{name}.json', {"type": typ, "config": config})
def placed(name, feature, placement):
    w(f'data/{MOD}/worldgen/placed_feature/{name}.json', {"feature": f"{MOD}:cf_{feature}", "placement": placement})

def ore(state, size, target_block):
    return {"size": size, "discard_chance_on_air_exposure": 0.0, "targets": [
        {"state": {"Name": state}, "target": {"predicate_type": "minecraft:block_match", "block": target_block}}]}

cfg('ore_frozen_coal', 'minecraft:ore', ore(f'{MOD}:frozen_coal_ore', 17, f'{MOD}:frozen_stone'))
cfg('ore_frozen_iron', 'minecraft:ore', ore(f'{MOD}:frozen_iron_ore', 6, f'{MOD}:frozen_stone'))
cfg('ice_vein', 'minecraft:ore', ore('minecraft:ice', 4, 'minecraft:snow_block'))

def uniform_height(lo, hi):
    return {"type": "minecraft:uniform", "min_inclusive": {"absolute": lo}, "max_inclusive": {"absolute": hi}}
BIOME = {"type": "minecraft:biome"}
IN_SQ = {"type": "minecraft:in_square"}
SURF = {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}
def rarity(n): return {"type": "minecraft:rarity_filter", "chance": n}

placed('ore_frozen_coal', 'ore_frozen_coal', [{"type": "minecraft:count", "count": 20}, IN_SQ,
       {"type": "minecraft:height_range", "height": uniform_height(-64, 110)}, BIOME])
placed('ore_frozen_iron', 'ore_frozen_iron', [{"type": "minecraft:count", "count": 4}, IN_SQ,
       {"type": "minecraft:height_range", "height": uniform_height(-64, 24)}, BIOME])
placed('ice_vein', 'ice_vein', [rarity(2), IN_SQ, SURF, BIOME])

def patch(block_name, tries):
    on_snow = {"type": "minecraft:all_of", "predicates": [
        {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
        {"type": "minecraft:matching_blocks", "blocks": "minecraft:snow_block", "offset": [0, -1, 0]}]}
    return {"tries": tries, "xz_spread": 6, "y_spread": 2, "feature": {
        "feature": {"type": "minecraft:simple_block", "config": {"to_place": {
            "type": "minecraft:simple_state_provider", "state": {"Name": f"{MOD}:{block_name}"}}}},
        "placement": [{"type": "minecraft:block_predicate_filter", "predicate": on_snow}]}}
cfg('stick_patch', 'minecraft:random_patch', patch('stick_pile', 12))
cfg('pebble_patch', 'minecraft:random_patch', patch('pebble_pile', 12))
cfg('coal_scrap_patch', 'minecraft:random_patch', patch('coal_scrap', 10))
placed('stick_patch', 'stick_patch', [IN_SQ, SURF, BIOME])
placed('pebble_patch', 'pebble_patch', [IN_SQ, SURF, BIOME])
placed('coal_scrap_patch', 'coal_scrap_patch', [rarity(4), IN_SQ, SURF, BIOME])

cfg('dead_stump', 'minecraft:block_column', {
    "direction": "up", "prioritize_tip": False,
    "allowed_placement": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
    "layers": [{"height": {"type": "minecraft:uniform", "value": {"min_inclusive": 1, "max_inclusive": 3}},
                "provider": {"type": "minecraft:simple_state_provider",
                             "state": {"Name": f"{MOD}:frozen_log", "Properties": {"axis": "y"}}}}]})
placed('dead_stump', 'dead_stump', [rarity(10), IN_SQ, SURF, BIOME])

# ---------------------------------------------------------------- biomes
van = json.load(open(os.path.join(DATA, 'v_snowy_plains.json')))
van_ocean = json.load(open(os.path.join(DATA, 'v_frozen_ocean.json')))

def spawners(base, creature, monster):
    sp = {k: [] for k in base['spawners']}
    sp['creature'] = creature
    sp['monster'] = monster
    return sp

rabbit = {"type": "minecraft:rabbit", "weight": 10, "minCount": 2, "maxCount": 3}
sheep = {"type": "minecraft:sheep", "weight": 12, "minCount": 2, "maxCount": 4}
stray = {"type": "minecraft:stray", "weight": 80, "minCount": 1, "maxCount": 2}
zombie = {"type": "minecraft:zombie", "weight": 40, "minCount": 1, "maxCount": 2}

CORE = [f'{MOD}:ore_frozen_coal', f'{MOD}:ore_frozen_iron', f'{MOD}:ice_vein']
SCATTER = [f'{MOD}:stick_patch', f'{MOD}:pebble_patch', f'{MOD}:coal_scrap_patch', f'{MOD}:dead_stump']

def features(step4=None, step2=None, scatter=True):
    f = [[] for _ in range(11)]
    if step2: f[2] = step2
    if step4: f[4] = step4
    f[6] = CORE
    if scatter: f[9] = SCATTER
    f[10] = ['minecraft:freeze_top_layer']
    return f

def make_biome(base, feats, creature, monster, ocean=False):
    b = copy.deepcopy(base)
    b['features'] = feats
    b['spawners'] = spawners(base, creature, monster)
    b['spawn_costs'] = {}
    b['carvers'] = {"air": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"]}
    return b

w(f'data/{MOD}/worldgen/biome/tundra.json', make_biome(van, features(), [rabbit, sheep], [stray, zombie]))
w(f'data/{MOD}/worldgen/biome/ice_spikes.json',
  make_biome(van, features(step4=['minecraft:ice_spike', 'minecraft:ice_patch']), [rabbit], [stray, zombie]))
w(f'data/{MOD}/worldgen/biome/frozen_peaks.json', make_biome(json.load(open(os.path.join(DATA, 'v_frozen_peaks.json'))), features(), [], [stray, zombie]))
w(f'data/{MOD}/worldgen/biome/frozen_ocean.json',
  make_biome(van_ocean, features(step2=['minecraft:iceberg_packed', 'minecraft:iceberg_blue'], step4=['minecraft:blue_ice'], scatter=False), [], [stray]))

# ---------------------------------------------------------------- world preset
def P(temp=(-1, 1), hum=(-1, 1), cont=(-1.2, 1), eros=(-1, 1), weird=(-1, 1)):
    return {"temperature": list(temp), "humidity": list(hum), "continentalness": list(cont),
            "erosion": list(eros), "depth": 0.0, "weirdness": list(weird), "offset": 0.0}
biome_list = [
    {"biome": f"{MOD}:frozen_ocean", "parameters": P(cont=(-1.2, -0.19))},
    {"biome": f"{MOD}:frozen_peaks", "parameters": P(cont=(-0.19, 1), eros=(-1, -0.375))},
    {"biome": f"{MOD}:ice_spikes", "parameters": P(cont=(-0.19, 1), eros=(0.35, 1), hum=(0.4, 1))},
    {"biome": f"{MOD}:tundra", "parameters": P(cont=(-0.19, 1), eros=(-0.375, 0.35))},
    {"biome": f"{MOD}:tundra", "parameters": P(cont=(-0.19, 1), eros=(0.35, 1), hum=(-1, 0.4))},
]
w(f'data/{MOD}/worldgen/world_preset/permafrost.json', {"dimensions": {"minecraft:overworld": {
    "type": "minecraft:overworld",
    "generator": {"type": "minecraft:noise", "settings": f"{MOD}:permafrost_noise",
                  "biome_source": {"type": "minecraft:multi_noise", "biomes": biome_list}}}}})

# ---------------------------------------------------------------- lang
en = {
 "itemGroup.permafrost": "Permafrost",
 "generator.permafrost.permafrost": "Permafrost",
 "biome.permafrost.tundra": "Frozen Tundra", "biome.permafrost.ice_spikes": "Ice Spikes",
 "biome.permafrost.frozen_peaks": "Frozen Peaks", "biome.permafrost.frozen_ocean": "Frozen Ocean",
 "block.permafrost.frozen_dirt": "Frozen Dirt", "block.permafrost.frozen_stone": "Frozen Stone",
 "block.permafrost.frozen_coal_ore": "Frozen Coal Ore", "block.permafrost.frozen_iron_ore": "Frozen Iron Ore",
 "block.permafrost.frozen_log": "Frozen Log", "block.permafrost.stick_pile": "Sticks",
 "block.permafrost.pebble_pile": "Pebbles", "block.permafrost.coal_scrap": "Coal Scraps",
 "item.permafrost.pebble": "Pebble", "item.permafrost.frozen_clod": "Frozen Clod",
 "item.permafrost.frozen_pebbles": "Frozen Pebble", "item.permafrost.frozen_coal": "Frozen Coal",
 "item.permafrost.frozen_raw_iron": "Frozen Raw Iron",
 "item.permafrost.frozen_stick": "Frozen Stick", "item.permafrost.fire_starter": "Friction Fire Starter",
 "block.permafrost.campfire": "Campfire", "block.permafrost.stone_hearth": "Stone Hearth",
 "msg.permafrost.no_logs": "A whole log will not burn. Turn it into sticks first.",
 "msg.permafrost.fuel_full": "The fire is stocked to the brim.",
 "msg.permafrost.no_fuel": "Add sticks or coal first."}
ru = {
 "itemGroup.permafrost": "Вечная мерзлота",
 "generator.permafrost.permafrost": "Вечная мерзлота",
 "biome.permafrost.tundra": "Мёрзлая тундра", "biome.permafrost.ice_spikes": "Ледяные шипы",
 "biome.permafrost.frozen_peaks": "Замёрзшие горы", "biome.permafrost.frozen_ocean": "Замёрзший океан",
 "block.permafrost.frozen_dirt": "Мёрзлая земля", "block.permafrost.frozen_stone": "Мёрзлый камень",
 "block.permafrost.frozen_coal_ore": "Мёрзлая угольная руда", "block.permafrost.frozen_iron_ore": "Мёрзлая железная руда",
 "block.permafrost.frozen_log": "Мёрзлое бревно", "block.permafrost.stick_pile": "Мёрзлые палки",
 "block.permafrost.pebble_pile": "Камушки", "block.permafrost.coal_scrap": "Крошки угля",
 "item.permafrost.pebble": "Камушек", "item.permafrost.frozen_clod": "Мёрзлый ком",
 "item.permafrost.frozen_pebbles": "Мёрзлый камушек", "item.permafrost.frozen_coal": "Мёрзлый уголь",
 "item.permafrost.frozen_raw_iron": "Мёрзлое сырое железо",
 "item.permafrost.frozen_stick": "Мёрзлая палка", "item.permafrost.fire_starter": "Огниво трением",
 "block.permafrost.campfire": "Костёр", "block.permafrost.stone_hearth": "Каменный очаг",
 "msg.permafrost.no_logs": "Целое бревно не горит. Сначала сделай из него палки.",
 "msg.permafrost.fuel_full": "Костёр уже полон топлива.",
 "msg.permafrost.no_fuel": "Сначала подбрось палки или уголь."}
w(f'assets/{MOD}/lang/en_us.json', en)
w(f'assets/{MOD}/lang/ru_ru.json', ru)

# ---------------------------------------------------------------- meta
w('pack.mcmeta', {"pack": {"description": "Permafrost resources", "pack_format": 9}})
w('META-INF/mods.toml', '''modLoader="javafml"
loaderVersion="[43,)"
license="All Rights Reserved"

[[mods]]
modId="permafrost"
version="0.3.0"
displayName="Вечная мерзлота"
description=\'\'\'
Мир целиком покрыт вечной мерзлотой. Согревайся, добывай воду и еду, дойди до Йети.
Мир, снег, мёрзлые руды, метели, температура, костёр и очаг.
\'\'\'

[[dependencies.permafrost]]
modId="forge"
mandatory=true
versionRange="[43,)"
ordering="NONE"
side="BOTH"

[[dependencies.permafrost]]
modId="minecraft"
mandatory=true
versionRange="[1.19.2,1.20)"
ordering="NONE"
side="BOTH"
''', raw=True)
print('generated')
