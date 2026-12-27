// priority: 10

/**
 * @file Shared boss kills. Minecraft only credits one player with a kill, so in a group only that
 * player got the boss' advancement (and its heart container and Journey deed). Here everyone who hit
 * the boss, or is near it when it dies, gets the same credit.
 *
 * Bosses that already share credit (e.g. Botania's Gaia Guardian) don't belong in this list.
 */

const $CriteriaTriggers = Java.loadClass('net.minecraft.advancements.CriteriaTriggers');

/**
 * Bosses to share credit for.
 * @const {!string[]}
 */
const SHARED_CREDIT_BOSSES = [
  'aether:slider',
  'lost_aether_content:aerwhale_king',
  'minecraft:ender_dragon',
  'minecraft:husk', // Better Desert Temples' pharaoh, see isSharedCreditBoss
];

/**
 * Players within this many blocks of the dying boss get credit even if they never hit it.
 * @const {number}
 */
const SHARED_CREDIT_RANGE = 50;

/** Prefix of the persistent data keys that record who hit a boss. */
const SHARED_CREDIT_KEY = 'bth_hit_by_';

/**
 * The pharaoh is a husk wearing a player head; all other husks are ignored.
 */
function isSharedCreditBoss(entity) {
  return entity.type != 'minecraft:husk' || entity.headArmorItem.id == 'minecraft:player_head';
}

SHARED_CREDIT_BOSSES.forEach(boss => {
  // Remember who hit the boss. Saved with the entity, so it survives a server restart mid-fight.
  EntityEvents.hurt(boss, event => {
    const attacker = event.source.player;
    if (attacker && isSharedCreditBoss(event.entity)) {
      event.entity.persistentData.putBoolean(SHARED_CREDIT_KEY + attacker.stringUuid, true);
    }
  });

  EntityEvents.death(boss, event => {
    const entity = event.entity;
    const killer = entity.killCredit;
    // Same rule as the game: no credit for anyone unless a player gets the kill.
    if (!killer || !killer.isPlayer() || !isSharedCreditBoss(entity)) {
      return;
    }

    event.server.players.forEach(player => {
      if (player.stringUuid == killer.stringUuid) {
        return; // the game credits the killer itself
      }
      const hitBoss = entity.persistentData.contains(SHARED_CREDIT_KEY + player.stringUuid);
      const isNear = !player.isSpectator()
        && player.level.dimension.toString() == entity.level.dimension.toString()
        && player.distanceToEntity(entity) <= SHARED_CREDIT_RANGE;
      if (hitBoss || isNear) {
        $CriteriaTriggers.PLAYER_KILLED_ENTITY.trigger(player, entity, event.source);
      }
    });
  });
});
