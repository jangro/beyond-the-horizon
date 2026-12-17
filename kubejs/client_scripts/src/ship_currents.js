//priority: 100

/**
 * @file Makes Small Ships follow water currents (Streams Reflowing) while you are at the helm.
 *
 * Small Ships overwrites a ship's velocity every tick, which discards the push from flowing water.
 * The game of whoever is at the helm moves the ship, so this has to be a client script.
 * Ships with nobody at the helm stay put, as if at anchor.
 */

const SHIP_DRIFT_SPEED = 0.15; // Blocks per tick in a full-strength current (0.15 = 3 blocks/second). 0 = off.
const SHIP_DRIFT_EASING = 0.08; // How quickly a ship picks up, changes or loses its drift (0 to 1).
const SHIP_HELM_CURRENT = 0.4; // Share of the current still felt while you steer, row or sail. 1 = all of it, 0 = none.
const SHIP_REVERSE_SPEED = 0.08; // Extra speed (blocks per tick) while holding back, when the current lets go. 0 = Small Ships' own only.
const SHIP_FLOW_INTERVAL = 5; // Ticks between looks at the water under the ship. Higher = cheaper.
const SHIP_DRIFT_TYPES = [ // Ships that follow currents.
  'smallships:brigg',
  'smallships:caravel',
  'smallships:cog',
  'smallships:dhow',
  'smallships:drakkar',
  'smallships:galleon',
  'smallships:galley'
];
const $ShipDriftBlockPos = Java.loadClass('net.minecraft.core.BlockPos');
const $ShipDriftVec3 = Java.loadClass('net.minecraft.world.phys.Vec3');
const $ShipDriftPart = Java.loadClass('com.talhanation.smallships.world.entity.ship.hitbox.ShipPartEntity');

// The ship you are at the helm of: { ship; x, z: drift; flowX, flowZ: current under the hull; wait: ticks until the next look }
let shipDrift = null;
let shipDriftFailed = false;

/** Position of the water surface block at x/z near height y (it may drop a little downstream), or null for land. */
function findShipWater(level, x, y, z) {
  for (let drop = 0; drop <= 2; drop++) {
    let pos = new $ShipDriftBlockPos(Math.floor(x), y - drop, Math.floor(z));
    if (!level.getFluidState(pos).isEmpty()) return pos;
    if (!level.getBlockState(pos).isAir()) return null;
  }
  return null;
}

/** Measures the current under the hull, in blocks per tick. */
function readShipFlow(level, ship, drift) {
  let shipX = ship.getX();
  let shipZ = ship.getZ();
  let y = Math.floor(ship.getY() + 0.1);
  drift.flowX = 0;
  drift.flowZ = 0;

  // How far the hull reaches from the middle of the ship.
  let reach = 2;
  $ShipDriftPart.hullBoxes(ship).forEach(box => {
    reach = Math.max(reach, box.maxX - shipX, shipX - box.minX, box.maxZ - shipZ, shipZ - box.minZ);
  });
  reach = Math.min(reach, 8);

  // Strength is averaged separately from direction: in a bend, flows in different directions
  // would otherwise cancel out and leave the ship stranded.
  let flowX = 0;
  let flowZ = 0;
  let strength = 0;
  let wet = 0;
  for (let i = -1; i <= 1; i++) {
    for (let j = -1; j <= 1; j++) {
      let pos = findShipWater(level, shipX + i * reach * 0.6, y, shipZ + j * reach * 0.6);
      if (pos == null) continue;
      let flow = level.getFluidState(pos).getFlow(level, pos);
      flowX += flow.x();
      flowZ += flow.z();
      strength += Math.sqrt(flow.x() * flow.x() + flow.z() * flow.z());
      wet++;
    }
  }
  if (wet == 0) return;
  strength = Math.min(1, strength / wet);
  let length = Math.sqrt(flowX * flowX + flowZ * flowZ);
  if (strength < 0.05 || length < 0.01) return;
  drift.flowX = flowX / length * strength * SHIP_DRIFT_SPEED;
  drift.flowZ = flowZ / length * strength * SHIP_DRIFT_SPEED;
}

ClientEvents.tick(event => {
  if (shipDriftFailed || SHIP_DRIFT_SPEED == 0) return;
  try {
    let player = event.player;
    if (player && Client.isPaused()) return;
    let ship = player ? player.getVehicle() : null;
    if (!ship || SHIP_DRIFT_TYPES.indexOf(String(ship.getType())) < 0 || !ship.isControlledByLocalInstance()
      || !ship.hasHelmsman() || !ship.isInWater() || ship.isShipLeashed()) {
      shipDrift = null;
      return;
    }
    if (shipDrift == null || shipDrift.ship != ship) {
      shipDrift = { ship: ship, x: 0, z: 0, flowX: 0, flowZ: 0, wait: 0 };
    }
    let drift = shipDrift;
    if (--drift.wait < 0) {
      drift.wait = SHIP_FLOW_INTERVAL - 1;
      readShipFlow(player.getLevel(), ship, drift);
    }

    let goalX = drift.flowX;
    let goalZ = drift.flowZ;
    if (ship.isBackward()) {
      // Small Ships reverses very slowly: let go of the current and help the ship back off a bank.
      let angle = ship.getYaw() * KMath.PI / 180;
      goalX = Math.sin(angle) * SHIP_REVERSE_SPEED;
      goalZ = -Math.cos(angle) * SHIP_REVERSE_SPEED;
    } else if (ship.isForward() || ship.isLeft() || ship.isRight() || Math.abs(ship.getSpeed()) > 0.02) {
      goalX *= SHIP_HELM_CURRENT;
      goalZ *= SHIP_HELM_CURRENT;
    }
    drift.x += (goalX - drift.x) * SHIP_DRIFT_EASING;
    drift.z += (goalZ - drift.z) * SHIP_DRIFT_EASING;
    // Too slow to matter: leave the ship at rest. Written so that NaN is rejected too.
    if (Math.abs(drift.x) + Math.abs(drift.z) >= 0.002) {
      ship.move('self', new $ShipDriftVec3(drift.x, 0, drift.z));
    }
  } catch (error) {
    shipDriftFailed = true;
    console.error('Ship currents disabled until the next reload: ' + error);
  }
});
