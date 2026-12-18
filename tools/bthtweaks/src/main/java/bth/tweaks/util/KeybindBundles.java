package bth.tweaks.util;

import java.util.Collections;
import java.util.List;

/**
 * Read access to the keys Keybind Bundles is currently pressing on the player's behalf
 * (KeyMappingUtil.KEYS_TAKEN_OVER), without a hard dependency on the mod.
 */
public final class KeybindBundles {
    private static List<?> takenOver;

    private KeybindBundles() {}

    public static boolean isPressing(Object mapping) {
        if (takenOver == null) {
            try {
                takenOver = (List<?>) Class.forName("com.matyrobbrt.keybindbundles.KeyMappingUtil")
                        .getField("KEYS_TAKEN_OVER").get(null);
            } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
                takenOver = Collections.emptyList();
            }
        }
        return !takenOver.isEmpty() && takenOver.contains(mapping);
    }
}
