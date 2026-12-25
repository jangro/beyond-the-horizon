package bth.tweaks.util;

import bth.tweaks.compat.MountControls;
import bth.tweaks.mixin.LivingEntityAccessor;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Which mounts get which of the pack's standard controls (see {@link MountControls}). Lists are by
 * entity type id, so mods that are not installed simply never match.
 */
public final class Mounts {
    /** Client side: whether the connected server has the controls. Set each tick by MountControlsClient. */
    public static volatile boolean serverHasControls;

    /**
     * Flying and diving mounts: Space ascends, sneak descends, sneak never dismounts (Alt+R does).
     * Dragon Mounts dragons are matched by namespace. Immersive Aircraft and Immersive Machinery already
     * work this way on their own.
     */
    private static final Set<String> FLYERS = Set.of(
        "alexscaves:subterranodon", "alexscaves:submarine",
        "rustic_engineer:airship", "rustic_engineer:dragon_fly", "rustic_engineer:submarine_abyssal",
        "dried_ghast:happy_ghast",
        "alexsmobs:endergrade");

    /** Rustic Engineer flyers descend on the mod's own S key; sneak presses it too. */
    private static final Set<String> RUSTIC_FLYERS = Set.of(
        "rustic_engineer:airship", "rustic_engineer:dragon_fly", "rustic_engineer:submarine_abyssal");

    /**
     * Mounts where double-tapping forward holds forward. Not horses (Icy's Better Horses has its own),
     * planes (throttle), ships (sails), horse carts, minecarts other than pushcarts, trains, or mounts that always run on their own.
     */
    private static final Set<String> CRUISE = Set.of(
        "vb:bike", "vb:mountain_bike",
        "immersive_aircraft:quadrocopter", "immersive_aircraft:gyrodyne", "immersive_aircraft:airship",
        "immersive_aircraft:cargo_airship", "immersive_aircraft:warship",
        "immersive_machinery:copperfin", "immersive_machinery:tunnel_digger",
        "rustic_engineer:airship", "rustic_engineer:dragon_fly", "rustic_engineer:submarine_abyssal",
        "rustic_engineer:spider_mech",
        "dried_ghast:happy_ghast",
        "alexscaves:submarine", "alexscaves:subterranodon", "alexscaves:tremorsaurus",
        "alexscaves:atlatitan", "alexscaves:candicorn", "alexscaves:tremorzilla",
        "alexsmobs:elephant", "alexsmobs:komodo_dragon", "alexsmobs:grizzly_bear",
        "alexsmobs:laviathan", "alexsmobs:endergrade",
        "aether:moa", "aether:phyg", "aether:flying_cow",
        "minecraft:camel",
        "moreminecarts:wooden_pushcart", "moreminecarts:iron_pushcart", "moreminecarts:piston_pushcart",
        "moreminecarts:sticky_piston_pushcart", "moreminecarts:high_speed_pushcart",
        "moreminecarts:high_speed_piston_pushcart", "moreminecarts:high_speed_sticky_piston_pushcart");

    /** Immersive Aircraft planes: Space and sneak are throttle, not up and down. */
    private static final Set<String> PLANES = Set.of(
        "immersive_aircraft:biplane", "immersive_aircraft:bamboo_hopper",
        "man_of_many_planes:scarlet_biplane", "man_of_many_planes:economy_plane");

    private Mounts() {}

    public static boolean isPlane(Entity entity) {
        return PLANES.contains(id(entity));
    }

    public static String id(Entity entity) {
        ResourceLocation id = entity == null ? null : ForgeRegistries.ENTITY_TYPES.getKey(entity.m_6095_());
        return id == null ? "" : id.toString();
    }

    public static boolean isDragon(Entity entity) {
        return id(entity).startsWith("dragonmounts:");
    }

    public static boolean isFlyer(Entity entity) {
        return isDragon(entity) || FLYERS.contains(id(entity));
    }

    public static boolean isRusticFlyer(Entity entity) {
        return RUSTIC_FLYERS.contains(id(entity));
    }

    public static boolean canCruise(Entity entity) {
        return isDragon(entity) || CRUISE.contains(id(entity));
    }

    /** Immersive Aircraft family: has its own dismount key and mid-air confirmation. */
    public static boolean isImmersiveVehicle(Entity entity) {
        String id = id(entity);
        return id.startsWith("immersive_aircraft:") || id.startsWith("immersive_machinery:")
            || id.startsWith("man_of_many_planes:");
    }

    /**
     * Whether both sides have the controls for this rider. Without them sneaking keeps its old meaning
     * (dismount), because there would be no other way off.
     */
    public static boolean controlsActive(Player rider) {
        if (rider instanceof ServerPlayer player) {
            return MountControls.clientHasControls(player);
        }
        return rider != null && rider.m_9236_().m_5776_() && serverHasControls;
    }

    /**
     * +1 when the rider holds jump, -1 when sneaking, else 0; only with the controls active. For mounts
     * whose own flight ignores both keys.
     */
    public static int verticalInput(Entity rider) {
        if (!(rider instanceof Player player) || !controlsActive(player)) {
            return 0;
        }
        if (((LivingEntityAccessor) player).bth$isJumping()) {
            return 1;
        }
        return player.m_6144_() ? -1 : 0;
    }
}
