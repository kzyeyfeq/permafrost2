import json, os, random, copy
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, 'data')
ROOT = os.path.normpath(os.path.join(HERE, '..', 'src', 'main', 'resources'))
MOD = 'permafrost'

import shutil
for _d in ('assets', 'data', 'META-INF'):
    shutil.rmtree(os.path.join(ROOT, _d), ignore_errors=True)
try:
    os.remove(os.path.join(ROOT, 'pack.mcmeta'))
except OSError:
    pass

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

# ---- текстуры пользователя (полоса 288x16, 18 плиток по 16 px) перекрывают сгенерированные
strip = Image.open(os.path.join(DATA, 'textures_strip.png')).convert('RGBA')
def tile(i):
    return strip.crop((i * 16, 0, i * 16 + 16, 16))
for idx, (kind, name) in {0: ('block', 'frozen_log'), 1: ('block', 'frozen_log_top'), 2: ('block', 'frozen_dirt'),
                          3: ('block', 'frozen_stone'), 4: ('block', 'frozen_coal_ore'), 5: ('block', 'frozen_iron_ore'),
                          6: ('block', 'pebble_pile'), 7: ('block', 'stick_pile'), 8: ('item', 'sharpened_shard'),
                          9: ('item', 'campfire'), 10: ('item', 'dirt_clod'), 11: ('item', 'frozen_clod'),
                          12: ('item', 'pebble'), 13: ('item', 'frozen_pebbles'), 14: ('item', 'stone_hearth'),
                          16: ('item', 'frozen_coal'), 17: ('item', 'frozen_raw_iron')}.items():
    tile(idx).save(tex_path(kind, name))

# ---- новые предметы
def poly_item(points_fill, outline):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for (x, y) in points_fill: img.putpixel((x, y), outline)
    return img

