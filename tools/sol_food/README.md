# Sol Valheim food balance

`gen.py` sets the Spice of Life: Valheim Edition values (`foodConfigs` in
`config/sol_valheim/common.json5`) for every food in the pack, and writes `review.csv`.

## Rules

- Each food gets a tier from its recipe chain: raw or gathered 0, cooking +1, combining foods is one
  tier above the best ingredient (+1 more with 3 or more ingredients). A dish is never worse than its
  ingredients.
- HP (2 HP = 1 heart) and duration by tier:

  | Tier | HP | Minutes |
  |---|---|---|
  | 0 raw | 2-4 | 5-10 |
  | 1 cooked/simple | 5-7 | 20-30 |
  | 2 meal | 8-10 | 30-45 |
  | 3 hearty meal | 11-13 | 45-60 |
  | 4 feast/complex | 14-16 | 60-75 |
  | 5 legendary | 18-20 | 75-90 |

- No food type is favoured (meat, vegetarian and vegan dishes of the same effort are equal).
- Pieces cut from a food (slices, tentacles, minced meat) keep its HP, with its duration split by
  the number of pieces. Cake slices are tier 2 (7 per cake), pie slices tier 3, feast servings tier 4.
- MineColonies colony foods use the mod's own food tiers.
- Not set: potions and effect drinks, paint pitchers, edible building blocks, and foods with no
  recipe in the pack.
- Hand-set foods: `MANUAL`, `FIXED_TIER` and `LEGENDARY` in `gen.py`.

## Updating after mod changes

1. Copy `food_dump.js` to the dev instance's `kubejs/server_scripts/`, create `kubejs/exported/`,
   then in game run `/reload` and `/kubejs custom_command fooddump`.
2. Copy `kubejs/exported/food_dump.json` here.
3. Run `python3 tools/sol_food/gen.py` and check `review.csv`.
