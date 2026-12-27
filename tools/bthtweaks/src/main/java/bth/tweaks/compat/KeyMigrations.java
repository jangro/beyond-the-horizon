package bth.tweaks.compat;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * One-time key binding changes for existing players. Default Options only applies the pack's default
 * bindings to keys a player has never had in options.txt, so a changed pack default never reaches an
 * existing install. Each migration moves a binding only if it is still on the old default, and only
 * once (recorded in config/bthtweaks-migrations.txt), so a player's own choice is kept, also later.
 */
public final class KeyMigrations {
    private static final Logger LOG = LogManager.getLogger("BTH-Tweaks");
    private static final int GLFW_KEY_R = 82;
    private static final int GLFW_KEY_F6 = 295;
    private static final int GLFW_KEY_F7 = 296;
    private static boolean done;

    private KeyMigrations() {}

    static void register() {
        MinecraftForge.EVENT_BUS.addListener(KeyMigrations::onClientTick);
    }

    // First client tick: options.txt and Default Options' pack defaults are loaded by then.
    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (done || event.phase != TickEvent.Phase.END) {
            return;
        }
        done = true;
        Path file = FMLPaths.CONFIGDIR.get().resolve("bthtweaks-migrations.txt");
        Set<String> applied = new HashSet<>();
        try {
            if (Files.exists(file)) {
                applied.addAll(Files.readAllLines(file, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            LOG.warn("Could not read {}; skipping key binding migrations", file, e);
            return;
        }
        boolean changed = false;
        // 1.2.6: the pack's standard mount controls dismount on Alt+R; Immersive Aircraft used plain R.
        if (!applied.contains("immersive_aircraft_dismount_alt_r")) {
            changed |= moveToAlt("key.immersive_aircraft.dismount", GLFW_KEY_R);
            applied.add("immersive_aircraft_dismount_alt_r");
            write(file, applied);
        }
        // 1.2.9: Purescale also uses F6; the dragon steering toggle moved to F7.
        if (!applied.contains("dragon_steering_f7")) {
            changed |= moveKey("key.dragonmounts.camera_flight", GLFW_KEY_F6, GLFW_KEY_F7);
            applied.add("dragon_steering_f7");
            write(file, applied);
        }
        // 1.2.9: the Call Dragon entry in the pack's wheel, which Default Options also only gives new players.
        if (!applied.contains("wheel_call_dragon") && ModList.get().isLoaded("keybindbundles")
            && ModList.get().isLoaded("dragonmounts")) {
            WheelMigration.addCallDragon();
            applied.add("wheel_call_dragon");
            write(file, applied);
        }
        if (changed) {
            KeyMapping.m_90854_();
            Minecraft.m_91087_().f_91066_.m_92169_();
        }
    }

    /** Adds Alt to a binding still on the given plain key; any other binding is the player's choice. */
    private static boolean moveToAlt(String name, int key) {
        for (KeyMapping mapping : Minecraft.m_91087_().f_91066_.f_92059_) {
            if (mapping.m_90860_().equals(name)) {
                if (mapping.getKey().m_84873_() == key && mapping.getKeyModifier() == KeyModifier.NONE) {
                    mapping.setKeyModifierAndCode(KeyModifier.ALT, mapping.getKey());
                    LOG.info("Moved key binding {} to Alt+{} (the pack's new default)", name, mapping.getKey().m_84875_().getString());
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    /** Moves a binding still on the given plain key to another key; any other binding is the player's choice. */
    private static boolean moveKey(String name, int from, int to) {
        for (KeyMapping mapping : Minecraft.m_91087_().f_91066_.f_92059_) {
            if (mapping.m_90860_().equals(name)) {
                if (mapping.getKey().m_84873_() == from && mapping.getKeyModifier() == KeyModifier.NONE) {
                    mapping.setKeyModifierAndCode(KeyModifier.NONE, InputConstants.Type.KEYSYM.m_84895_(to));
                    LOG.info("Moved key binding {} to {} (the pack's new default)", name, mapping.getKey().m_84875_().getString());
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    private static void write(Path file, Set<String> applied) {
        try {
            Files.write(file, List.copyOf(applied), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.warn("Could not write {}", file, e);
        }
    }
}
