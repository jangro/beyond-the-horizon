// priority: 10

/**
 * @file Ore processing for ores that some or all of the pack's machines don't support by themselves.
 *
 * Yields match the other ores: about twice what the ore drops, a bit less from the hand squeezer.
 * See also enderio.js, create.js, immersiveengineering.js and integrateddynamics.js.
 */

/**
 * Ore Processing Recipe Event Handler
 */
ServerEvents.recipes(event => {
  const ID_PREFIX = 'bth:ore_processing/';

  // Amounts are [guaranteed count, bonus chance, bonus chance, ...], each bonus being one more item.
  const YIELDS = {
    // Ores that drop one item
    single: { crushing: [1, 0.75], crushing_deepslate: [2, 0.25], sag_milling: [1, 0.33], mechanical_squeezer: [1, 0.5, 0.5], squeezer: [1, 0.5], crusher: [2] },
    // Ores that drop 2-5 items, same as copper
    several: { crushing: [5, 0.25], crushing_deepslate: [7, 0.25], sag_milling: [5, 0.33], mechanical_squeezer: [6, 0.5, 0.5], squeezer: [4, 0.5, 0.5], crusher: [6] },
    // Ores that drop around 4 items
    four: { crushing: [7], sag_milling: [5, 0.33], mechanical_squeezer: [7, 0.5, 0.5], squeezer: [5, 0.5, 0.5], crusher: [8] },
    // Same as in the squeezers and the Sag Mill. Their crusher recipes are in kubejs/data/bth/recipes/ore_processing,
    // because our crusher schema can't write bonus items.
    debris: { crushing: [1, 0.75] },
    stella: { crushing: [1, 0.5] },
    // Same as the vanilla ores
    redstone: { crushing: [6, 0.5] },
    coal: { crushing: [3, 0.75] },
  };

  const ALL = ['crushing', 'sag_milling', 'mechanical_squeezer', 'squeezer', 'crusher'];
  const NOT_CREATE = ['sag_milling', 'mechanical_squeezer', 'squeezer', 'crusher'];

  const MACHINES = {
    crushing: (ore, output, amounts, stone) => ({
      "type": "create:crushing",
      "ingredients": [{ "item": ore }],
      "processingTime": 350,
      "results": [{ "item": output, "count": amounts[0] }]
        .concat(amounts.slice(1).map((chance) => ({ "item": output, "chance": chance })))
        .concat([{ "item": "create:experience_nugget", "chance": 0.75 }])
        .concat(stone ? [{ "item": stone, "chance": 0.125 }] : [])
    }),
    sag_milling: (ore, output, amounts, stone) => ({
      "type": "enderio:sag_milling",
      "energy": 2400,
      "input": { "item": ore },
      "outputs": [{ "chance": 1.0, "item": { "count": amounts[0], "item": output }, "optional": false }]
        .concat(amounts.slice(1).map((chance) => ({ "chance": chance, "item": { "item": output }, "optional": false })))
        .concat(stone ? [{ "chance": 0.15, "item": { "item": stone }, "optional": false }] : [])
    }),
    mechanical_squeezer: (ore, output, amounts) => ({
      "type": "integrateddynamics:mechanical_squeezer",
      "item": ore,
      "result": {
        "items": [{ "item": { "item": output, "count": amounts[0] } }]
          .concat(amounts.slice(1).map((chance) => ({ "item": output, "chance": chance })))
      },
      "duration": 40
    }),
    squeezer: (ore, output, amounts) => ({
      "type": "integrateddynamics:squeezer",
      "item": ore,
      "result": {
        "items": [{ "item": { "item": output, "count": amounts[0] } }]
          .concat(amounts.slice(1).map((chance) => ({ "item": output, "chance": chance })))
      }
    }),
  };

  // [ore, output, yield, stone it's found in, machines that need a recipe]
  [
    // Aether
    ['aether:ambrosium_ore', 'aether:ambrosium_shard', 'single', 'aether:holystone', NOT_CREATE],
    ['aether:zanite_ore', 'aether:zanite_gemstone', 'single', 'aether:holystone', NOT_CREATE],
    ['deep_aether:skyjade_ore', 'deep_aether:skyjade', 'single', 'aether:holystone', ALL],

    // Alex's Caves
    ['alexscaves:coprolith_coal_ore', 'minecraft:coal', 'coal', 'alexscaves:coprolith', ['crushing']],
    ['alexscaves:galena_iron_ore', 'create:crushed_raw_iron', 'single', 'alexscaves:galena', ['crushing']],
    ['alexscaves:guanostone_redstone_ore', 'minecraft:redstone', 'redstone', 'alexscaves:guanostone', ['crushing']],
    ['alexscaves:radrock_uranium_ore', 'alexscaves:uranium', 'single', 'alexscaves:radrock', ['crushing', 'crusher']],

    // Create
    ['create:zinc_ore', 'create:crushed_raw_zinc', 'single', null, ['crusher']],
    ['create:deepslate_zinc_ore', 'create:crushed_raw_zinc', 'single', null, ['crusher']],

    // Enlightened End
    ['enlightened_end:adamantite_node', 'enlightened_end:adamantite_nugget', 'four', 'minecraft:end_stone', ALL],
    ['enlightened_end:bismuth_ore', 'enlightened_end:raw_bismuth', 'single', 'minecraft:end_stone', ALL],
    ['enlightened_end:irradium_ore', 'enlightened_end:raw_irradium', 'single', 'minecraft:end_stone', ALL],
    ['enlightened_end:malachite_ore', 'enlightened_end:malachite', 'single', 'minecraft:end_stone', ALL],

    // Forbidden and Arcanus
    ['forbidden_arcanus:arcane_crystal_ore', 'forbidden_arcanus:arcane_crystal', 'single', 'minecraft:cobblestone', ALL],
    ['forbidden_arcanus:deepslate_arcane_crystal_ore', 'forbidden_arcanus:arcane_crystal', 'single', 'minecraft:cobbled_deepslate', ALL],
    ['forbidden_arcanus:stella_arcanum', 'forbidden_arcanus:stellarite_piece', 'stella', null, ['crushing']],
    ['forbidden_arcanus:xpetrified_ore', 'forbidden_arcanus:xpetrified_orb', 'single', 'minecraft:cobblestone', ALL],

    // Immersive Engineering
    ['immersiveengineering:ore_uranium', 'alexscaves:uranium', 'single', 'minecraft:cobblestone', ['crushing', 'crusher']],
    ['immersiveengineering:deepslate_ore_uranium', 'alexscaves:uranium', 'single', 'minecraft:cobbled_deepslate', ['crushing', 'crusher']],

    // Iron's Spells
    ['irons_spellbooks:mithril_ore', 'irons_spellbooks:raw_mithril', 'single', null, ['crusher']],
    ['irons_spellbooks:deepslate_mithril_ore', 'irons_spellbooks:raw_mithril', 'single', null, ['crusher']],

    // Minecraft
    ['minecraft:ancient_debris', 'minecraft:netherite_scrap', 'debris', null, ['crushing']],

    // Phantasm
    ['phantasm:cirite_iron_ore', 'create:crushed_raw_iron', 'single', null, ['crushing']],
    ['phantasm:raw_purpur_coal_ore', 'minecraft:coal', 'coal', 'phantasm:raw_purpur', ['crushing']],

    // Rats
    ['rats:cheese_ore', 'rats:cheese', 'four', 'minecraft:cobblestone', ALL],
    ['rats:oratchalcum_ore', 'rats:raw_oratchalcum', 'single', 'minecraft:cobblestone', ALL],
    ['rats:ratlantean_gem_ore', 'rats:gem_of_ratlantis', 'single', 'minecraft:cobblestone', ALL],

    // Sully's Mod
    ['sullysmod:jade_ore', 'sullysmod:rough_jade', 'several', 'minecraft:cobblestone', ALL],
    ['sullysmod:deepslate_jade_ore', 'sullysmod:rough_jade', 'several', 'minecraft:cobbled_deepslate', ALL],
  ].forEach(([ore, output, yieldName, stone, machines]) => {
    if (!Item.exists(ore) || !Item.exists(output)) {
      console.warn(`Ore processing: ${ore} or ${output} doesn't exist`);
      return;
    }
    const amounts = YIELDS[yieldName];
    machines.forEach((machine) => {
      const amount = machine == 'crushing' && ore.includes('deepslate') ? amounts.crushing_deepslate : amounts[machine];
      const id = `${ID_PREFIX}${machine}/${ore.replace(':', '/')}`;
      if (machine == 'crusher') {
        event.recipes.immersiveengineering.crusher(`${amount[0]}x ${output}`, ore).id(id);
      } else {
        event.custom(MACHINES[machine](ore, output, amount, stone)).id(id);
      }
    });
  });
});
