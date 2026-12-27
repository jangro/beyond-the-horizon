package bth.tweaks.compat;

import com.matyrobbrt.keybindbundles.KeyBindBundle;
import com.matyrobbrt.keybindbundles.KeyBindBundleManager;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Adds a new entry to the pack's Keybind Bundles wheel for existing players; see {@link KeyMigrations}. */
final class WheelMigration {
    private static final Logger LOG = LogManager.getLogger("BTH-Tweaks");
    /** The pack's "Menus" wheel (config/defaultoptions/extra/keybind_bundles.json). */
    private static final String PACK_WHEEL = "key.keybindbundles.bundle_5f1c2a7e-8b3d-4c6a-9e21-b7d4f0a3c915";
    private static final String CALL_DRAGON = "key.bthtweaks.call_dragon";

    private WheelMigration() {}

    static void addCallDragon() {
        try {
            for (KeyBindBundleManager.RadialKeyMapping wheel : KeyBindBundleManager.getKeys()) {
                if (!wheel.m_90860_().equals(PACK_WHEEL)) {
                    continue;
                }
                List<KeyBindBundle.KeyEntry> entries = wheel.bind.getEntries();
                if (entries.stream().noneMatch(entry -> entry.key().equals(CALL_DRAGON))) {
                    // Last, so it sits just left of the first entry at the top.
                    entries.add(new KeyBindBundle.KeyEntry(CALL_DRAGON, "Call Dragon", new ItemStack(Items.f_42683_)));
                    KeyBindBundleManager.write();
                    LOG.info("Added Call Dragon to the wheel");
                }
            }
        } catch (RuntimeException | LinkageError e) {
            LOG.warn("Could not add Call Dragon to the wheel", e);
        }
    }
}
