// priority: 10

/**
 * @file Recipe additions for Integrated Dynamics' crafting methods.
 *
 */

/**
 * Integrated Dynamics Recipe Event Handler
 * 
 * Note: When adding recipes, the convention is for the mechanical drying basin
 * to be 10x faster than the manual version (ie. duration set to one tenth the value).
 */
ServerEvents.recipes(event => {
  // Temp: Disable this script as the ID schema isn't finished:
  // FIXME / TODO: Enable this when the schema is ready.

  const ID_PREFIX = 'bth:integrateddynamics/';

  // Drying Basin
  // event.recipes.integrateddynamics.drying_basin(output, duration, fluid, item).id(`${ID_PREFIX}drying_basin/id_goes_here`);

  // Mechanical Drying Basin
  // event.recipes.integrateddynamics.mechanical_drying_basin(output, duration, fluid, item).id(`${ID_PREFIX}mechanical_drying_basin/id_goes_here`);

  // Squeezer
  // event.recipes.integrateddynamics.squeezer([Item.of('immersiveengineering:dust_hop_graphite')], Item.of('#forge:dusts/coal_coke', 8)).id(`${ID_PREFIX}squeezer/dust_hop_graphite_from_coal_coke`);
  if (Platform.isLoaded('irons_spellbooks')) {
    // event.recipes.integrateddynamics.squeezer([Item.of('irons_spellbooks:arcane_salvage'), Item.of('irons_spellbooks:arcane_salvage').withChance(0.75)], 'irons_spellbooks:arcane_debris').id(`${ID_PREFIX}squeezer/arcane_salvage_from_arcane_debris`);
  }
  
  // Starbunclemania
  if (Platform.isLoaded('starbunclemania')) {
    // event.recipes.integrateddynamics.squeezer(Fluid.of('starbunclemania:source_fluid 100'), 'ars_nouveau:sourceberry_bush').id(`${ID_PREFIX}squeezer/sourceberries`);
    // event.recipes.integrateddynamics.mechanical_squeezer(Fluid.of('starbunclemania:source_fluid 100'), 'ars_nouveau:sourceberry_bush', 20).id(`${ID_PREFIX}mechanical_squeezer/sourceberries`);
  }

  // Mechanical Squeezer
  // XXX: schema does not work
  // event.recipes.integrateddynamics.mechanical_squeezer([Item.of('immersiveengineering:dust_hop_graphite')], Item.of('#forge:dusts/coal_coke', 8), 40).id(`${ID_PREFIX}mechanical_squeezer/dust_hop_graphite_from_coal_coke`);
  // event.recipes.integrateddynamics.mechanical_squeezer([Item.of('irons_spellbooks:arcane_salvage'), Item.of('irons_spellbooks:arcane_salvage').withChance(0.75)], 'irons_spellbooks:arcane_debris', 40).id(`${ID_PREFIX}mechanical_squeezer/arcane_salvage_from_arcane_debris`);

  // Ores
  // The Mechanical Squeezer gives about as much as Create's Crushing Wheels, IE's Crusher and a Sag Mill with a
  // simple grinding ball. The hand squeezer gives a bit less. By default they give around twice that.
  // Outputs must be items: KubeJS drops the count from tag outputs of these recipes.
  // [recipe name, ore, output, mechanical squeezer, hand squeezer], where the last two are
  // [guaranteed count, [bonus count, chance], ...]
  [
    ['raw_aluminum', 'aluminum', 'immersiveengineering:raw_aluminum', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['raw_copper', 'copper', 'minecraft:raw_copper', [6, [1, 0.5], [1, 0.5]], [4, [1, 0.5], [1, 0.5]]],
    ['raw_gold', 'gold', 'minecraft:raw_gold', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['raw_iron', 'iron', 'minecraft:raw_iron', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['raw_lead', 'lead', 'eidolon:raw_lead', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['raw_mithril', 'mithril', 'irons_spellbooks:raw_mithril', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['raw_nickel', 'nickel', 'immersiveengineering:raw_nickel', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['raw_silver', 'silver', 'eidolon:raw_silver', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['raw_uranium', 'uranium', 'alexscaves:uranium', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['raw_zinc', 'zinc', 'create:raw_zinc', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['gem_diamond', 'diamond', 'minecraft:diamond', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['gem_emerald', 'emerald', 'minecraft:emerald', [1, [1, 0.5], [1, 0.5]], [1, [1, 0.5]]],
    ['gem_lapis', 'lapis', 'minecraft:lapis_lazuli', [10, [1, 0.5], [1, 0.5]], [7, [1, 0.5], [1, 0.5]]],
    ['gem_quartz', 'quartz', 'minecraft:quartz', [2, [1, 0.5]], [1, [1, 0.5], [1, 0.5]]],
    ['redstone', 'redstone', 'minecraft:redstone', [6, [1, 0.5], [1, 0.5]], [4, [1, 0.5], [1, 0.5]]],
    ['coal', 'coal', 'minecraft:coal', [3, [1, 0.5], [1, 0.5]], [2, [1, 0.5], [1, 0.5]]],
  ].forEach(([name, ore, output, mechanical, hand]) => {
    const addSqueezing = (type, amounts) => {
      const items = amounts.map((amount, i) => i == 0
        ? { "item": { "item": output, "count": amount } }
        : { "item": { "item": output, "count": amount[0] }, "chance": amount[1] });
      event.remove({id: `integrateddynamics:${type}/ore/${name}`});
      event.custom({
        "type": `integrateddynamics:${type}`,
        "item": { "tag": `forge:ores/${ore}` },
        "result": { "items": items },
        "duration": 40
      }).id(`${ID_PREFIX}${type}/ore/${name}`);
    };
    addSqueezing('mechanical_squeezer', mechanical);
    addSqueezing('squeezer', hand);
  });

  // Arcane debris
  event.custom({
    "type": "integrateddynamics:squeezer",
    "item": "irons_spellbooks:arcane_debris",
    "result": {
      "items": [
        {
          "item": "irons_spellbooks:arcane_salvage"
        },
        {
          "item": "irons_spellbooks:arcane_salvage",
          "chance": 0.75
        }
      ]
    }
  }).id(`${ID_PREFIX}squeezer/arcane_debris`);
  event.custom({
    "type": "integrateddynamics:mechanical_squeezer",
    "item": "irons_spellbooks:arcane_debris",
    "result": {
      "items": [
        {
          "item": "irons_spellbooks:arcane_salvage"
        },
        {
          "item": "irons_spellbooks:arcane_salvage",
          "chance": 0.75
        }
      ]
    },
    "duration": 40
  }).id(`${ID_PREFIX}mechanical_squeezer/arcane_debris`);

  // Stella arcanum
  event.custom({
    "type": "integrateddynamics:squeezer",
    "item": "forbidden_arcanus:stella_arcanum",
    "result": {
      "items": [
        {
          "item": "forbidden_arcanus:stellarite_piece"
        },
        {
          "item": "forbidden_arcanus:stellarite_piece",
          "chance": 0.5
        }
      ]
    }
  }).id(`${ID_PREFIX}squeezer/stella_arcanum`);
  event.custom({
    "type": "integrateddynamics:mechanical_squeezer",
    "item": "forbidden_arcanus:stella_arcanum",
    "result": {
      "items": [
        {
          "item": "forbidden_arcanus:stellarite_piece"
        },
        {
          "item": "forbidden_arcanus:stellarite_piece",
          "chance": 0.5
        }
      ]
    },
    "duration": 40
  }).id(`${ID_PREFIX}mechanical_squeezer/stella_arcanum`);

});
