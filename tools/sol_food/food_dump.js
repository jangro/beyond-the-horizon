// Dumps every food and every recipe that makes food, for tools/sol_food/gen.py.
// Copy to <instance>/kubejs/server_scripts/ (not part of the pack), create <instance>/kubejs/exported/,
// then in game: /reload and /kubejs custom_command fooddump  -> kubejs/exported/food_dump.json

const $SolConfig = Java.loadClass('vice.sol_valheim.ModConfig')
const toArr = x => { const a = []; if (x == null) return a; const n = (typeof x.size === 'function') ? x.size() : x.length; for (let i = 0; i < n; i++) a.push((typeof x.get === 'function') ? x.get(i) : x[i]); return a }

function dumpRecipe(r, ra, foods, foodIds, foodStacks) {
  var out = null
  try { out = r.getResultItem(ra) } catch (e) {}
  if (!out || out.isEmpty()) return null
  var outId = String(out.getItem().arch$registryName())
  if (!foods[outId]) return null
  var ings = []
  var err = null
  try {
    var ingList = toArr(r.getIngredients())
    for (var i = 0; i < ingList.length; i++) {
      var m = []
      for (var k = 0; k < foodStacks.length; k++) {
        if (ingList[i].test(foodStacks[k])) m.push(foodIds[k])
      }
      ings.push({foods: m})
    }
  } catch (e) { err = String(e) }
  return {id: String(r.getId()), type: String(r.getType()), out: outId, count: out.getCount(), ings: ings, err: err}
}

ServerEvents.customCommand('fooddump', event => {
  const server = event.server
  const foods = {}

  Item.getTypeList().forEach(idj => {
    const id = String(idj)
    const stack = Item.of(id)
    const item = stack.item
    let fp = null
    try { fp = item.getFoodProperties() } catch (e) {}
    const anim = String(stack.getUseAnimation())
    if (!fp && anim != 'DRINK' && id != 'minecraft:cake') return
    let sol = null
    try {
      const c = $SolConfig.getFoodConfig(item)
      if (c) sol = {
        nutrition: c.nutrition, sat: c.saturationModifier, regenMod: c.healthRegenModifier,
        hearts: c.getHearts(), regen: c.getHealthRegen(), timeSec: c.getTime() / 20,
        extra: c.extraEffects.map(x => String(x.ID)),
      }
    } catch (e) { sol = {error: String(e)} }
    const effects = []
    if (fp) fp.getEffects().forEach(p => {
      const inst = p.getFirst()
      effects.push({id: String(inst.getEffect().getDescriptionId()), dur: inst.getDuration(), amp: inst.getAmplifier(), chance: p.getSecond()})
    })
    foods[id] = {
      name: String(stack.getHoverName().getString()),
      anim: anim,
      nutrition: fp ? fp.getNutrition() : null,
      sat: fp ? fp.getSaturationModifier() : null,
      meat: fp ? fp.isMeat() : false,
      fast: fp ? fp.isFastFood() : false,
      always: fp ? fp.canAlwaysEat() : false,
      effects: effects,
      remainder: String(item.getCraftingRemainingItem ? (item.getCraftingRemainingItem() || '') : ''),
      sol: sol,
    }
  })

  var recipes = []
  var ra = server.registryAccess()
  var foodIds = Object.keys(foods)
  var foodStacks = foodIds.map(function (id) { return Item.of(id) })
  var all = server.getRecipeManager().getRecipes().toArray()
  for (var ri = 0; ri < all.length; ri++) {
    var rec = dumpRecipe(all[ri], ra, foods, foodIds, foodStacks)
    if (rec) recipes.push(rec)
  }

  JsonIO.write('kubejs/exported/food_dump.json', {foods: foods, recipes: recipes})
  console.info(`food dump done`); server.tell(`food dump: ${Object.keys(foods).length} foods, ${recipes.length} recipes`)
})
