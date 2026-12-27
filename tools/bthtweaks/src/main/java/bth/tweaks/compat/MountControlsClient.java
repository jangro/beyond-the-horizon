package bth.tweaks.compat;

import bth.tweaks.util.Mounts;
import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import java.util.HashSet;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.simple.SimpleChannel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Client half of {@link MountControls}: the Dismount key, auto-forward and the per-mod key bridges. */
public final class MountControlsClient {
    private static final Logger LOG = LogManager.getLogger("BTH-Tweaks");
    private static final int DOUBLE_TAP_TICKS = 7;
    private static final int CONFIRM_TICKS = 20;
    private static final int GLFW_RELEASE = 0;
    private static final int GLFW_PRESS = 1;
    private static final int GLFW_REPEAT = 2;

    public static final KeyMapping DISMOUNT = new KeyMapping(
        "key.bthtweaks.dismount", KeyConflictContext.IN_GAME, KeyModifier.ALT,
        InputConstants.Type.KEYSYM, 82 /* GLFW_KEY_R */, "key.categories.movement");

    private static long ticks;
    private static Entity lastVehicle;
    private static long confirmUntil = -1;

    private static boolean cruising;
    private static long lastForwardPress = Long.MIN_VALUE / 2;

    private static boolean rusticSneakSent;
    private static KeyMapping rusticDescendKey;
    private static boolean rusticLookedUp;

