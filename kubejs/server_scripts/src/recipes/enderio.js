// priority: 10

/**
 * @file Recipe additions for EnderIO's crafting methods.
 *
 */

/**
 * EnderIO Recipe Event Handler
 */
ServerEvents.recipes(event => {
  const ID_PREFIX = 'bth:enderio/';

  // Cake Base (changed to accept tag as input)
  event.custom({
    "type": "enderio:alloy_smelting",
    "energy": 2000,
    "experience": 0.3,
    "inputs": [
      {
        "count": 3,
        "ingredient": {
          "tag": "forge:flour/wheat"
        }
      },
      {
        "count": 1,
        "ingredient": {
          "item": "minecraft:egg"
        }
      }
    ],
    "result": {
      "count": 2,
      "item": "enderio:cake_base"
    }
  }).id(`${ID_PREFIX}alloy_smelting/cake_base`);

  // Replace incubation fried egg output with farmer's delight fried egg
  event.custom({
    "type": "enderio:alloy_smelting",
    "energy": 2000,
    "experience": 0.1,
    "inputs": [
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:eggs"
        }
      }
    ],
    "result": {
      "item": "farmersdelight:fried_egg"
    }
  }).id(`${ID_PREFIX}alloy_smelting/fried_egg`);

  // The output replacement doesn't work for alloy furnace so remove and re-add uranium smelting recipes
  // TODO: schema for alloy furnace and sagmill
  event.custom({
    "type": "enderio:alloy_smelting",
    "energy": 1500,
    "experience": 1.0,
    "inputs": [
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:ores/uranium"
        }
      }
    ],
    "result": {
      "item": "alexscaves:uranium"
    }
  }).id(`${ID_PREFIX}alloy_smelting/uranium`);

  // Ender IO copies furnace recipes to its smelters, but skips those that are conditional, added by a script or
  // have their type written as "smelting" instead of "minecraft:smelting". Add the ones it misses.
  [
    ['forbidden_arcanus:edelwood_log', 'forbidden_arcanus:dark_matter', 0.4],
    ['forbidden_arcanus:rotten_leather', 'minecraft:leather', 0],
    ['irons_spellbooks:arcane_debris', 'irons_spellbooks:arcane_salvage', 0.1],
    ['irons_spellbooks:raw_mithril', 'irons_spellbooks:mithril_scrap', 40],
    ['minecraft:terracotta', 'clayworks:glazed_terracotta', 0.1],
    ['oceansdelight:elder_guardian_slice', 'oceansdelight:cooked_elder_guardian_slice', 0.65],
    ['oceansdelight:guardian_tail', 'oceansdelight:cooked_guardian_tail', 0.45],
    ['oceansdelight:stuffed_cod', 'oceansdelight:cooked_stuffed_cod', 0.35],
    ['oceansdelight:tentacle_on_a_stick', 'oceansdelight:baked_tentacle_on_a_stick', 0.35],
    ['sullysmod:deepslate_jade_ore', 'sullysmod:rough_jade', 0.7],
    ['sullysmod:jade_ore', 'sullysmod:rough_jade', 0.7],
    ['sullysmod:lanternfish', 'sullysmod:cooked_lanternfish', 0.35],
    ['sullysmod:piranha', 'sullysmod:cooked_piranha', 0.35],
  ].forEach(([input, output, experience]) => {
    event.custom({
      "type": "enderio:alloy_smelting",
      "energy": 1500,
      "experience": experience,
      "inputs": [{ "count": 1, "ingredient": { "item": input } }],
      "is_smelting": true,
      "result": { "item": output }
    }).id(`${ID_PREFIX}smelting/${input.replace(':', '/')}`);
  });

  // Electrum
  event.custom({
    "type": "enderio:alloy_smelting",
    "energy": 1500,
    "experience": 1.0,
    "inputs": [
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:dusts/electrum"
        }
      }
    ],
    "result": {
      "item": "createaddition:electrum_ingot"
    }
  }).id(`${ID_PREFIX}alloy_smelting/electrum_ingot_from_dust`);

  // Alloy smelting recipe for fluix crystal
  event.custom({
    "type": "enderio:alloy_smelting",
    "energy": 3200,
    "experience": 0.3,
    "inputs": [
      {
        "count": 1,
        "ingredient": {
          "item": "ae2:charged_certus_quartz_crystal"
        }
      },
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:dusts/redstone"
        }
      },
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:gems/quartz"
        }
      }
    ],
    "result": {
      "count": 2,
      "item": "ae2:fluix_crystal"
    }
  }).id(`${ID_PREFIX}alloy_smelting/fluix_crystal`);

  // Alloy smelting recipe for brass ingot
  event.custom({
    "type": "enderio:alloy_smelting",
    "energy": 3200,
    "experience": 0.3,
    "inputs": [
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:ingots/copper"
        }
      },
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:ingots/zinc"
        }
      }
    ],
    "result": {
      "count": 2,
      "item": "create:brass_ingot"
    }
  }).id(`${ID_PREFIX}alloy_smelting/brass_ingot`);

  // Alloy smelting recipe for constantan ingot
  event.custom({
    "type": "enderio:alloy_smelting",
    "energy": 3200,
    "experience": 0.3,
    "inputs": [
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:ingots/copper"
        }
      },
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:ingots/nickel"
        }
      }
    ],
    "result": {
      "count": 2,
      "item": "immersiveengineering:ingot_constantan"
    }
  }).id(`${ID_PREFIX}alloy_smelting/constantan_ingot`);

  // Alloy smelting recipe for electrum ingot
  event.custom({
    "type": "enderio:alloy_smelting",
    "energy": 3200,
    "experience": 0.3,
    "inputs": [
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:ingots/gold"
        }
      },
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:ingots/silver"
        }
      }
    ],
    "result": {
      "count": 2,
      "item": "createaddition:electrum_ingot"
    }
  }).id(`${ID_PREFIX}alloy_smelting/electrum_ingot`);

  // Alloy smelting recipe for steel ingot (like IE's blast furnace: iron + coal)
  event.custom({
    "type": "enderio:alloy_smelting",
    "energy": 4800,
    "experience": 0.3,
    "inputs": [
      {
        "count": 1,
        "ingredient": {
          "tag": "forge:ingots/iron"
        }
      },
      {
        "count": 1,
        "ingredient": {
          "tag": "minecraft:coals"
        }
      }
    ],
    "result": {
      "count": 1,
      "item": "immersiveengineering:ingot_steel"
    }
  }).id(`${ID_PREFIX}alloy_smelting/steel_ingot`);


  //
  // SAG MILLING
  //

  // Sag mill recipe for aluminum
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:ores/aluminum"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "count": 1,
          "item": "create:crushed_raw_aluminum"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "create:crushed_raw_aluminum"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:cobblestone"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/aluminum`);

  // Sag mill recipe for copper
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:ores/copper"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "count": 5,
          "item": "create:crushed_raw_copper"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "create:crushed_raw_copper"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:cobblestone"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/copper`);

  // Sag mill recipe for iron
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:ores/iron"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "create:crushed_raw_iron"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "create:crushed_raw_iron"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:cobblestone"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/iron`);

  // Sag mill recipe for gold
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:ores/gold"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "create:crushed_raw_gold"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "create:crushed_raw_gold"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:cobblestone"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/gold`);

  // Sag mill recipe for lead
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:ores/lead"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "create:crushed_raw_lead"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "create:crushed_raw_lead"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:cobblestone"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/lead`);

  // Sag mill recipe for obsidian
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:obsidian"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "create:powdered_obsidian"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "create:powdered_obsidian"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:obsidian"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/obsidian`);

  // Sag mill recipe for silver
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:ores/silver"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "create:crushed_raw_silver"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "create:crushed_raw_silver"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:cobblestone"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/silver`);

  // Sag mill recipe for uranium
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:ores/uranium"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "alexscaves:uranium"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "alexscaves:uranium"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:cobblestone"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/uranium`);

  // Sag mill recipe for zinc
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:ores/zinc"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "create:crushed_raw_zinc"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "create:crushed_raw_zinc"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:cobblestone"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/zinc`);

  // Sag mill recipe for nickel
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:ores/nickel"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "create:crushed_raw_nickel"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "create:crushed_raw_nickel"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:cobblestone"
        },
        "optional": false
      }
    ]
 }).id(`${ID_PREFIX}sag_milling/nickel`);

  // Sag mill recipe for certus quartz
  event.custom({
    "type": "enderio:sag_milling",
    "bonus": "none",
    "energy": 2400,
    "input": {
      "tag": "forge:gems/certus_quartz"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "ae2:certus_quartz_dust"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/certus_quartz`);

  // Sag mill recipe for fluix
  event.custom({
    "type": "enderio:sag_milling",
    "bonus": "none",
    "energy": 2400,
    "input": {
      "tag": "forge:gems/fluix"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "ae2:fluix_dust"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/fluix_crystal`);

  // Sag mill recipe for ancient debris
  // Base multiplier 1.75x
  // End steel grinding ball 2.4x
  // Vibrant grinding ball 3.6x
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 3600,
    "input": {
      "item": "minecraft:ancient_debris"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "minecraft:netherite_scrap"
        },
        "optional": false
      },
      {
        "chance": 0.75,
        "item": {
          "item": "minecraft:netherite_scrap"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/ancient_debris`);

  // Sag mill recipe for arcance debris
  // Base multiplier 1.75x
  // End steel grinding ball 2.4x
  // Vibrant grinding ball 3.6x
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 3600,
    "input": {
      "item": "irons_spellbooks:arcane_debris"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "irons_spellbooks:arcane_salvage"
        },
        "optional": false
      },
      {
        "chance": 0.75,
        "item": {
          "item": "irons_spellbooks:arcane_salvage"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/arcane_debris`);

  // Sag mill recipes for diamond, emerald and redstone
  // Lowered to match the other ores and machines (they gave 2.25x diamond/emerald and 8.2x redstone)
  [
    ['diamond', 'minecraft:diamond', 1, 0.33, ['enderio:powdered_coal', 0.1]],
    ['emerald', 'minecraft:emerald', 1, 0.33, null],
    ['redstone', 'minecraft:redstone', 6, 0.2, ['enderio:silicon', 0.8]],
  ].forEach(([ore, output, count, extraChance, byproduct]) => {
    const outputs = [
      { "chance": 1.0, "item": { "count": count, "item": output }, "optional": false },
      { "chance": extraChance, "item": { "item": output }, "optional": false },
    ];
    if (byproduct) {
      outputs.push({ "chance": byproduct[1], "item": { "item": byproduct[0] }, "optional": false });
    }
    outputs.push({ "chance": 0.15, "item": { "item": "minecraft:cobblestone" }, "optional": false });
    event.custom({
      "type": "enderio:sag_milling",
      "energy": 2400,
      "input": { "tag": `forge:ores/${ore}` },
      "outputs": outputs
    }).id(`${ID_PREFIX}sag_milling/${ore}`);
  });

  // Sag mill recipe for mithril
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:ores/mithril"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "irons_spellbooks:raw_mithril"
        },
        "optional": false
      },
      {
        "chance": 0.33,
        "item": {
          "item": "irons_spellbooks:raw_mithril"
        },
        "optional": false
      },
      {
        "chance": 0.15,
        "item": {
          "item": "minecraft:cobblestone"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/mithril`);

  // Sag mill recipe for stella arcanum
  // Base multiplier 1.3x
  // End steel grinding ball 2.2x
  // Vibrant grinding ball 3x
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 3600,
    "input": {
      "item": "forbidden_arcanus:stella_arcanum"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "forbidden_arcanus:stellarite_piece"
        },
        "optional": false
      },
      {
        "chance": 0.5,
        "item": {
          "item": "forbidden_arcanus:stellarite_piece"
        },
        "optional": false
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/stella_arcanum`);

  // Sag mill recipe for wheat (output create flour instead of enderio flour)
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 2400,
    "input": {
      "tag": "forge:crops/wheat"
    },
    "outputs": [
      {
        "chance": 1.0,
        "item": {
          "item": "create:wheat_flour"
        },
        "optional": false
      },
      {
        "chance": 0.25,
        "item": {
          "item": "create:wheat_flour"
        },
        "optional": true
      },
      {
        "chance": 0.2,
        "item": {
          "count": 1,
          "tag": "forge:seeds/wheat"
        },
        "optional": true
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/wheat`);

  // Sag mill recipe for rats garbage
  event.custom({
    "type": "enderio:sag_milling",
    "energy": 1500,
    "input": {
      "item": "rats:garbage_pile"
    },
    "outputs": [
      {
        "chance": 0.5,
        "item": {
          "item": "rats:plastic_waste"
        },
        "optional": true
      }
    ]
  }).id(`${ID_PREFIX}sag_milling/garbage_pile`);
});
