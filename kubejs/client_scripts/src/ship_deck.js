//priority: 100

/**
 * @file Carries you along when you stand on the deck of a moving Small Ships ship.
 *
 * Small Ships makes decks solid but does not carry whoever stands on them, so the ship slides away underfoot.
 */

const SHIP_DECK_AIR_TICKS = 15; // How long a jump keeps you moving with the ship (20 ticks = 1 second).

// The ship you stand on and where it was last tick: { ship, x, z, yaw, air }
let shipDeck = null;
let shipDeckFailed = false;

/** The ship whose deck is directly under the player's feet, or null. */
function findShipUnderfoot(player) {
  let box = player.getBoundingBox();
  let feet = AABB.of(box.minX, box.minY - 0.2, box.minZ, box.maxX, box.minY + 0.05, box.maxZ);
  let ship = null;
  player.getLevel().getEntitiesWithin(feet).forEach(entity => {
    if (ship == null && String(entity.getType()) == 'smallships:ship_part') ship = entity.getParent();
  });
  return ship;
}

/** Moves the player by as much as the ship moved and turned since the last tick. */
function carryOnDeck(player, deck) {
  let ship = deck.ship;
  let offsetX = player.getX() - deck.x;
  let offsetZ = player.getZ() - deck.z;
  let turn = (ship.getYaw() - deck.yaw) * KMath.PI / 180; // Degrees to radians.
  let cos = Math.cos(turn);
  let sin = Math.sin(turn);
  let moveX = ship.getX() + offsetX * cos - offsetZ * sin - player.getX();
  let moveZ = ship.getZ() + offsetX * sin + offsetZ * cos - player.getZ();
  let distance = Math.abs(moveX) + Math.abs(moveZ);
  // Over 3 blocks in one tick is a teleport, not sailing. Written so that NaN is rejected too.
  if (!(distance >= 0.0001 && distance <= 3)) return;
  // Walls and blocks still stop the player.
  let target = player.getBoundingBox().move(moveX, 0, moveZ).deflate(0.01);
  if (!player.getLevel().noCollision(player, target)) return;
  player.setPos(player.getX() + moveX, player.getY(), player.getZ() + moveZ);
}

ClientEvents.tick(event => {
  if (shipDeckFailed) return;
  try {
    let player = event.player;
    if (!player || player.isPassenger() || player.isSpectator() || player.isInWater()) {
      shipDeck = null;
      return;
    }
    if (Client.isPaused()) return;

    if (shipDeck != null && shipDeck.ship.isRemoved()) shipDeck = null;
    if (shipDeck != null) carryOnDeck(player, shipDeck);

    let ship = null;
    let air = 0;
    if (player.onGround()) {
      ship = findShipUnderfoot(player);
    } else if (shipDeck != null && shipDeck.air < SHIP_DECK_AIR_TICKS) {
      ship = shipDeck.ship;
      air = shipDeck.air + 1;
    }
    shipDeck = ship == null ? null : { ship: ship, x: ship.getX(), z: ship.getZ(), yaw: ship.getYaw(), air: air };
  } catch (error) {
    shipDeckFailed = true;
    console.error('Ship deck carrying disabled until the next reload: ' + error);
  }
});
