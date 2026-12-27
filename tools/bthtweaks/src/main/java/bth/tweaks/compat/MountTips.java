package bth.tweaks.compat;

import bth.tweaks.util.Mounts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

/**
 * One list of control tips when mounting anything, in the same style as Small Ships' tips (but above the
 * action bar, so mods' status messages there stay readable),
 * instead of vanilla's "Press Shift to Dismount" line and the mods' own one-liners, which landed on top
 * of each other. Client only: it shows the controls this client and server actually have. Small Ships
 * keeps its own list, with a dismount line added (SmallShipsTipsMixin).
 */
public final class MountTips {
    private static final int DURATION = 160; // 8 s; Small Ships keeps its own 15 s for its longer list
    private static final int FADE = 40;
    private static final int LINE_SPACING = 2;

    private static List<Component> tips = List.of();
    private static int remaining;

    private MountTips() {}

    static void register() {
        MinecraftForge.EVENT_BUS.addListener(MountTips::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(MountTips::onRenderGui);
    }

    static void onVehicleChanged(Minecraft mc, Entity vehicle, boolean controls) {
        remaining = 0;
        tips = List.of();
        if (vehicle == null) {
            return;
        }
        // Vanilla's line, and Alex's Caves' own, were set when the passenger packet arrived this tick.
        mc.f_91065_.m_93063_(Component.m_237119_(), false);
        if (isSmallShip(vehicle)) {
            return;
        }
        tips = build(mc.f_91066_, vehicle, controls);
        remaining = DURATION;
    }

    private static List<Component> build(Options options, Entity vehicle, boolean controls) {
        List<Component> lines = new ArrayList<>();
        String jump = key(options.f_92089_);
        String sneak = key(options.f_92090_);
        String forward = key(options.f_92085_);
        String id = Mounts.id(vehicle);
        boolean immersive = Mounts.isImmersiveVehicle(vehicle);

        if (Mounts.isPlane(vehicle)) {
            lines.add(tip(jump + " / " + sneak, "tips.bthtweaks.throttle"));
        } else if (immersive || (controls && Mounts.isFlyer(vehicle))) {
            lines.add(tip(jump, "tips.bthtweaks.ascend"));
            lines.add(tip(sneak, "tips.bthtweaks.descend"));
        }
        if (Mounts.isDragon(vehicle) && DragonFlight.freeLook()) {
            lines.add(tip(key(options.f_92086_) + " / " + key(options.f_92088_), "tips.bthtweaks.turn"));
        }
        if (Mounts.canCruise(vehicle) || vehicle instanceof AbstractHorse && !id.equals("minecraft:camel")) {
            // Horses: Icy's Better Horses has the same double-tap.
            lines.add(tip(forward + ", " + forward, "tips.bthtweaks.auto_forward"));
        }
        if (id.startsWith("alexscaves:")) {
            KeyMapping ability = mapping(options, "key.special_ability");
            if (ability != null) {
                lines.add(tip(key(ability), "tips.bthtweaks.ability"));
            }
        }
        if (id.equals("rustic_engineer:airship")) {
            lines.add(tip(key(options.f_92086_) + " / " + key(options.f_92088_), "tips.bthtweaks.turn"));
        }
        lines.add(dismountTip(options, vehicle, controls, immersive, sneak));
        return lines;
    }

    private static Component dismountTip(Options options, Entity vehicle, boolean controls, boolean immersive, String sneak) {
        if (immersive) {
            KeyMapping own = mapping(options, "key.immersive_aircraft.dismount");
            return tip(own != null ? key(own) : key(MountControlsClient.DISMOUNT), "tips.bthtweaks.dismount");
        }
        if (!controls) {
            return tip(sneak, "tips.bthtweaks.dismount");
        }
        String dismount = key(MountControlsClient.DISMOUNT);
        return tip(Mounts.isFlyer(vehicle) ? dismount : sneak + " / " + dismount, "tips.bthtweaks.dismount");
    }

    /** The dismount line for Small Ships' own list. */
    public static Component smallShipDismountTip() {
        Options options = Minecraft.m_91087_().f_91066_;
        String sneak = key(options.f_92090_);
        String keys = Mounts.serverHasControls ? sneak + " / " + key(MountControlsClient.DISMOUNT) : sneak;
        return tip(keys, "tips.bthtweaks.dismount");
    }

    private static boolean isSmallShip(Entity vehicle) {
        return Mounts.id(vehicle).startsWith("smallships:");
    }

    private static Component tip(String keys, String text) {
        return Component.m_237113_("[" + keys + "] - ").m_7220_(Component.m_237115_(text));
    }

    private static String key(KeyMapping mapping) {
        return mapping.m_90863_().getString();
    }

    private static KeyMapping mapping(Options options, String name) {
        for (KeyMapping mapping : options.f_92059_) {
            if (mapping.m_90860_().equals(name)) {
                return mapping;
            }
        }
        return null;
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && remaining > 0) {
            remaining--;
        }
    }

    private static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.m_91087_();
        if (remaining <= 0 || tips.isEmpty() || mc.f_91066_.f_92062_) {
            return;
        }
        float alpha = remaining > FADE ? 1.0F : remaining / (float) FADE;
        int color = Math.max(4, (int) (alpha * 255.0F)) << 24 | 0xFFFFFF;
        int width = mc.m_91268_().m_85445_();
        // Bottom line just above the action bar (drawn at height - 72), where mounts like Immersive
        // Aircraft show live status messages.
        int y = mc.m_91268_().m_85446_() - 72 - 12;
        int lineHeight = mc.f_91062_.f_92710_ + LINE_SPACING;
        for (int i = 0; i < tips.size(); i++) {
            event.getGuiGraphics().m_280614_(mc.f_91062_, tips.get(i), width / 2 - 90,
                y - (tips.size() - 1 - i) * lineHeight, color, false);
        }
    }
}
