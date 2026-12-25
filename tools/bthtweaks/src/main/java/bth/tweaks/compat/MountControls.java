package bth.tweaks.compat;

import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ConnectionData;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * The pack's standard mount controls, the same on every mount where the mod allows it:
 * <ul>
 * <li>Alt+R dismounts anything (MountControlsClient). In the air it asks for a second press, like
 *     Immersive Aircraft. Immersive Aircraft vehicles keep their own key, bound to Alt+R by the pack.</li>
 * <li>Flying and diving mounts: Space ascends, sneak descends and never dismounts
 *     (MountNoSneakDismountMixin plus a per-mod hook for the descent). Land mounts still dismount on
 *     sneak as in vanilla.</li>
 * <li>Double-tap forward holds forward until forward or back is pressed again (MountControlsClient).</li>
 * </ul>
 * The channel accepts a missing peer on both sides, so players and servers without this version still
 * connect. Sneak-dismount is only taken away when both sides have the channel: a player without the
 * dismount key can always get off by sneaking.
 */
public final class MountControls {
    private static final String VERSION = "1";
    private static final ResourceLocation NAME = new ResourceLocation("bthtweaks", "mount_controls");
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(NAME, () -> VERSION,
        NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION));

    private MountControls() {}

    public static void register() {
        CHANNEL.registerMessage(0, Dismount.class, (msg, buf) -> {}, buf -> new Dismount(), MountControls::handleDismount);
    }

    public static boolean clientHasControls(ServerPlayer player) {
        return player.f_8906_ != null && peerHasControls(player.f_8906_.f_9742_);
    }

    /**
     * Not SimpleChannel.isRemotePresent: Forge also lists channels the peer lacks (with an "absent"
     * version), so that returns true for every vanilla-compatible peer.
     */
    public static boolean peerHasControls(Connection connection) {
        ConnectionData data = connection == null ? null : NetworkHooks.getConnectionData(connection);
        return data != null && VERSION.equals(data.getChannels().get(NAME));
    }

    private static void handleDismount(Dismount msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        ctx.get().enqueueWork(() -> {
            if (player != null && player.m_20202_() != null) {
                player.m_8127_();
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public static final class Dismount {}
}
