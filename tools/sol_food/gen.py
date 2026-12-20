#!/usr/bin/env python3
"""Sol Valheim food balance for BTH.

Tiers every food from its recipe chain, gives HP and duration by tier, makes every dish at least as
good as its ingredients, and writes foodConfigs in config/sol_valheim/common.json5 plus review.csv.

Inputs (this folder):
  food_dump.json     every food and food recipe, from food_dump.js run in game (see README.md)
  placed_blocks.json placed food blocks (pies, cakes, feasts) and the slices/servings they give
  baseline.json      Sol Valheim values before the rebalance, used to order foods within a tier
Hand-set values: MANUAL, FIXED_TIER and LEGENDARY below.
"""
import json, re, csv, collections, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
CONFIG = os.path.join(REPO, 'config', 'sol_valheim', 'common.json5')

d = json.load(open(os.path.join(HERE, 'food_dump.json'))); F = d['foods']; R = d['recipes']
# Sol Valheim values before the rebalance; used only to order foods within a tier (keep fixed)
S = json.load(open(os.path.join(HERE, 'baseline.json')))
PLACED = json.load(open(os.path.join(HERE, 'placed_blocks.json')))

CUT = {'farmersdelight:cutting', 'sliceanddice:cutting', 'create:cutting'}
# HP range and duration range (minutes) per tier
TIERS = {0: (2, 4, 5, 10), 1: (5, 7, 20, 30), 2: (8, 10, 30, 45), 3: (11, 13, 45, 60), 4: (14, 16, 60, 75), 5: (18, 20, 75, 90)}
TIER_NAME = {0: 'raw', 1: 'cooked/simple', 2: 'meal', 3: 'hearty meal', 4: 'feast/complex', 5: 'legendary'}

# Keep as designed (nutrition, saturationModifier, healthRegenModifier)
MANUAL = {
    'bth:lembas_bread': (4, 6.25, 1.0, 'BTH mid-game super food (designed)'),
    'bth:nanobot_soda_bottle': (20, 2.5, 1.0, 'BTH end-game super food (designed)'),
}
FIXED_TIER = {'bth:pancake': 2, 'minecraft:cake': 2, 'miners_delight:copper_carrot': 2, 'minecraft:golden_carrot': 2}
LEGENDARY = {'minecraft:golden_apple', 'minecraft:enchanted_golden_apple', 'bth:fruit_of_grisaia', 'alexscaves:alex_meal'}
BUMP = re.compile(r'dragon|enchanted_golden|golden_gummy')  # end-game / rare ingredients: +1 tier

DISH = re.compile(r'noodle|soup|stew|curry|pasta|salad|sandwich|burger|pie|cake|roll|risotto|rice|platter|glazed|plate_of|bowl_of|with_|_and_|skewer|wrap|tart|sushi|omelet|porridge')

def excluded(k):
    v = F[k]; ns, name = k.split(':')
    if k == 'bth:ancient_cookie': return 'teleport item'
    if ns == 'railways': return 'paint pitcher'
    if ns == 'alexscaves' and re.search(r'(_block|_stairs|_slab|_wall|_door|bricks|_fence|_trapdoor|_pillar|^chiseled_)', name): return 'edible building block'
    if k in ('supplementaries:jar', 'supplementaries:soap', 'supplementaries:lumisene_bottle'): return 'not food'
    if v['nutrition'] is None and re.search(r'potion|flask|brew|vial|bucket', name): return 'effect drink / potion'
    if ns in ('irons_spellbooks', 'ars_nouveau', 'botania') and v['nutrition'] is None: return 'effect drink / potion'
    return None

DEPTH_TYPES = {'minecraft:smelting', 'minecraft:smoking', 'minecraft:campfire_cooking', 'minecraft:crafting_shaped',
    'minecraft:crafting_shapeless', 'farmersdelight:cooking', 'create:mixing', 'create:filling', 'create:compacting',
    'create:sequenced_assembly', 'farmersrespite:kettle_pouring', 'rats:chef', 'aether:enchanting'} | CUT
def counts(r):
    if r['type'] not in DEPTH_TYPES: return False
    if any(r['out'] in i['foods'] for i in r['ings']): return False          # uses its own result
    if re.search(r'from_slices?$|uncraft|unpack', r['id']) and r['type'] not in CUT: return False
    if r['type'].startswith('minecraft:crafting') and len(r['ings']) == 1: return False   # unpacking / 1:1 conversion
    if r['type'].startswith('minecraft:crafting'):
        kinds = {tuple(i['foods']) for i in r['ings'] if i['foods']}
        if len(kinds) == 1 and all(i['foods'] for i in r['ings']): return False   # one food only: conversion
        if len(kinds) == 1 and r['count'] > 1: return False   # one food split into portions (bucket -> bottles)
    return True
byout = collections.defaultdict(list)
for r in R:
    if r['out'] in F and counts(r): byout[r['out']].append(r)

EX = {k: excluded(k) for k in F}

