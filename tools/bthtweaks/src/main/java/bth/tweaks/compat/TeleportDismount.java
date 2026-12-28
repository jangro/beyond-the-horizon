package bth.tweaks.compat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

/**
 * Finishes teleports that took a rider away from their mount, see ServerPlayerTeleportDismountMixin. This waits
 * for the end of the tick, because some mods move the rider first and the mount right after (Ars Nouveau's portals).
 */
public final class TeleportDismount {
    /** Shorter teleports are left alone; mods use them to adjust a rider's position. */
    private static final double MAX_DISTANCE = 16;
    private static final Map<UUID, Pending> PENDING = new HashMap<>();

    private record Pending(Entity vehicle, Vec3 target) {}

    private TeleportDismount() {}

    public static void onTeleport(ServerPlayer player, double x, double y, double z) {
        Entity vehicle = player.m_20202_();
        Vec3 target = new Vec3(x, y, z);
        if (vehicle != null && isFar(vehicle, target)) {
            PENDING.put(player.m_20148_(), new Pending(vehicle, target));
        } else {
            PENDING.remove(player.m_20148_());
        }
    }

    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) {
            return;
        }
        Map<UUID, Pending> pending = new HashMap<>(PENDING);
        PENDING.clear();
        pending.forEach((id, teleport) -> {
            ServerPlayer player = event.getServer().m_6846_().m_11259_(id);
            Entity vehicle = teleport.vehicle;
            if (player == null || player.m_20202_() != vehicle || !isFar(vehicle, teleport.target)) {
                return; // Already dismounted, or the mount came along.
            }
            player.m_8127_();
            // The client has to know before it is moved, or it goes back to the mount.
            player.f_8906_.m_9829_(new ClientboundSetPassengersPacket(vehicle));
            player.m_6021_(teleport.target.f_82479_, teleport.target.f_82480_, teleport.target.f_82481_);
        });
    }

    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
    }

    private static boolean isFar(Entity vehicle, Vec3 target) {
        return vehicle.m_20238_(target) > MAX_DISTANCE * MAX_DISTANCE;
    }
}
