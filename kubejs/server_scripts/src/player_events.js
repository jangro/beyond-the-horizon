// priority: 5                  

/**
 * @file First Start Script - Handles the first time a player joins a world (whether single- or multiplayer).
 * 
 * This includes things like introductory chat messages + links, starting items, and anything else that needs 
 * to be set just once the first time a player connects.
 */

/**
 * Player Login Event Handler
 */
PlayerEvents.loggedIn(event => {
  if (!event.player.stages.has('first_start')) {
    event.player.stages.add('first_start');

    event.player.tell(Text.translate('bth.chat.first_start_message'));

    event.player.give(Item.of('eccentrictome:tome', ECCENTRIC_TOME_NBT));

    // Give player a wallet with slightly random amount of coins
    let count = 3 + Math.floor(7 * Math.random());
    event.player.give(Item.of('lightmanscurrency:wallet_leather', '{Items:[{Count:' + count + 'b,Slot:0b,id:"rats:tiny_coin"}]}'));

    // Give player some random starter food
    let index = Math.floor(FIRST_START_FOODS.length * Math.random());
    event.player.give(Item.of(FIRST_START_FOODS[index], 8));
  }

  if (!event.player.stages.has('first_start_v2')) {
    event.player.stages.add('first_start_v2');

    // Give player 3 ancient cookies for random teleportation
    event.player.give('3x bth:ancient_cookie');
  }

  // Note: If added to in the future, creating multiple stages would allow players updating the pack to receive any new
  // "first start" items / settings / whatever.
  // eg. instead of 'first_start', use 'first_start_v2', 'first_start_v3' to allow versioning the first start script.
});


CommonAddedEvents.playerChangeDimension(event => {
  const newLevel = event.getNewLevel(); // LevelJS object
  const newDim = newLevel.dimension.toString();

  if (newDim === 'aether:the_aether') {
    if (!event.player.stages.has('entered_aether')) {
      event.player.stages.add('entered_aether');
      event.player.give(Item.of('paraglider:paraglider'));
      event.player.give(Item.of('aether:book_of_lore'));
    }
  }
});

/**
 * Nomadic Tents: players sometimes fall through the tent floor into the void right after entering
 * a tent (more often with an Aether parachute or high ping, or when pushed back through the door).
 * https://github.com/skyjay1/Nomadic-Tents/issues/93
 * Every tent is built at 0, 64, 0 in its own dimension and its floor never reaches below y=56, so
 * anyone below y=50 there has fallen out. Put them back at the tent entrance, facing in.
 */
const TENT_RESCUE_Y = 50;
const tentRescuesPending = new Set();

global.rescueFromTentVoid = (player) => {
  const id = String(player.uuid);
  if (tentRescuesPending.has(id)) { return; }
  tentRescuesPending.add(id);
  // Teleport on the next server tick: a teleport made during the player's own tick is undone by
  // the server restoring the player's last known position right after the tick.
  player.server.scheduleInTicks(1, () => {
    tentRescuesPending.delete(id);
    player.stopRiding();
    player.server.runCommandSilent(`execute in ${player.level.dimension} run tp ${id} 1.5 64.125 0.5 270 0`);
    player.setMotion(0, 0, 0);
    player.fallDistance = 0;
    console.info(`Rescued ${player.username} from the void in ${player.level.dimension}`);
  });
};

PlayerEvents.tick(event => {
  const player = event.player;
  if (player.y < TENT_RESCUE_Y && player.level.dimension.namespace == 'nomadictents') {
    global.rescueFromTentVoid(player);
  }
});