    private MountControlsClient() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(MountControlsClient::onRegisterKeys);
        MinecraftForge.EVENT_BUS.addListener(MountControlsClient::onClientTick);
        MountTips.register();
        KeyMigrations.register();
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(DISMOUNT);
    }

    /** Whether the server has these controls; without them, sneaking still dismounts there. */
    public static boolean serverHasControls() {
        ClientPacketListener connection = Minecraft.m_91087_().m_91403_();
        return connection != null && MountControls.peerHasControls(connection.m_104910_());
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ticks++;
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        Entity vehicle = player == null ? null : player.m_20202_();
        boolean controls = serverHasControls();
        Mounts.serverHasControls = controls;

        if (vehicle != lastVehicle) {
            confirmUntil = -1;
            MountTips.onVehicleChanged(mc, vehicle, controls);
        }
        lastVehicle = vehicle;

        while (DISMOUNT.m_90859_()) {
            onDismountKey(player, vehicle, controls);
        }
        bridgeRusticSneak(mc, vehicle, controls);

        if (cruising) {
            if (!Mounts.canCruise(vehicle)) {
                stopCruise(player);
            } else {
                // Opening or closing a screen lets go of every key; hold forward again.
                setForwardDown(mc.f_91066_, true);
            }
        }
    }

    // --- Dismount -------------------------------------------------------------------------------

    private static void onDismountKey(LocalPlayer player, Entity vehicle, boolean controls) {
        if (player == null || !controls) {
            return;
        }
        boolean trainStopped = stopControllingTrain();
        if (vehicle == null) {
            return;
        }
        if (Mounts.isImmersiveVehicle(vehicle) && immersiveKeyIsOurs()) {
            return; // Immersive Aircraft's own key fires on the same press and asks for confirmation itself.
        }
        if (!trainStopped && isAirborne(vehicle) && ticks > confirmUntil) {
            confirmUntil = ticks + CONFIRM_TICKS;
            player.m_5661_(Component.m_237110_("message.bthtweaks.dismount_confirm", DISMOUNT.m_90863_()), true);
            return;
        }
        confirmUntil = -1;
        MountControls.CHANNEL.sendToServer(new MountControls.Dismount());
    }

    private static boolean isAirborne(Entity vehicle) {
        return !vehicle.m_20096_() && !vehicle.m_20069_() && !vehicle.m_20077_();
    }

    private static boolean immersiveKeyIsOurs() {
        for (KeyMapping mapping : Minecraft.m_91087_().f_91066_.f_92059_) {
            if (mapping.m_90860_().equals("key.immersive_aircraft.dismount")) {
                return mapping.getKey().equals(DISMOUNT.getKey())
                    && mapping.getKeyModifier() == DISMOUNT.getKeyModifier();
            }
        }
        return false;
    }

    /**
     * Create train controls swallow movement keys while held; release them first, the same way Create
     * does on Escape (client state, then a "stop controlling" packet for the server).
     */
    private static boolean stopControllingTrain() {
        try {
            Class<?> handler = Class.forName("com.simibubi.create.content.contraptions.actors.trainControls.ControlsHandler");
            Object train = handler.getMethod("getContraption").invoke(null);
            if (!(train instanceof Entity entity)) {
                return false;
            }
            Object pos = handler.getMethod("getControlsPos").invoke(null);
            handler.getMethod("stopControlling").invoke(null);
            Object packet = Class.forName("com.simibubi.create.content.contraptions.actors.trainControls.ControlsInputPacket")
                .getConstructor(java.util.Collection.class, boolean.class, int.class, BlockPos.class, boolean.class)
                .newInstance(new HashSet<Integer>(), false, entity.m_19879_(), pos, true);
            ((SimpleChannel) Class.forName("com.simibubi.create.AllPackets").getMethod("getChannel").invoke(null))
                .sendToServer(packet);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOG.warn("Could not release Create train controls", e);
            return false;
        }
    }

    // --- Rustic Engineer: sneak presses the mod's own descend key -------------------------------

    private static void bridgeRusticSneak(Minecraft mc, Entity vehicle, boolean controls) {
        boolean want = controls && Mounts.isRusticFlyer(vehicle) && mc.f_91080_ == null
            && mc.f_91066_.f_92090_.m_90857_();
        if (want == rusticSneakSent) {
            return;
        }
        KeyMapping descend = rusticDescendKey();
        if (descend == null) {
            return;
        }
        rusticSneakSent = want;
        // On release, leave the key down if S itself is still held.
        descend.m_7249_(want || InputConstants.m_84830_(mc.m_91268_().m_85439_(), descend.getKey().m_84873_()));
    }

    private static KeyMapping rusticDescendKey() {
        if (!rusticLookedUp) {
            rusticLookedUp = true;
            try {
                Field field = Class.forName("net.mcreator.rusticengineer.init.RusticEngineerModKeyMappings").getField("S");
                rusticDescendKey = (KeyMapping) field.get(null);
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOG.warn("Rustic Engineer descend key not found; sneak will not descend its vehicles", e);
            }
        }
        return rusticDescendKey;
    }

    // --- Auto-forward ---------------------------------------------------------------------------

    /**
     * Called for every key event before Minecraft handles it. Double-tapping forward on a cruise mount
     * keeps forward held by swallowing its release, so every mod sees forward held, whether it reads the
     * vanilla input, the forward key mapping, or its own key mapping on the same key. Forward or back
     * stops it; opening a screen (the map, inventory, chat) does not, and keys pressed there are ignored.
     * Returns true to swallow the event.
     */
    public static boolean onKey(int key, int scancode, int action) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (player == null || mc.f_91080_ != null) {
            return false;
        }
        Options options = mc.f_91066_;
        boolean forward = options.f_92085_.m_90832_(key, scancode);
        boolean back = options.f_92087_.m_90832_(key, scancode);

        if (forward && action == GLFW_REPEAT) {
            // Forward is already down. With Alt pressed since, Forge would take the repeat for Alt+W (the wallet).
            return true;
        }
        if (cruising) {
            if (forward && action == GLFW_RELEASE) {
                return true;
            }
            if (forward && action == GLFW_PRESS) {
                // Forward is already held; this press passes through and its release ends it.
                setCruise(player, false);
                return false;
            }
            if (back && action == GLFW_PRESS) {
                stopCruise(player);
            }
            return false;
        }
        if (forward && action == GLFW_PRESS && Mounts.canCruise(player.m_20202_())) {
            if (ticks - lastForwardPress <= DOUBLE_TAP_TICKS) {
                setCruise(player, true);
                lastForwardPress = Long.MIN_VALUE / 2;
            } else {
                lastForwardPress = ticks;
            }
        }
        return false;
    }

    public static boolean isCruising() {
        return cruising;
    }

    /**
     * While cruising: whether this mapping counts as held although a screen is open. The forward key always
     * does; so do mods' own mappings on the same key, once auto-forward has pressed them.
     */
    public static boolean holdsForward(KeyMapping mapping, boolean pressed) {
        Minecraft mc = Minecraft.m_91087_();
        KeyMapping forward = mc.f_91066_.f_92085_;
        return mapping == forward || (pressed && mc.f_91080_ != null
            && mapping.getKeyModifier() == KeyModifier.NONE && mapping.getKey().equals(forward.getKey()));
    }

    /**
     * Presses or releases every in-game binding on the plain forward key. Not KeyMapping.set: while Alt is
     * held, that presses the bindings on Alt+W instead, which opened the Lightman's Currency wallet.
     */
    private static void setForwardDown(Options options, boolean down) {
        InputConstants.Key key = options.f_92085_.getKey();
        for (KeyMapping mapping : options.f_92059_) {
            if (mapping.getKeyModifier() == KeyModifier.NONE && mapping.getKey().equals(key)
                && (!down || mapping.getKeyConflictContext().isActive())) {
                mapping.m_7249_(down);
            }
        }
    }

    /** Ends auto-forward and lets go of the forward key unless it is physically held. */
    private static void stopCruise(LocalPlayer player) {
        if (!cruising) {
            return;
        }
        setCruise(player, false);
        Minecraft mc = Minecraft.m_91087_();
        InputConstants.Key key = mc.f_91066_.f_92085_.getKey();
        if (!InputConstants.m_84830_(mc.m_91268_().m_85439_(), key.m_84873_())) {
            setForwardDown(mc.f_91066_, false);
        }
    }

    private static void setCruise(LocalPlayer player, boolean on) {
        if (cruising == on) {
            return;
        }
        cruising = on;
        if (player != null) {
            player.m_5661_(Component.m_237115_(on ? "message.bthtweaks.auto_forward_on" : "message.bthtweaks.auto_forward_off"), true);
        }
    }
}
