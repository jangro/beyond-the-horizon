// priority: 90

/**
 * @file Misc startup script contents for Beyond the Horizon.
 */

Platform.getInfo('bth').name = 'Beyond the Horizon';
Platform.mods.bth.name = 'Beyond the Horizon';
Platform.mods.kubejs.name = 'Beyond the Horizon';
Platform.mods.eidolon.name = 'Eidolon: Repraised'; // Fix missing space.
Platform.mods.tetra.name = 'Tetra'; // Fix capitalisation.
Platform.mods.tetracelium.name = 'Tetracelium'; // Fix capitalisation.
/**
 * Extra composter items. Chances match similar vanilla items (cactus/melon slice 0.5, baked potato 0.85).
 */
StartupEvents.postInit(event => {
  const compostables = Java.loadClass('net.minecraft.world.level.block.ComposterBlock').COMPOSTABLES;
  [
    ['ecologics:prickly_pear', 0.5],
    ['ecologics:cooked_prickly_pear', 0.85],
  ].forEach(([id, chance]) => compostables.put(Item.of(id).item, chance));
});