ice = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y in range(2, 14):
    half = max(0, 5 - abs(y - 8) // 1) if y < 9 else max(0, 5 - (y - 8))
    half = 5 - abs(y - 8)
    for x in range(8 - half // 2 - 1, 8 + half // 2 + 2):
        shade = 235 - (x - 5) * 6 - (y - 2) * 4
        ice.putpixel((x, y), (max(150, shade - 30), max(190, shade - 8), 250, 255))
for (x, y) in [(7, 3), (8, 4), (7, 5)]: ice.putpixel((x, y), (245, 252, 255, 255))
ice.save(tex_path('item', 'ice_shard'))

flask = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y in range(5, 14):
    for x in range(4, 12):
        edge = x in (4, 11) or y in (5, 13)
        flask.putpixel((x, y), (92, 62, 38, 255) if edge else (140, 98, 62, 255))
for x in range(6, 10):
    for y in (2, 3, 4): flask.putpixel((x, y), (170, 130, 85, 255))
flask.putpixel((8, 1), (120, 90, 60, 255))
for x in range(5, 11): flask.putpixel((x, 8), (70, 120, 200, 255))
flask.save(tex_path('item', 'flask'))

thermos = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y in range(3, 15):
    for x in range(5, 11):
        edge = x in (5, 10) or y in (3, 14)
        thermos.putpixel((x, y), (80, 84, 92, 255) if edge else (150, 156, 168, 255))
for x in range(5, 11):
    for y in (1, 2): thermos.putpixel((x, y), (190, 50, 40, 255))
for y in range(5, 13): thermos.putpixel((7, y), (200, 208, 220, 255))
thermos.save(tex_path('item', 'thermos'))

# ---- иконки эффектов-индикаторов (18x18): термометр, синий (тепло уходит) и красный (тепло копится)
def effect_icon(fluid, flake):
    img = Image.new('RGBA', (18, 18), (0, 0, 0, 0))
    dark = (30, 34, 44, 255); glass = (205, 215, 230, 255)
    for y in range(2, 12):
        for x in range(7, 11):
            img.putpixel((x, y), dark if x in (7, 10) else glass)
    for y in range(11, 16):
        for x in range(5, 13):
            if (x - 8.5) ** 2 + (y - 13) ** 2 <= 9:
                img.putpixel((x, y), dark)
    for y in range(11, 16):
        for x in range(6, 12):
            if (x - 8.5) ** 2 + (y - 13) ** 2 <= 4:
                img.putpixel((x, y), fluid)
    for y in range(6, 12):
        for x in (8, 9): img.putpixel((x, y), fluid)
    for (x, y) in flake: img.putpixel((x, y), (235, 248, 255, 255) if fluid[2] > 200 else (255, 220, 120, 255))
    return img
effect_icon((70, 140, 255, 255), [(3, 4), (2, 4), (4, 4), (3, 3), (3, 5), (14, 5), (13, 5), (15, 5), (14, 4), (14, 6)]).save(tex_path('mob_effect', 'heat_loss'))
effect_icon((235, 60, 45, 255), [(14, 5), (14, 4), (14, 6), (13, 5), (15, 5), (3, 6), (3, 5), (3, 7)]).save(tex_path('mob_effect', 'heat_gain'))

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

for n in ['stick_pile', 'pebble_pile']:
    w(f'assets/{MOD}/blockstates/{n}.json', {"variants": {"": {"model": f"{MOD}:block/{n}_model"}}})
    w(f'assets/{MOD}/models/block/{n}_model.json', {
        "textures": {"all": f"{MOD}:block/{n}", "particle": f"{MOD}:block/{n}"},
        "elements": [{"from": [0, 0, 0], "to": [16, 0.25, 16], "faces": {
            "up": {"uv": [0, 0, 16, 16], "texture": "#all"},
            "down": {"uv": [0, 0, 16, 16], "texture": "#all", "cullface": "down"}}}]})
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:block/{n}"}})

for n in ['pebble', 'frozen_clod', 'frozen_pebbles', 'frozen_coal', 'frozen_raw_iron']:
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{n}"}})

# костёр: ванильные модели + ведро над огнём; очаг: ванильный костёр на камнях (камни снизу, брёвна сверху)
def box(frm, to, tex="#metal"):
    return {"from": frm, "to": to, "faces": {f: {"texture": tex} for f in ("north", "south", "east", "west", "up", "down")}}
def bucket_model(content_tex):
    elements = [
        box([4, 5.5, 4], [12, 7, 12]),                    # дно
        box([3, 7, 3], [13, 12, 13]),                     # корпус
        box([3, 12, 3], [13, 14, 4]), box([3, 12, 12], [13, 14, 13]),
        box([3, 12, 4], [4, 14, 12]), box([12, 12, 4], [13, 14, 12]),   # борт
        box([2.5, 14, 7.5], [3.5, 16, 8.5]), box([12.5, 14, 7.5], [13.5, 16, 8.5]),
        box([2.5, 16, 7.5], [13.5, 17, 8.5]),             # дужка
        {"from": [4, 12, 4], "to": [12, 12.6, 12], "faces": {"up": {"texture": "#content"}}}]   # содержимое
    return {"parent": "minecraft:block/block",
            "textures": {"metal": "minecraft:block/iron_block", "content": content_tex, "particle": "minecraft:block/iron_block"},
            "elements": elements}
w(f'assets/{MOD}/models/block/bucket_empty_model.json', bucket_model("minecraft:block/black_concrete"))
w(f'assets/{MOD}/models/block/bucket_ice_model.json', bucket_model("minecraft:block/ice"))
w(f'assets/{MOD}/models/block/bucket_water_model.json', bucket_model("minecraft:block/light_blue_concrete"))

def bucket_parts():
    return [{"when": {"bucket": "empty"}, "apply": {"model": f"{MOD}:block/bucket_empty_model"}},
            {"when": {"bucket": "ice"}, "apply": {"model": f"{MOD}:block/bucket_ice_model"}},
            {"when": {"bucket": "water"}, "apply": {"model": f"{MOD}:block/bucket_water_model"}},
            {"when": {"bucket": "tea"}, "apply": {"model": f"{MOD}:block/bucket_tea_model"}}]

def fire_parts(model_off, model_on, model_on_low):
    """Без ведра полное пламя; с ведром пламя низкое и не проходит сквозь ведро."""
    parts = []
    for facing, y in (('east', 270), ('north', 180), ('south', 0), ('west', 90)):
        for lit, model, extra in (('false', model_off, {}), ('true', model_on, {"bucket": "none"}),
                                  ('true', model_on_low, {"bucket": "empty|ice|water|tea"})):
            apply = {"model": model}
            if y: apply["y"] = y
            when = {"facing": facing, "lit": lit}
            when.update(extra)
            parts.append({"when": when, "apply": apply})
    return parts + bucket_parts()

def low_fire(elements, shift):
    """Брёвна сдвигаются на shift, пламя сплющивается до 5 пикселей над брёвнами."""
    out = []
    for e in elements:
        e = copy.deepcopy(e)
        is_fire = any(f.get('texture') == '#fire' for f in e['faces'].values())
        if is_fire:
            e['from'][1] = shift
            e['to'][1] = shift + 5
        else:
            e['from'][1] += shift
            e['to'][1] += shift
        if 'rotation' in e and 'origin' in e['rotation']:
            e['rotation']['origin'][1] = shift
        out.append(e)
    return out
_tpl = json.load(open(os.path.join(DATA, 'vanilla_template_campfire.json')))
w(f'assets/{MOD}/models/block/campfire_low_model.json', {"parent": "minecraft:block/block", "textures": {
    "particle": "minecraft:block/campfire_log_lit", "log": "minecraft:block/campfire_log",
    "lit_log": "minecraft:block/campfire_log_lit", "fire": "minecraft:block/campfire_fire"},
    "elements": low_fire(_tpl['elements'], 0)})
w(f'assets/{MOD}/blockstates/campfire.json', {"multipart": fire_parts(
    "minecraft:block/campfire_off", "minecraft:block/campfire", f"{MOD}:block/campfire_low_model")})

# каменный очаг: 7 камней по кругу (высота 3), ванильные брёвна и огонь приподняты на 3
RAISE = 3
STONES = [[0, 0, 0, 6, 3, 5], [6, 0, 0, 16, 3, 3], [12, 0, 3, 16, 3, 9], [11, 0, 9, 16, 3, 16],
          [5, 0, 13, 11, 3, 16], [0, 0, 10, 6, 3, 16], [0, 0, 5, 3, 3, 10]]
def stone_elements():
    out = []
    for x1, y1, z1, x2, y2, z2 in STONES:
        out.append({"from": [x1, y1, z1], "to": [x2, y2, z2], "faces": {
            f: {"texture": "#stone"} for f in ("north", "south", "east", "west", "up", "down")}})
    return out
def raised(elements):
    res = []
    for e in elements:
        e = copy.deepcopy(e)
        is_fire = any(f.get('texture') == '#fire' for f in e['faces'].values())
        e['from'][1] += RAISE
        e['to'][1] = min(16, e['to'][1] + RAISE)
        if 'rotation' in e and 'origin' in e['rotation']:
            e['rotation']['origin'][1] += RAISE
        res.append(e)
    return res
off_v = json.load(open(os.path.join(DATA, 'vanilla_campfire_off.json')))
tpl_v = json.load(open(os.path.join(DATA, 'vanilla_template_campfire.json')))
off_tex = dict(off_v['textures']); off_tex['stone'] = 'minecraft:block/cobblestone'
w(f'assets/{MOD}/models/block/stone_hearth_unlit_model.json',
  {"parent": "minecraft:block/block", "textures": off_tex, "elements": stone_elements() + raised(off_v['elements'])})
on_tex = {"particle": "minecraft:block/campfire_log_lit", "log": "minecraft:block/campfire_log",
          "lit_log": "minecraft:block/campfire_log_lit", "fire": "minecraft:block/campfire_fire",
          "stone": "minecraft:block/cobblestone"}
w(f'assets/{MOD}/models/block/stone_hearth_lit_model.json',
  {"parent": "minecraft:block/block", "textures": on_tex, "elements": stone_elements() + raised(tpl_v['elements'])})
_low_elements = low_fire(tpl_v['elements'], RAISE)
w(f'assets/{MOD}/models/block/stone_hearth_low_model.json',
  {"parent": "minecraft:block/block", "textures": on_tex, "elements": stone_elements() + _low_elements})
w(f'assets/{MOD}/blockstates/stone_hearth.json', {"multipart": fire_parts(
    f"{MOD}:block/stone_hearth_unlit_model", f"{MOD}:block/stone_hearth_lit_model", f"{MOD}:block/stone_hearth_low_model")})

for n in ['campfire', 'stone_hearth']:
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{n}"}})

for n in ['frozen_stick', 'fire_starter', 'dirt_clod', 'ice_shard', 'sharpened_shard']:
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
block_loot('frozen_stone', [pool(f'{MOD}:frozen_pebbles')])
block_loot('frozen_coal_ore', [pool(f'{MOD}:frozen_coal')])
block_loot('frozen_iron_ore', [pool(f'{MOD}:frozen_raw_iron')])
block_loot('frozen_log', [pool(f'{MOD}:frozen_log')])
block_loot('stick_pile', [pool(f'{MOD}:frozen_stick', (1, 2))])
block_loot('pebble_pile', [pool(f'{MOD}:frozen_pebbles', (1, 1))])
block_loot('campfire', [pool(f'{MOD}:campfire')])
block_loot('stone_hearth', [pool(f'{MOD}:stone_hearth')])

# снег: 50% снежок 1-2 (и руками), 1% осколок льда
w('data/minecraft/loot_tables/blocks/snow_block.json', {"type": "minecraft:block", "pools": [
    pool('minecraft:snowball', (1, 2), 0.5), pool(f'{MOD}:ice_shard', None, 0.01)]})

# ---------------------------------------------------------------- tags
def tag(path, values):
    w(path, {"replace": False, "values": values})

tag('data/minecraft/tags/blocks/mineable/shovel.json', [f'{MOD}:frozen_dirt'])
tag('data/minecraft/tags/blocks/mineable/pickaxe.json', [f'{MOD}:frozen_stone', f'{MOD}:frozen_coal_ore', f'{MOD}:frozen_iron_ore', f'{MOD}:stone_hearth'])
tag('data/minecraft/tags/blocks/mineable/axe.json', [f'{MOD}:frozen_log', f'{MOD}:campfire'])
tag('data/minecraft/tags/blocks/campfires.json', [f'{MOD}:campfire', f'{MOD}:stone_hearth'])
tag(f'data/{MOD}/tags/blocks/mineable/sharpened_shard.json',
    ['minecraft:snow_block', 'minecraft:snow', 'minecraft:ice', f'{MOD}:frozen_log', f'{MOD}:campfire', '#minecraft:logs', '#minecraft:planks'])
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
recipe('craft_ice_block', {"type": "minecraft:crafting_shaped", "pattern": ["SS", "SS"],
                           "key": {"S": {"item": f"{MOD}:ice_shard"}}, "result": {"item": "minecraft:ice"}})
recipe('craft_sharpened_shard', {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": f"{MOD}:ice_shard"}],
                                 "result": {"item": f"{MOD}:sharpened_shard"}})
recipe('craft_dirt_block', {"type": "minecraft:crafting_shaped", "pattern": ["CC", "CC"],
                            "key": {"C": {"item": f"{MOD}:dirt_clod"}}, "result": {"item": "minecraft:dirt"}})
recipe('craft_flask', {"type": "minecraft:crafting_shaped", "pattern": ["L L", " L "],
                       "key": {"L": {"item": "minecraft:leather"}}, "result": {"item": f"{MOD}:flask"}})
recipe('craft_thermos', {"type": "minecraft:crafting_shaped", "pattern": [" I ", "IFI", " I "],
                         "key": {"I": {"item": "minecraft:iron_ingot"}, "F": {"item": f"{MOD}:flask"}},
                         "result": {"item": f"{MOD}:thermos"}})
recipe('craft_sticks_from_log', {"type": "minecraft:crafting_shapeless", "ingredients": [{"tag": "minecraft:logs"}],
                                 "result": {"item": "minecraft:stick", "count": 4}})

# ---------------------------------------------------------------- этап 5: сито, ёлка, штык, ремонт
def tex_save(img, kind, name):
    img.save(tex_path(kind, name))

# шишка, хвоя, кремниевый штык
cone = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y in range(3, 14):
    half = max(1, min(4, (y - 2) // 2 + 1, (14 - y)))
    for x in range(8 - half, 8 + half):
        shade = 95 + ((x + y) % 3) * 14 - (y - 3) * 2
        cone.putpixel((x, y), (shade + 25, shade, shade - 38, 255))
for (x, y) in [(7, 2), (8, 2), (8, 1)]: cone.putpixel((x, y), (80, 56, 34, 255))
tex_save(cone, 'item', 'pine_cone')

needles = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
rr = random.Random(77)
for _ in range(9):
    x0, y0 = rr.randint(2, 11), rr.randint(2, 12)
    ln = rr.randint(3, 5)
    for i in range(ln):
        x, y = x0 + i // 2, y0 + i
        if 0 <= x < 16 and 0 <= y < 16:
            needles.putpixel((x, y), (rr.randint(38, 64), rr.randint(110, 150), rr.randint(60, 86), 255))
tex_save(needles, 'item', 'conifer_needles')

spike = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for i in range(10):
    spike.putpixel((3 + i, 12 - i), (104, 78, 46, 255)); spike.putpixel((4 + i, 12 - i), (84, 60, 34, 255))
for (x, y) in [(10, 3), (11, 2), (12, 2), (11, 3), (12, 3), (13, 3), (12, 4), (11, 4), (10, 4), (13, 2)]:
    spike.putpixel((x, y), (120, 124, 130, 255))
spike.putpixel((12, 2), (190, 196, 205, 255))
tex_save(spike, 'item', 'flint_spike')

# сетка сита: прозрачные дырки
def mesh(base, dark):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            if x % 4 == 0 or y % 4 == 0:
                img.putpixel((x, y), base if (x + y) % 2 == 0 else dark)
    return img
tex_save(mesh((150, 104, 66, 255), (118, 80, 48, 255)), 'block', 'sieve_leather')
tex_save(mesh((176, 180, 188, 255), (128, 132, 142, 255)), 'block', 'sieve_iron')

def sieve_model(mesh_tex):
    full = lambda tex: {f: {"texture": tex} for f in ("north", "south", "east", "west", "up", "down")}
    parts = [[0, 0, 0, 2, 8, 2], [14, 0, 0, 16, 8, 2], [0, 0, 14, 2, 8, 16], [14, 0, 14, 16, 8, 16],
             [0, 8, 0, 16, 12, 2], [0, 8, 14, 16, 12, 16], [0, 8, 2, 2, 12, 14], [14, 8, 2, 16, 12, 14]]
    elements = [{"from": p[:3], "to": p[3:], "faces": full("#wood")} for p in parts]
    elements.append({"from": [2, 10, 2], "to": [14, 10.5, 14], "faces": {
        "up": {"uv": [0, 0, 16, 16], "texture": "#mesh"}, "down": {"uv": [0, 0, 16, 16], "texture": "#mesh"}}})
    return {"parent": "minecraft:block/block", "textures": {"wood": "minecraft:block/spruce_planks", "mesh": mesh_tex,
            "particle": "minecraft:block/spruce_planks"}, "elements": elements}
for n in ('leather', 'iron'):
    w(f'assets/{MOD}/models/block/{n}_sieve_model.json', sieve_model(f"{MOD}:block/sieve_{n}"))
    w(f'assets/{MOD}/blockstates/{n}_sieve.json', {"variants": {"": {"model": f"{MOD}:block/{n}_sieve_model"}}})
    w(f'assets/{MOD}/models/item/{n}_sieve.json', {"parent": f"{MOD}:block/{n}_sieve_model"})

w(f'assets/{MOD}/models/block/conifer_sapling_model.json', {"parent": "minecraft:block/cross", "textures": {"cross": "minecraft:block/spruce_sapling"}})
w(f'assets/{MOD}/blockstates/conifer_sapling.json', {"variants": {"": {"model": f"{MOD}:block/conifer_sapling_model"}}})
for n in ('pine_cone', 'conifer_needles'):
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{n}"}})
def variant(base, fluid, steam, box_xy):
    img = base.copy()
    x0, x1, y0, y1 = box_xy
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            img.putpixel((x, y), fluid)
    if steam:
        for (x, y) in [(6, 1), (7, 0), (8, 1), (9, 0)]:
            img.putpixel((x, y), (236, 241, 248, 255))
    return img
CONTENT = [('cold', (62, 118, 205, 255), False), ('hot', (120, 195, 255, 255), True),
           ('tea_cold', (140, 92, 46, 255), False), ('tea_hot', (196, 124, 52, 255), True)]
for item_name, base_img, box_xy in (('flask', flask, (5, 10, 8, 12)), ('thermos', thermos, (6, 9, 8, 13))):
    base_img.save(tex_path('item', item_name))
    overrides = []
    for idx, (suffix, fluid, steam) in enumerate(CONTENT, start=1):
        variant(base_img, fluid, steam, box_xy).save(tex_path('item', f'{item_name}_{suffix}'))
        w(f'assets/{MOD}/models/item/{item_name}_{suffix}.json', {"parent": "minecraft:item/generated",
          "textures": {"layer0": f"{MOD}:item/{item_name}_{suffix}"}})
        overrides.append({"predicate": {f"{MOD}:content": round(idx * 0.1, 1)}, "model": f"{MOD}:item/{item_name}_{suffix}"})
    w(f'assets/{MOD}/models/item/{item_name}.json', {"parent": "minecraft:item/generated",
      "textures": {"layer0": f"{MOD}:item/{item_name}"}, "overrides": overrides})

# мёрзлая горсть песка, горсть песка, мёрзлый кремень
item_blob((224, 206, 142), 61, 0.0, 'cluster').save(tex_path('item', 'sand_pinch'))
item_blob((224, 206, 142), 62, 0.32, 'cluster').save(tex_path('item', 'frozen_sand_pinch'))
item_blob((62, 64, 70), 63, 0.28, 'lump').save(tex_path('item', 'frozen_flint'))
for n in ('sand_pinch', 'frozen_sand_pinch', 'frozen_flint'):
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{n}"}})
# каменные инструменты мода (ванильные текстуры)
for n in ('pickaxe', 'axe', 'shovel', 'hoe', 'sword'):
    w(f'assets/{MOD}/models/item/stone_{n}.json', {"parent": "minecraft:item/handheld", "textures": {"layer0": f"minecraft:item/stone_{n}"}})

w(f'assets/{MOD}/models/item/flint_spike.json', {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{MOD}:item/flint_spike"}})

# чай в ведре
w(f'assets/{MOD}/models/block/bucket_tea_model.json', bucket_model("minecraft:block/orange_terracotta"))

# лут
def sieve_loot(name):
    w(f'data/{MOD}/loot_tables/blocks/{name}.json', {"type": "minecraft:block", "pools": [{"rolls": 1, "conditions": surv,
        "entries": [{"type": "minecraft:item", "name": f"{MOD}:{name}", "functions": [{"function": "minecraft:copy_nbt",
            "source": "block_entity", "ops": [{"source": "Remaining", "target": "BlockEntityTag.Remaining", "op": "replace"}]}]}]}]})
sieve_loot('leather_sieve'); sieve_loot('iron_sieve')
block_loot('conifer_sapling', [pool(f'{MOD}:pine_cone')])
# хвоя и шишка с листвы ели (ванильные саженцы не падают, мега-ели нет)
w('data/minecraft/loot_tables/blocks/spruce_leaves.json', {"type": "minecraft:block", "pools": [
    pool(f'{MOD}:conifer_needles', (1, 2), 0.8), pool(f'{MOD}:pine_cone', None, 0.07)]})

# теги
tag(f'data/{MOD}/tags/blocks/mineable/flint_spike.json', ['#minecraft:mineable/pickaxe', '#minecraft:mineable/shovel'])
tag('data/minecraft/tags/blocks/mineable/axe.json', [f'{MOD}:frozen_log', f'{MOD}:campfire', f'{MOD}:leather_sieve'])
tag('data/minecraft/tags/blocks/mineable/pickaxe.json', [f'{MOD}:frozen_stone', f'{MOD}:frozen_coal_ore', f'{MOD}:frozen_iron_ore', f'{MOD}:stone_hearth', f'{MOD}:iron_sieve'])

# рецепты
recipe('craft_flint_spike', {"type": "minecraft:crafting_shaped", "pattern": ["F", "S"],
                             "key": {"F": {"item": "minecraft:flint"}, "S": STICKS}, "result": {"item": f"{MOD}:flint_spike"}})
recipe('craft_leather_sieve', {"type": "minecraft:crafting_shaped", "pattern": ["SLS", "SLS"],
                               "key": {"S": STICKS, "L": {"item": "minecraft:leather"}}, "result": {"item": f"{MOD}:leather_sieve"}})
recipe('craft_iron_sieve', {"type": "minecraft:crafting_shaped", "pattern": ["SIS", "SIS"],
                            "key": {"S": STICKS, "I": {"item": "minecraft:iron_ingot"}}, "result": {"item": f"{MOD}:iron_sieve"}})
recipe('repair_tools', {"type": f"{MOD}:repair_tools"})
recipe('craft_sand_block', {"type": "minecraft:crafting_shaped", "pattern": ["SS", "SS"],
                            "key": {"S": {"item": f"{MOD}:sand_pinch"}}, "result": {"item": "minecraft:sand"}})
_C = {"item": "minecraft:cobblestone"}
for _name, _pattern, _tool in (('pickaxe', ["CCC", " S ", " S "], 'stone_pickaxe'), ('axe', ["CC", "CS", " S"], 'stone_axe'),
                               ('shovel', ["C", "S", "S"], 'stone_shovel'), ('hoe', ["CC", " S", " S"], 'stone_hoe'),
                               ('sword', ["C", "C", "S"], 'stone_sword')):
    recipe(f'craft_{_tool}', {"type": "minecraft:crafting_shaped", "pattern": _pattern,
                              "key": {"C": _C, "S": STICKS}, "result": {"item": f"{MOD}:{_tool}"}})
    # ванильные каменные инструменты отключены (у мода свои, с прочностью 50)
    w(f'data/minecraft/recipes/stone_{_name}.json', {"conditions": [{"type": "forge:false"}],
      "type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:stick"}], "result": {"item": "minecraft:stick"}})
# 4 камушка -> булыжник
recipe('craft_cobblestone', {"type": "minecraft:crafting_shaped", "pattern": ["PP", "PP"],
                             "key": {"P": {"item": f"{MOD}:pebble"}}, "result": {"item": "minecraft:cobblestone"}})

# ---------------------------------------------------------------- этап 6: еда, шкуры, ножи, мобы
def meat_icon(base, fat, frost_amt, seed):
    r = random.Random(seed)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            v = ((x - 7.5) / 6.0) ** 2 + ((y - 8.0) / 4.5) ** 2
            if v <= 1.0:
                c = fat if v > 0.68 else base
                d = r.randint(-12, 12)
                px = tuple(max(0, min(255, c[i] + d)) for i in range(3)) + (255,)
                if r.random() < frost_amt:
                    px = r.choice([(225, 240, 250, 255), (200, 225, 242, 255)])
                img.putpixel((x, y), px)
    return img
# мясо: (основной цвет, жир) для сырого; мёрзлое с инеем, жареное коричневое
MEATS = {'rabbit': ((214, 128, 118), (240, 208, 190)), 'mutton': ((184, 66, 66), (236, 214, 204)),
         'wolf_meat': ((150, 56, 60), (200, 160, 150)), 'bear_meat': ((128, 40, 48), (222, 190, 160))}
for i, (name, (base, fatc)) in enumerate(MEATS.items()):
    meat_icon(base, fatc, 0.36, 81 + i).save(tex_path('item', f'frozen_{name}'))
for i, name in enumerate(('wolf_meat', 'bear_meat')):
    base, fatc = MEATS[name]
    meat_icon(base, fatc, 0.0, 91 + i).save(tex_path('item', name))
meat_icon((122, 70, 40), (190, 136, 82), 0.0, 93).save(tex_path('item', 'cooked_wolf_meat'))
meat_icon((104, 56, 30), (178, 120, 70), 0.0, 94).save(tex_path('item', 'cooked_bear_meat'))
def hide_icon(color, seed):
    r = random.Random(seed)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(2, 14):
        for x in range(3, 13):
            if (x in (3, 12)) and (5 <= y <= 10): continue
            d = r.randint(-14, 14)
            img.putpixel((x, y), tuple(max(0, min(255, color[i] + d)) for i in range(3)) + (255,))
    for (x, y) in [(2, 2), (13, 2), (2, 13), (13, 13)]:
        img.putpixel((x, y), tuple(max(0, c - 30) for c in color) + (255,))
    return img
hide_icon((222, 214, 196), 84).save(tex_path('item', 'sheep_hide'))
hide_icon((128, 124, 120), 85).save(tex_path('item', 'wolf_hide'))
hide_icon((110, 80, 52), 86).save(tex_path('item', 'bear_hide'))
item_blob((236, 222, 160), 87, 0.0, 'lump').save(tex_path('item', 'fat'))

def knife_icon(blade, handle):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for i in range(5):
        img.putpixel((3 + i, 12 - i), handle); img.putpixel((4 + i, 12 - i), tuple(max(0, c - 30) for c in handle[:3]) + (255,))
    for i in range(7):
        x, y = 8 + i // 1, 7 - i
        if x < 15 and y > 0:
            img.putpixel((x, y), blade); img.putpixel((x, y + 1), tuple(max(0, c - 45) for c in blade[:3]) + (255,))
    return img
knife_icon((158, 162, 170, 255), (112, 82, 50, 255)).save(tex_path('item', 'stone_knife'))
knife_icon((232, 226, 204, 255), (112, 82, 50, 255)).save(tex_path('item', 'bone_knife'))


def orb_icon(core, rim, seed):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    r = random.Random(seed)
    for y in range(16):
        for x in range(16):
            d = abs(x - 7.5) + abs(y - 7.5)
            if d <= 6.5:
                c = rim if d > 4.2 else core
                if (x + y) % 5 == 0: c = (240, 250, 255)
                img.putpixel((x, y), tuple(max(0, min(255, v + r.randint(-10, 10))) for v in c) + (255,))
    return img
orb_icon((90, 140, 255), (170, 220, 255), 101).save(tex_path('item', 'frost_essence'))

# текстура морозного зомби 64x64 (разметка как у зомби: голова, тело, правая рука, правая нога)
skin = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
rz = random.Random(111)
def paint(x0, y0, x1, y1, base, frost_amt):
    for y in range(y0, y1):
        for x in range(x0, x1):
            d = rz.randint(-10, 10)
            c = tuple(max(0, min(255, base[i] + d)) for i in range(3))
            if rz.random() < frost_amt: c = rz.choice([(228, 242, 252), (198, 226, 246), (170, 206, 236)])
            skin.putpixel((x, y), c + (255,))
def part(u, v, w_, h, d, base, frost_amt):
    paint(u + d, v, u + d + 2 * w_, v + d, base, min(1.0, frost_amt * 2.5))   # верх и низ (иней сверху)
    paint(u, v + d, u + 2 * d + 2 * w_, v + d + h, base, frost_amt)
FLESH = (104, 146, 164); CLOTH = (52, 78, 122); PANTS = (44, 52, 84)
part(0, 0, 8, 8, 8, FLESH, 0.14)      # голова
part(16, 16, 8, 12, 4, CLOTH, 0.12)   # тело
part(40, 16, 4, 12, 4, FLESH, 0.16)   # рука
part(0, 16, 4, 12, 4, PANTS, 0.10)    # нога
for x, y in [(9, 12), (10, 12), (13, 12), (14, 12)]: skin.putpixel((x, y), (20, 32, 60, 255))
for x, y in [(10, 12), (13, 12)]: skin.putpixel((x, y), (150, 230, 255, 255))
for x in range(10, 14): skin.putpixel((x, 14), (40, 60, 84, 255))
skin.save(tex_path('entity', 'frost_zombie'))

SIMPLE_ITEMS = ['frozen_rabbit', 'frozen_mutton', 'frozen_wolf_meat', 'frozen_bear_meat', 'wolf_meat', 'bear_meat',
                'cooked_wolf_meat', 'cooked_bear_meat', 'sheep_hide', 'wolf_hide', 'bear_hide', 'fat',
                'frost_essence']
for n in SIMPLE_ITEMS:
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{n}"}})
for n in ('stone_knife', 'bone_knife'):
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{MOD}:item/{n}"}})
for n in ('frost_elemental_spawn_egg', 'frost_zombie_spawn_egg'):
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/template_spawn_egg"})

# животные (овцы, медведи) могут появляться на снегу
tag('data/minecraft/tags/blocks/animals_spawnable_on.json', ['minecraft:snow_block'])

# всё оттаивает и жарится только на костре, у каждого своё время (в тиках: 20 = 1 секунда)
def cooking(name, ingredient, result, time, xp=0.1, folder=MOD):
    data = {"type": "minecraft:campfire_cooking", "ingredient": {"item": ingredient},
            "result": result, "experience": xp, "cookingtime": time}
    w(f'data/{folder}/recipes/{name}.json', data)
cooking('thaw_stick', f"{MOD}:frozen_stick", "minecraft:stick", 100)
cooking('thaw_log', f"{MOD}:frozen_log", "minecraft:spruce_log", 600)
cooking('thaw_clod', f"{MOD}:frozen_clod", f"{MOD}:dirt_clod", 200)
cooking('thaw_pebble', f"{MOD}:frozen_pebbles", f"{MOD}:pebble", 200)
cooking('thaw_sand', f"{MOD}:frozen_sand_pinch", f"{MOD}:sand_pinch", 160)
cooking('thaw_flint', f"{MOD}:frozen_flint", "minecraft:flint", 240)
cooking('thaw_coal', f"{MOD}:frozen_coal", "minecraft:coal", 300)
cooking('thaw_iron', f"{MOD}:frozen_raw_iron", "minecraft:raw_iron", 400)
cooking('thaw_rabbit', f"{MOD}:frozen_rabbit", "minecraft:rabbit", 200)
cooking('thaw_mutton', f"{MOD}:frozen_mutton", "minecraft:mutton", 300)
cooking('thaw_wolf_meat', f"{MOD}:frozen_wolf_meat", f"{MOD}:wolf_meat", 300)
cooking('thaw_bear_meat', f"{MOD}:frozen_bear_meat", f"{MOD}:bear_meat", 500)
cooking('cook_wolf_meat', f"{MOD}:wolf_meat", f"{MOD}:cooked_wolf_meat", 700, 0.35)
cooking('cook_bear_meat', f"{MOD}:bear_meat", f"{MOD}:cooked_bear_meat", 900, 0.35)
# ванильные крольчатина и баранина: то же блюдо, своё время
cooking('cooked_rabbit_from_campfire_cooking', "minecraft:rabbit", "minecraft:cooked_rabbit", 500, 0.35, 'minecraft')
cooking('cooked_mutton_from_campfire_cooking', "minecraft:mutton", "minecraft:cooked_mutton", 600, 0.35, 'minecraft')
# шкуры и гнилая плоть -> кожа
cooking('cook_rabbit_hide', "minecraft:rabbit_hide", "minecraft:leather", 300)
cooking('cook_sheep_hide', f"{MOD}:sheep_hide", "minecraft:leather", 400)
cooking('cook_wolf_hide', f"{MOD}:wolf_hide", "minecraft:leather", 500)
cooking('cook_bear_hide', f"{MOD}:bear_hide", "minecraft:leather", 600)
cooking('cook_rotten_flesh', "minecraft:rotten_flesh", "minecraft:leather", 400)

recipe('craft_stone_knife', {"type": "minecraft:crafting_shaped", "pattern": ["P", "S"],
                             "key": {"P": {"item": f"{MOD}:pebble"}, "S": STICKS}, "result": {"item": f"{MOD}:stone_knife"}})
recipe('craft_bone_knife', {"type": "minecraft:crafting_shaped", "pattern": ["B", "S"],
                            "key": {"B": {"item": "minecraft:bone"}, "S": STICKS}, "result": {"item": f"{MOD}:bone_knife"}})

# ---------------------------------------------------------------- 0.9.0: частицы, факелы, одежда, паук
w(f'assets/{MOD}/particles/dirt_flake.json', {"textures": [f"minecraft:generic_{i}" for i in range(7, -1, -1)]})

def noise_icon(mask_fn, color, seed, trim=None):
    r = random.Random(seed)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            if not mask_fn(x, y): continue
            edge = not (mask_fn(x - 1, y) and mask_fn(x + 1, y) and mask_fn(x, y - 1) and mask_fn(x, y + 1))
            base = color if not edge else tuple(max(0, c - 55) for c in color)
            if trim and y % 5 == 0 and not edge: base = trim
            d = r.randint(-12, 12)
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in base) + (255,))
    return img

# мелкие предметы
noise_icon(lambda x, y: ((x - 7.5) / 4.5) ** 2 + ((y - 8) / 3.5) ** 2 <= 1.0, (232, 232, 236), 201).save(tex_path('item', 'wool_tuft'))
noise_icon(lambda x, y: ((x - 7.5) / 4.5) ** 2 + ((y - 8) / 3.5) ** 2 <= 1.0, (176, 204, 232), 202).save(tex_path('item', 'frozen_wool_tuft'))
needle = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for i in range(11): needle.putpixel((3 + i, 12 - i), (232, 226, 204, 255))
for p in [(12, 3), (14, 2), (13, 3)]: needle.putpixel(p, (170, 160, 130, 255))
needle.save(tex_path('item', 'bone_needle'))
noise_icon(lambda x, y: 3 <= x <= 12 and 3 <= y <= 12, (150, 215, 240), 203, (220, 245, 255)).save(tex_path('item', 'frost_glass'))
noise_icon(lambda x, y: 2 <= y <= 14 and 4 <= x <= 11 and not (y < 4 and x in (4, 11)), (196, 180, 150), 204, (130, 92, 60)).save(tex_path('item', 'sleeping_bag'))
for n in ('wool_tuft', 'frozen_wool_tuft', 'bone_needle', 'frost_glass', 'sleeping_bag'):
    w(f'assets/{MOD}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{n}"}})
w(f'assets/{MOD}/models/item/frost_spider_spawn_egg.json', {"parent": "minecraft:item/template_spawn_egg"})

# факелы (ванильные модели)
w(f'assets/{MOD}/blockstates/torch.json', {"variants": {"": {"model": "minecraft:block/torch"}}})
wall = {}
for facing, y in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
    v = {"model": "minecraft:block/wall_torch"}
    if y: v["y"] = y
    wall[f"facing={facing}"] = v
w(f'assets/{MOD}/blockstates/wall_torch.json', {"variants": wall})
w(f'assets/{MOD}/models/item/torch.json', {"parent": "minecraft:item/generated", "textures": {"layer0": "minecraft:block/torch"}})
for n in ('torch', 'wall_torch'):
    w(f'data/{MOD}/loot_tables/blocks/{n}.json', {"type": "minecraft:block", "pools": []})  # дроп считается в коде

# ---- одежда: значки и текстуры брони
SETS = {'rags': ((184, 172, 150), "minecraft:white_wool"), 'sheep': ((222, 208, 180), f"{MOD}:sheep_hide"),
        'wolf': ((130, 128, 126), f"{MOD}:wolf_hide"), 'bear': ((112, 80, 52), f"{MOD}:bear_hide")}
MASKS = {
    'helmet': lambda x, y: 3 <= x <= 12 and 4 <= y <= 11 and not (y >= 8 and 6 <= x <= 9),
    'chestplate': lambda x, y: (2 <= y <= 13) and ((4 <= x <= 11 and not (y < 4 and 6 <= x <= 9)) or (2 <= x <= 13 and y <= 6 and not (y < 4 and 6 <= x <= 9))),
    'leggings': lambda x, y: 4 <= x <= 11 and 2 <= y <= 14 and not (y > 5 and 7 <= x <= 8),
    'boots': lambda x, y: (3 <= x <= 6 or 9 <= x <= 12) and 6 <= y <= 12 or ((2 <= x <= 6 or 9 <= x <= 13) and 10 <= y <= 12)}
def armor_layer(color, seed, layer):
    r = random.Random(seed)
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    def fill(x0, y0, x1, y1):
        for y in range(y0, y1):
            for x in range(x0, x1):
                d = r.randint(-12, 12)
                base = color if y % 6 else tuple(max(0, c - 28) for c in color)
                img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in base) + (255,))
    if layer == 1:
        fill(8, 0, 24, 8); fill(0, 8, 8, 16); fill(16, 8, 32, 16)     # шапка без лица
        fill(8, 8, 16, 10); fill(8, 10, 9, 16); fill(15, 10, 16, 16)
        fill(20, 16, 36, 20); fill(16, 20, 40, 32)                     # куртка
        fill(44, 16, 52, 20); fill(40, 20, 56, 30)                     # рукава
        fill(8, 16, 12, 20); fill(0, 26, 16, 32)                       # сапоги
    else:
        fill(16, 27, 40, 32)                                           # пояс
        fill(4, 16, 8, 20); fill(0, 20, 16, 29)                        # штанины
    return img
STRING = {"item": "minecraft:string"}
PATTERNS = {'helmet': ["HHH", "HSH"], 'chestplate': ["H H", "HSH", "HHH"], 'leggings': ["HHH", "HSH", "H H"], 'boots': ["HSH", "H H"]}
PART_RU = {'rags': ('Тряпичный капюшон', 'Тряпичная куртка', 'Тряпичные штаны', 'Обмотки'),
           'sheep': ('Овчинная шапка', 'Овчинный тулуп', 'Овчинные штаны', 'Овчинные сапоги'),
           'wolf': ('Волчья шапка', 'Волчья шуба', 'Волчьи штаны', 'Волчьи унты'),
           'bear': ('Медвежья шапка', 'Медвежья шуба', 'Медвежьи штаны', 'Медвежьи сапоги')}
ARMOR_LANG_RU, ARMOR_LANG_EN = {}, {}
for si, (set_name, (color, material)) in enumerate(SETS.items()):
    armor_layer(color, 300 + si, 1).save(tex_path('models/armor', f'{set_name}_layer_1'))
    armor_layer(color, 310 + si, 2).save(tex_path('models/armor', f'{set_name}_layer_2'))
    for pi, part in enumerate(PATTERNS):
        name = f'{set_name}_{part}'
        noise_icon(MASKS[part], color, 320 + si * 4 + pi).save(tex_path('item', name))
        w(f'assets/{MOD}/models/item/{name}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{name}"}})
        recipe(f'craft_{name}', {"type": "minecraft:crafting_shaped", "pattern": PATTERNS[part],
                                 "key": {"H": {"item": material}, "S": STRING}, "result": {"item": f"{MOD}:{name}"}})
        ARMOR_LANG_RU[f'item.{MOD}.{name}'] = PART_RU[set_name][pi]
        ARMOR_LANG_EN[f'item.{MOD}.{name}'] = f'{set_name.title()} {part.title()}'

# рецепты
recipe('craft_torch', {"type": "minecraft:crafting_shapeless",
                       "ingredients": [{"item": "minecraft:stick"}, {"item": f"{MOD}:fire_starter"}], "result": {"item": f"{MOD}:torch"}})
recipe('craft_bone_needle', {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:bone"}], "result": {"item": f"{MOD}:bone_needle"}})
recipe('craft_frost_glass', {"type": "minecraft:crafting_shapeless",
                             "ingredients": [{"item": "minecraft:sand"}, {"item": f"{MOD}:frost_essence"}], "result": {"item": f"{MOD}:frost_glass"}})
recipe('craft_sleeping_bag', {"type": "minecraft:crafting_shaped", "pattern": ["HHH", "SSS", "HHH"],
                              "key": {"H": {"item": f"{MOD}:sheep_hide"}, "S": STRING}, "result": {"item": f"{MOD}:sleeping_bag"}})
recipe('craft_wool_block', {"type": "minecraft:crafting_shaped", "pattern": ["TT", "TT"],
                            "key": {"T": {"item": f"{MOD}:wool_tuft"}}, "result": {"item": "minecraft:white_wool"}})
recipe('upgrade_armor', {"type": f"{MOD}:upgrade_armor"})
recipe('attach_gear', {"type": f"{MOD}:attach_gear"})
cooking('thaw_wool', f"{MOD}:frozen_wool_tuft", f"{MOD}:wool_tuft", 160)
cooking('cook_glass', "minecraft:sand", "minecraft:glass", 600)

# ледяной паук: текстура 64x32 с глазами
spider = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
rs = random.Random(401)
for y in range(32):
    for x in range(64):
        d = rs.randint(-12, 12)
        c = (74 + d, 112 + d, 150 + d)
        if rs.random() < 0.10: c = rs.choice([(226, 242, 252), (184, 218, 244)])
        spider.putpixel((x, y), tuple(max(0, min(255, v)) for v in c) + (255,))
for p in [(41, 15), (42, 15), (45, 15), (46, 15), (43, 17), (44, 17)]: spider.putpixel(p, (170, 245, 255, 255))
spider.save(tex_path('entity', 'frost_spider'))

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

def single(block_name):
    return {"to_place": {"type": "minecraft:simple_state_provider", "state": {"Name": f"{MOD}:{block_name}"}}}
ON_SNOW = {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of", "predicates": [
    {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
    {"type": "minecraft:matching_blocks", "blocks": "minecraft:snow_block", "offset": [0, -1, 0]}]}}
cfg('stick_patch', 'minecraft:simple_block', single('stick_pile'))
cfg('pebble_patch', 'minecraft:simple_block', single('pebble_pile'))
placed('stick_patch', 'stick_patch', [IN_SQ, SURF, ON_SNOW, BIOME])                 # 1 россыпь на чанк
placed('pebble_patch', 'pebble_patch', [rarity(3), IN_SQ, SURF, ON_SNOW, BIOME])    # 1 россыпь на 3 чанка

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

rabbit = {"type": "minecraft:rabbit", "weight": 40, "minCount": 2, "maxCount": 4}
sheep = {"type": "minecraft:sheep", "weight": 12, "minCount": 2, "maxCount": 4}
wolf = {"type": "minecraft:wolf", "weight": 6, "minCount": 2, "maxCount": 4}
bear = {"type": "minecraft:polar_bear", "weight": 3, "minCount": 1, "maxCount": 1}
stray = {"type": "minecraft:stray", "weight": 80, "minCount": 1, "maxCount": 2}
zombie = {"type": f"{MOD}:frost_zombie", "weight": 60, "minCount": 1, "maxCount": 3}
elemental = {"type": f"{MOD}:frost_elemental", "weight": 40, "minCount": 1, "maxCount": 1}
spider = {"type": f"{MOD}:frost_spider", "weight": 50, "minCount": 1, "maxCount": 2}

CORE = [f'{MOD}:ore_frozen_coal', f'{MOD}:ore_frozen_iron', f'{MOD}:ice_vein']
SCATTER = [f'{MOD}:stick_patch', f'{MOD}:pebble_patch', f'{MOD}:dead_stump']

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
    b['creature_spawn_probability'] = 0.25
    b['carvers'] = {"air": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"]}
    return b

w(f'data/{MOD}/worldgen/biome/tundra.json', make_biome(van, features(), [rabbit, sheep, wolf, bear], [stray, zombie, elemental, spider]))
w(f'data/{MOD}/worldgen/biome/ice_spikes.json',
  make_biome(van, features(step4=['minecraft:ice_spike', 'minecraft:ice_patch']), [rabbit, bear], [stray, zombie, elemental, spider]))
w(f'data/{MOD}/worldgen/biome/frozen_peaks.json', make_biome(json.load(open(os.path.join(DATA, 'v_frozen_peaks.json'))), features(), [rabbit, wolf, bear], [stray, zombie, elemental, spider]))
w(f'data/{MOD}/worldgen/biome/frozen_ocean.json',
  make_biome(van_ocean, features(step2=['minecraft:iceberg_packed', 'minecraft:iceberg_blue'], step4=['minecraft:blue_ice'], scatter=False), [], [stray, elemental]))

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
 "block.permafrost.pebble_pile": "Pebbles",
 "item.permafrost.pebble": "Pebble", "item.permafrost.frozen_clod": "Frozen Clod",
 "item.permafrost.frozen_pebbles": "Frozen Pebble", "item.permafrost.frozen_coal": "Frozen Coal",
 "item.permafrost.frozen_raw_iron": "Frozen Raw Iron",
 "item.permafrost.frozen_stick": "Frozen Stick", "item.permafrost.fire_starter": "Friction Fire Starter",
 "block.permafrost.campfire": "Campfire", "block.permafrost.stone_hearth": "Stone Hearth",
 "item.permafrost.dirt_clod": "Clod of Dirt", "item.permafrost.ice_shard": "Ice Shard",
 "item.permafrost.sharpened_shard": "Sharpened Shard", "item.permafrost.flask": "Flask", "item.permafrost.thermos": "Thermos",
 "effect.permafrost.heat_loss": "Losing Heat", "effect.permafrost.heat_gain": "Gaining Heat",
 "effect.permafrost.per_second": "/s",
 "item.permafrost.frozen_rabbit": "Frozen Rabbit", "item.permafrost.frozen_mutton": "Frozen Mutton",
 "item.permafrost.frozen_wolf_meat": "Frozen Wolf Meat", "item.permafrost.frozen_bear_meat": "Frozen Bear Meat",
 "item.permafrost.wolf_meat": "Raw Wolf Meat", "item.permafrost.bear_meat": "Raw Bear Meat",
 "item.permafrost.cooked_wolf_meat": "Cooked Wolf Meat", "item.permafrost.cooked_bear_meat": "Cooked Bear Meat",
 "item.permafrost.sheep_hide": "Sheep Hide", "item.permafrost.wolf_hide": "Wolf Hide",
 "item.permafrost.bear_hide": "Bear Hide", "item.permafrost.fat": "Fat",
 "item.permafrost.stone_knife": "Stone Knife", "item.permafrost.bone_knife": "Bone Knife",
 "item.permafrost.frost_essence": "Frost Essence",
 "item.permafrost.frost_elemental_spawn_egg": "Frost Elemental Spawn Egg",
 "item.permafrost.frost_zombie_spawn_egg": "Frost Zombie Spawn Egg",
 "entity.permafrost.frost_elemental": "Frost Elemental", "entity.permafrost.frost_zombie": "Frost Zombie",
 "entity.permafrost.carcass": "Carcass", "entity.permafrost.frost_orb": "Frost Orb",
 "item.permafrost.frozen_sand_pinch": "Frozen Pinch of Sand", "item.permafrost.sand_pinch": "Pinch of Sand",
 "item.permafrost.frozen_flint": "Frozen Flint", "item.permafrost.stone_pickaxe": "Stone Pickaxe",
 "item.permafrost.stone_axe": "Stone Axe", "item.permafrost.stone_shovel": "Stone Shovel",
 "item.permafrost.stone_hoe": "Stone Hoe", "item.permafrost.stone_sword": "Stone Sword",
 "block.permafrost.leather_sieve": "Leather Sieve", "block.permafrost.iron_sieve": "Iron Sieve",
 "block.permafrost.conifer_sapling": "Conifer Sapling",
 "item.permafrost.conifer_needles": "Conifer Needles", "item.permafrost.pine_cone": "Pine Cone",
 "item.permafrost.flint_spike": "Flint Spike"}
ru = {
 "itemGroup.permafrost": "Вечная мерзлота",
 "generator.permafrost.permafrost": "Вечная мерзлота",
 "biome.permafrost.tundra": "Мёрзлая тундра", "biome.permafrost.ice_spikes": "Ледяные шипы",
 "biome.permafrost.frozen_peaks": "Замёрзшие горы", "biome.permafrost.frozen_ocean": "Замёрзший океан",
 "block.permafrost.frozen_dirt": "Мёрзлая земля", "block.permafrost.frozen_stone": "Мёрзлый камень",
 "block.permafrost.frozen_coal_ore": "Мёрзлая угольная руда", "block.permafrost.frozen_iron_ore": "Мёрзлая железная руда",
 "block.permafrost.frozen_log": "Мёрзлое бревно", "block.permafrost.stick_pile": "Мёрзлые палки",
 "block.permafrost.pebble_pile": "Камушки",
 "item.permafrost.pebble": "Камушек", "item.permafrost.frozen_clod": "Мёрзлый ком",
 "item.permafrost.frozen_pebbles": "Мёрзлый камушек", "item.permafrost.frozen_coal": "Мёрзлый уголь",
 "item.permafrost.frozen_raw_iron": "Мёрзлое сырое железо",
 "item.permafrost.frozen_stick": "Мёрзлая палка", "item.permafrost.fire_starter": "Огниво трением",
 "block.permafrost.campfire": "Костёр", "block.permafrost.stone_hearth": "Каменный очаг",
 "item.permafrost.dirt_clod": "Ком земли", "item.permafrost.ice_shard": "Осколок льда",
 "item.permafrost.sharpened_shard": "Заострённый осколок", "item.permafrost.flask": "Фляга", "item.permafrost.thermos": "Термос",
 "effect.permafrost.heat_loss": "Потеря тепла", "effect.permafrost.heat_gain": "Согревание",
 "effect.permafrost.per_second": "/с",
 "item.permafrost.frozen_rabbit": "Мёрзлая крольчатина", "item.permafrost.frozen_mutton": "Мёрзлая баранина",
 "item.permafrost.frozen_wolf_meat": "Мёрзлая волчатина", "item.permafrost.frozen_bear_meat": "Мёрзлая медвежатина",
 "item.permafrost.wolf_meat": "Сырая волчатина", "item.permafrost.bear_meat": "Сырая медвежатина",
 "item.permafrost.cooked_wolf_meat": "Жареная волчатина", "item.permafrost.cooked_bear_meat": "Жареная медвежатина",
 "item.permafrost.sheep_hide": "Овечья шкура", "item.permafrost.wolf_hide": "Волчья шкура",
 "item.permafrost.bear_hide": "Медвежья шкура", "item.permafrost.fat": "Жир",
 "item.permafrost.stone_knife": "Каменный нож", "item.permafrost.bone_knife": "Костяной нож",
 "item.permafrost.frost_essence": "Эссенция мерзлоты",
 "item.permafrost.frost_elemental_spawn_egg": "Яйцо призыва элементаля мерзлоты",
 "item.permafrost.frost_zombie_spawn_egg": "Яйцо призыва морозного зомби",
 "entity.permafrost.frost_elemental": "Элементаль мерзлоты", "entity.permafrost.frost_zombie": "Морозный зомби",
 "entity.permafrost.carcass": "Туша", "entity.permafrost.frost_orb": "Ледяная сфера",
 "item.permafrost.frozen_sand_pinch": "Мёрзлая горсть песка", "item.permafrost.sand_pinch": "Горсть песка",
 "item.permafrost.frozen_flint": "Мёрзлый кремень", "item.permafrost.stone_pickaxe": "Каменная кирка",
 "item.permafrost.stone_axe": "Каменный топор", "item.permafrost.stone_shovel": "Каменная лопата",
 "item.permafrost.stone_hoe": "Каменная мотыга", "item.permafrost.stone_sword": "Каменный меч",
 "block.permafrost.leather_sieve": "Кожаное сито", "block.permafrost.iron_sieve": "Железное сито",
 "block.permafrost.conifer_sapling": "Росток ёлки",
 "item.permafrost.conifer_needles": "Хвоя", "item.permafrost.pine_cone": "Шишка",
 "item.permafrost.flint_spike": "Кремниевый штык"}
en.update(ARMOR_LANG_EN)
ru.update(ARMOR_LANG_RU)
en.update({"item.permafrost.frozen_wool_tuft": "Frozen Wool Tuft", "item.permafrost.wool_tuft": "Wool Tuft",
           "block.permafrost.torch": "Torch", "block.permafrost.wall_torch": "Wall Torch",
           "item.permafrost.bone_needle": "Bone Needle", "item.permafrost.frost_glass": "Frost Glass",
           "item.permafrost.sleeping_bag": "Sleeping Bag", "item.permafrost.frost_spider_spawn_egg": "Frost Spider Spawn Egg",
           "entity.permafrost.frost_spider": "Frost Spider"})
ru.update({"item.permafrost.frozen_wool_tuft": "Мёрзлый кусочек шерсти", "item.permafrost.wool_tuft": "Кусочек шерсти",
           "block.permafrost.torch": "Факел", "block.permafrost.wall_torch": "Факел",
           "item.permafrost.bone_needle": "Костяная игла", "item.permafrost.frost_glass": "Мёрзлое стекло",
           "item.permafrost.sleeping_bag": "Спальный мешок", "item.permafrost.frost_spider_spawn_egg": "Яйцо призыва ледяного паука",
           "entity.permafrost.frost_spider": "Ледяной паук"})
w(f'assets/{MOD}/lang/en_us.json', en)
w(f'assets/{MOD}/lang/ru_ru.json', ru)

# ---------------------------------------------------------------- meta
w('pack.mcmeta', {"pack": {"description": "Permafrost resources", "pack_format": 9}})
w('META-INF/mods.toml', '''modLoader="javafml"
loaderVersion="[43,)"
license="All Rights Reserved"

[[mods]]
modId="permafrost"
version="0.9.0"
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
