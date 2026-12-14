// Remaps registry IDs that mods renamed between pack versions, so blocks and items in
// existing worlds keep their identity instead of being deleted on world load.
// A mapping is only remapped when the new ID exists; anything else is left to Forge.

const $ForgeRegistries = Java.loadClass('net.minecraftforge.registries.ForgeRegistries')

// [pattern, replacement] applied to the full "namespace:path" string, first match wins.
const RENAMES = [
  // Every Compat no longer generates archwood chests because Ars Nouveau has its own.
  [/^everycomp:(q|abnww)\/ars_nouveau\/blue_archwood_(trapped_)?chest$/, 'ars_nouveau:archwood_chest'],
  // Moonlight 2.16.39 detects the Ars Nouveau wood type as "archwood" instead of "blue_archwood"
  // (affects Every Compat, Supplementaries Squared, Diagonal Walls, ... variants).
  [/blue_archwood/, 'archwood'],
  // Phantasm 1.4: cirite_bricks_slab -> cirite_brick_slab, crystal_tiles_stairs -> crystal_tile_stairs, ...
  [/^(phantasm:.*)_bricks_(slab|stairs)$/, '$1_brick_$2'],
  [/^(phantasm:.*)_tiles_(slab|stairs)$/, '$1_tile_$2'],
  [/^(v_slab_compat:phantasm\/.*)_bricks_vertical_slab$/, '$1_brick_vertical_slab'],
  [/^(v_slab_compat:phantasm\/.*)_tiles_vertical_slab$/, '$1_tile_vertical_slab'],
  // Phantasm 1.4 ships its own Farmer's Delight cabinet.
  [/^everycomp:fd\/phantasm\/pream_cabinet$/, 'phantasm:pream_cabinet'],
]

function remapAll(event, key, registry) {
  event.getAllMappings(key).forEach(mapping => {
    const id = String(mapping.getKey())
    for (const [pattern, replacement] of RENAMES) {
      if (!pattern.test(id)) continue
      const target = id.replace(pattern, replacement)
      const rl = new ResourceLocation(target)
      if (registry.containsKey(rl)) {
        mapping.remap(registry.getValue(rl))
        console.info(`Remapped ${id} -> ${target}`)
      } else {
        console.warn(`No remap target ${target} for missing ${id}`)
      }
      break
    }
  })
}

ForgeEvents.onEvent('net.minecraftforge.registries.MissingMappingsEvent', event => {
  remapAll(event, $ForgeRegistries.Keys.BLOCKS, $ForgeRegistries.BLOCKS)
  remapAll(event, $ForgeRegistries.Keys.ITEMS, $ForgeRegistries.ITEMS)
})
