package bth.tweaks.compat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Nomadic Tents: players sometimes fall through the tent floor into the void right after entering
 * a tent (more often with an Aether parachute or high ping, or when pushed back through the door).
 * https://github.com/skyjay1/Nomadic-Tents/issues/93
 *
 * Every tent is built at 0, 64, 0 in its own "nomadictents" dimension and its floor never reaches
 * below y=56, so anyone below y=50 there has fallen out. Put them back at the tent entrance,
 * facing in. The teleport happens at the end of the server tick: a teleport made during the
 * player's own tick is undone when the server restores the player's last known position.
 *
 * The same thing undoes the facing the mod gives players at a tent door on a dedicated server:
 * walking into a door teleports the player while the server is still handling their movement,
 * and the rest of that handling puts back the rotation the client sent. Players kept the facing
 * they walked in with, so inside they faced wherever they came from instead of into the tent,
 * and outside they always faced west (the inside door is on the west wall). Re-send the mod's
 * position and facing at the end of the server tick: east into the tent when entering, away
 * from the tent (the reverse of how the player walked in) when leaving.
 */
public final class NomadicTentsCompat {
    private static final Logger LOG = LogManager.getLogger("BTH-Tweaks");
    private static final String TENT_NAMESPACE = "nomadictents";
    private static final double RESCUE_Y = 50.0;
    private static final Set<UUID> PENDING = new HashSet<>();
    private static final Map<UUID, Placement> REFACE = new HashMap<>();

    private record Placement(ResourceKey<Level> level, double x, double y, double z, float yaw, float pitch) {}

    private NomadicTentsCompat() {}

    private static boolean isTent(ResourceKey<Level> level) {
        return TENT_NAMESPACE.equals(level.m_135782_().m_135827_());
    }

    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && (isTent(event.getFrom()) || isTent(event.getTo()))) {
            // Right after the mod's teleport, so this is where and how the mod placed the player.
            REFACE.put(player.m_20148_(), new Placement(event.getTo(), player.m_20185_(), player.m_20186_(), player.m_20189_(),
                player.m_146908_(), player.m_146909_()));
        }
    }

    private static boolean hasFallenOut(ServerPlayer player) {
        return player.m_20186_() < RESCUE_Y
            && TENT_NAMESPACE.equals(player.m_9236_().m_46472_().m_135782_().m_135827_());
    }

    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && hasFallenOut(player)) {
            PENDING.add(player.m_20148_());
        }
    }

    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || (PENDING.isEmpty() && REFACE.isEmpty())) {
            return;
        }
        MinecraftServer server = event.getServer();
        for (Map.Entry<UUID, Placement> entry : REFACE.entrySet()) {
            ServerPlayer player = server.m_6846_().m_11259_(entry.getKey());
            Placement p = entry.getValue();
            if (player != null && !player.m_213877_() && player.m_9236_().m_46472_() == p.level()) {
                player.f_8906_.m_9774_(p.x(), p.y(), p.z(), p.yaw(), p.pitch());
            }
        }
        REFACE.clear();
        for (UUID id : PENDING) {
            ServerPlayer player = server.m_6846_().m_11259_(id);
            if (player != null && !player.m_213877_() && hasFallenOut(player)) {
                player.m_8127_();
                player.f_8906_.m_9774_(1.5, 64.125, 0.5, 270.0F, 0.0F);
                player.m_20256_(Vec3.f_82478_);
                player.f_19789_ = 0.0F;
                LOG.info("Put {} back into their tent after falling out of {}", player.m_6302_(), player.m_9236_().m_46472_().m_135782_());
            }
        }
        PENDING.clear();
    }
}
