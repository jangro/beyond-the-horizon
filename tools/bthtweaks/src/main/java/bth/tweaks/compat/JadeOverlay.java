package bth.tweaks.compat;

import bth.tweaks.mixin.compat.JadeOverlayAccessor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraftforge.fml.ModList;

/** Where Jade's box is on the screen. */
public final class JadeOverlay {
    private static final boolean LOADED = ModList.get().isLoaded("jade");

    private JadeOverlay() {}

    /** Bottom edge of Jade's box if it reaches between left and right in the top half of the screen, otherwise 0. */
    public static int bottomAtTop(int left, int right, int screenHeight) {
        return LOADED ? Jade.bottomAtTop(left, right, screenHeight) : 0;
    }

    /** Separate class, so Jade is only touched when it's installed. */
    private static final class Jade {
        static int bottomAtTop(int left, int right, int screenHeight) {
            Rect2i box = JadeOverlayAccessor.bthtweaks$getRect();
            if (box == null) {
                return 0;
            }
            int boxLeft = box.m_110085_();
            int boxTop = box.m_110086_();
            int bottom = boxTop + box.m_110091_();
            boolean overlaps = boxLeft < right && boxLeft + box.m_110090_() > left && boxTop < screenHeight / 3;
            return overlaps ? bottom : 0;
        }
    }
}
