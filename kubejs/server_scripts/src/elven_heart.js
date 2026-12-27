// priority: 10

/**
 * @file Credits players for trading an Ancient Diamond Coin for a Heart Container in the Alfheim
 * portal (a Journey quest). Botania doesn't record who made a trade, so everyone near the portal when
 * the Heart Container comes out gets the advancement. Being handed a Heart Container doesn't count.
 */

const $ElvenHeartXplat = Java.loadClass('vazkii.botania.xplat.XplatAbstractions');

/**
 * Players within this many blocks of the portal get credit.
 * @const {number}
 */
const ELVEN_HEART_RANGE = 16;

EntityEvents.spawned('minecraft:item', event => {
  const { entity, level } = event;
  if (entity.item.id != 'paraglider:heart_container') return;
  // Botania marks everything that comes out of the portal.
  if (!$ElvenHeartXplat.INSTANCE.itemFlagsComponent(entity).elvenPortalSpawned) return;

  level.players.forEach(player => {
    if (player.distanceToEntity(entity) <= ELVEN_HEART_RANGE) {
      player.unlockAdvancement('bth:exploration/elven_heart');
    }
  });
});
