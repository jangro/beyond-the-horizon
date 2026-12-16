package bth.tweaks.compat;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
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
 */
public final class NomadicTentsCompat {
    private static final Logger LOG = LogManager.getLogger("BTH-Tweaks");
    private static final String TENT_NAMESPACE = "nomadictents";
    private static final double RESCUE_Y = 50.0;
    private static final Set<UUID> PENDING = new HashSet<>();

    private NomadicTentsCompat() {}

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
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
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
