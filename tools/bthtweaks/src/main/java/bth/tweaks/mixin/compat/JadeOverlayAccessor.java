package bth.tweaks.mixin.compat;

import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import snownee.jade.overlay.OverlayRenderer;

/** The box Jade is drawing right now, in GUI pixels. Null while it's hidden. */
@Mixin(value = OverlayRenderer.class, remap = false)
public interface JadeOverlayAccessor {
    @Accessor("morphRect")
    static Rect2i bthtweaks$getRect() {
        throw new AssertionError();
    }
}