# Portions: slices/servings. whole -> portion
PORTION = {}  # portion -> (whole or None, kind)
for blk, outs in PLACED.items():
    for o in outs:
        if o == blk: continue
        whole = o.replace('_slice', '') if o.endswith('_slice') and o.replace('_slice', '') in F else None
        if o.endswith('_slice'): PORTION[o] = (whole, 'slice')
        elif not any(x == o + '_slice' for x in outs): PORTION[o] = (None, 'feast serving')
for blk, outs in PLACED.items():
    if outs: continue
    ns, name = blk.split(':'); base = re.sub(r'_(block|feast)$', '', name)
    for k in F:
        kn = k.split(':')[1]
        if k.split(':')[0] == ns and kn != name and kn in (f'bowl_of_{base}', f'plate_of_{base}', f'{base}_serving', f'{base}_slice'):
            PORTION[k] = (None, 'feast serving')
for k in F:
    if k in PORTION: continue
    if k.endswith('_slice') or k.endswith('_cuts'):
        base = re.sub(r'_(slice|cuts)$', '', k)
        if base in F: PORTION[k] = (base, 'slice')
        elif re.search(r'(cake|pie|cheesecake|tart|pizza|quiche|roll|log)_slice$', k): PORTION[k] = (None, 'slice')

for k in F:
    if not EX[k] and k not in PORTION and k not in FIXED_TIER and k not in LEGENDARY and not k.startswith('minecolonies:') and not any(r['out'] == k for r in R) and (k.startswith('cosmopolitan:') or DISH.search(k.split(':')[1])):
        EX[k] = 'no recipe in pack (compat for missing mod)'

# Cutting a food into pieces: each piece follows its source (same HP, duration split by piece count)
CUTSRC = {}
for r in R:
    if r['type'] not in CUT or r['out'] not in F: continue
    srcs = [x for i in r['ings'] for x in i['foods'] if x != r['out']]
    if len(srcs) >= 1 and r['out'] not in PORTION:
        CUTSRC.setdefault(r['out'], (srcs[0], max(r['count'], 1)))
for k, (src, n) in CUTSRC.items():
    PORTION[k] = (src, f'cut from ({n} pieces)')

# Depth: raw 0, cooking +1, combining = 1 + max(food ing depth) (+1 with >= 3 ingredients). Cutting keeps depth.
INF = 99
D = {k: (0 if not byout.get(k) else INF) for k in F}
for _ in range(40):
    ch = False
    for fid, rs in byout.items():
        best = 0 if not rs else INF
        for r in rs:
            fd = [min(D[x] for x in i['foods']) for i in r['ings'] if i['foods']]
            if fd and max(fd) >= INF: continue
            base = max(fd) if fd else 0
            n = len({tuple(i['foods']) for i in r['ings'] if i['foods']}) if r['type'] == 'minecraft:crafting_shaped' else len(r['ings'])
            if r['type'] in CUT: v = base
            else: v = base + 1 + (1 if n >= 3 else 0)
            best = min(best, v)
        if best != D[fid]: D[fid] = best; ch = True
    if not ch: break
for k in D:
    if D[k] >= INF: D[k] = 0

def tier_of(k):
    if k in LEGENDARY: return 5, 'legendary list'
    if k in FIXED_TIER: return FIXED_TIER[k], 'set by hand'
    if k.startswith('minecolonies:') and not byout.get(k):
        n = F[k]['nutrition'] or 0
        return (0 if n <= 2 else 1 if n <= 6 else 2 if n <= 9 else 3), f'MineColonies colony food (its nutrition {n})'
    t = min(D[k], 4); why = f'recipe depth {D[k]}'
    if k in PORTION:
        whole, kind = PORTION[k]
        if whole and not EX.get(whole) and whole not in MANUAL: return None, f'{kind} of {whole}'
        if kind == 'feast serving': t = max(t, 4); why = 'feast serving'
        elif re.search(r'cake_slice$', k) and 'cheesecake' not in k: t = 2; why = 'cake slice (7 per cake)'
        else: t = max(t, 3); why = 'slice of a placed pie'
    if BUMP.search(k): t = min(t + 1, 5); why += ' +1 rare ingredient'
    return t, why

T = {}; WHY = {}
for k in F:
    if EX[k] or k in MANUAL: continue
    T[k], WHY[k] = tier_of(k)

# Dish tier must be above every ingredient's tier (cheapest option per slot), max tier 4
for _ in range(15):
    ch = False
    for fid, rs in byout.items():
        if T.get(fid) is None or T[fid] >= 5: continue
        for r in rs:
            if r['type'] in CUT: continue
            slots = [min((T[x] for x in i['foods'] if T.get(x) is not None), default=None) for i in r['ings'] if i['foods']]
            slots = [x for x in slots if x is not None]
            if slots and T[fid] <= max(slots) and not (max(slots) == 4 and T[fid] == 4):
                T[fid] = 5 if max(slots) == 5 else min(max(slots) + 1, 4); WHY[fid] += f'; above ingredient ({r["id"]})'; ch = True
    if not ch: break

# Position within tier from current HP (keeps relative order)
grp = collections.defaultdict(list)
for k, t in T.items():
    if t is not None: grp[t].append(k)
NEW = {}
for t, ks in grp.items():
    lo, hi, mlo, mhi = TIERS[t]
    ks.sort(key=lambda k: (S[k]['hp'], S[k]['mins']))
    for i, k in enumerate(ks):
        p = i / max(len(ks) - 1, 1)
        NEW[k] = {'hp': round(lo + (hi - lo) * p), 'mins': round(mlo + (mhi - mlo) * p, 1)}

# Monotonic: a dish beats its best food ingredient by >= 1 HP (cutting excluded). Portions of edible wholes follow the whole.
def apply_portions():
    for k, (whole, kind) in PORTION.items():
        if k in T and T[k] is None and whole in NEW:
            n = CUTSRC[k][1] if k in CUTSRC else 3
            NEW[k] = {'hp': NEW[whole]['hp'], 'mins': round(max(NEW[whole]['mins'] / n, 5), 1)}
for _ in range(5): apply_portions()
for _ in range(10):
    ch = False
    for fid, rs in byout.items():
        if fid not in NEW or (fid in PORTION and PORTION[fid][0]): continue
        for r in rs:
            if r['type'] in CUT: continue
            slots = [min((NEW[x]['hp'] for x in i['foods'] if x in NEW), default=None) for i in r['ings'] if i['foods']]
            slots = [x for x in slots if x is not None]
            if slots and NEW[fid]['hp'] < max(slots):
                NEW[fid]['hp'] = max(slots); WHY[fid] += '; matched top-tier ingredient'; ch = True
    apply_portions()
    if not ch: break
def to_cfg(hp, mins, regen=1.0):
    sat = round(mins * 60 / (360 * hp), 3)
    return {'nutrition': hp, 'saturationModifier': sat, 'healthRegenModifier': regen, 'extraEffects': []}

CFG = {}
for k, v in NEW.items():
    CFG[k] = to_cfg(v['hp'], v['mins'], 1.5 if T.get(k) == 5 else 1.0)
for k, (n, sat, rm, why) in MANUAL.items():
    CFG[k] = {'nutrition': n, 'saturationModifier': sat, 'healthRegenModifier': rm, 'extraEffects': []}

def eff(c):
    n = c['nutrition']; return max(n, 2), round(min(max(n * 0.1 * c['healthRegenModifier'], 0.25), 2), 2), round(max(360 * c['saturationModifier'] * n / 60, 5), 1)

rows = []
for k in sorted(F):
    v = F[k]; cur = S[k]
    if EX[k]:
        rows.append([k, v['name'], k.split(':')[0], '', 'excluded: ' + EX[k], cur['hp'], cur['mins'], '', '', '', v['anim'] == 'DRINK']); continue
    c = CFG[k]; hp, regen, mins = eff(c)
    t = T.get(k)
    if k in MANUAL: tier, why = 'manual', MANUAL[k][3]
    elif t is None: tier, why = 'portion', WHY[k]
    else: tier, why = f'{t} {TIER_NAME[t]}', WHY[k]
    rows.append([k, v['name'], k.split(':')[0], tier, why, cur['hp'], cur['mins'], hp, mins, regen, v['anim'] == 'DRINK'])

with open(os.path.join(HERE, 'review.csv'), 'w', newline='') as f:
    w = csv.writer(f)
    w.writerow(['id', 'name', 'mod', 'tier', 'reason', 'current_hp', 'current_min', 'new_hp', 'new_min', 'new_regen', 'drink'])
    w.writerows(rows)

# Write foodConfigs into the Sol Valheim config, keeping entries for foods this script doesn't set
txt = open(CONFIG).read()
i = txt.index('"foodConfigs"'); j = txt.index('{', i); depth = 0
for k in range(j, len(txt)):
    if txt[k] == '{': depth += 1
    elif txt[k] == '}':
        depth -= 1
        if depth == 0: end = k; break
old = json.loads(re.sub(r',(\s*[}\]])', r'\1', txt[j:end + 1]))
merged = {k: v for k, v in old.items() if k not in F or EX.get(k)}   # keep only foods we don't set
merged.update(CFG)
open(CONFIG, 'w').write(txt[:j] + json.dumps(dict(sorted(merged.items())), indent='\t').replace('\n', '\n\t') + txt[end + 1:])
print('wrote', len(merged), 'food entries to', os.path.relpath(CONFIG, REPO))

# Report
print('foods', len(F), 'configured', len(CFG), 'excluded', sum(1 for k in F if EX[k]))
print('excluded by reason', collections.Counter(EX[k] for k in F if EX[k]).most_common())
tc = collections.Counter(r[3].split(' ')[0] for r in rows if r[3]); print('tiers', sorted(tc.items()))
bad = 0
for fid, rs in byout.items():
    if fid not in CFG: continue
    for r in rs:
        slots = [min((CFG[x]['nutrition'] for x in i['foods'] if x in CFG), default=None) for i in r['ings'] if i['foods']]
        slots = [s for s in slots if s is not None]
        if not slots: continue
        if CFG[fid]['nutrition'] < max(slots) and not (r['type'] in CUT):
            bad += 1
            if bad <= 25: print('  downhill:', r['id'], fid, CFG[fid]['nutrition'], '<', max(slots))
print('recipes still downhill (non-cutting):', bad)
