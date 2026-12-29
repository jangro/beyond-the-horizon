package bth.tweaks.mixin.compat;

import bth.tweaks.compat.JadeOverlay;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetra.items.modular.impl.holo.gui.scan.ScannerBarGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.scan.ScannerOverlayGui;

/**
 * Tetra draws the holosphere scanner bar at the top of the screen, on top of Jade's box. Draw it lower, so it clears
 * the box Jade shows for most blocks, and further down while that box is taller.
 */
@Mixin(value = ScannerOverlayGui.class, remap = false)
public abstract class TetraScannerPositionMixin {
    /** Top edge of the bar's background where Tetra draws it. */
    @Unique private static final int BTHTWEAKS$BAR_TOP = 10;
    @Unique private static final int BTHTWEAKS$BAR_HEIGHT = 13;
    @Unique private static final int BTHTWEAKS$GAP = 4;
    /** Resting place. Keeps the bar still while looking from block to block. */
    @Unique private static final int BTHTWEAKS$REST_TOP = 40;

    @Shadow @Final private ScannerBarGui scanner;
    @Unique private float bthtweaks$top = BTHTWEAKS$REST_TOP;

    @Inject(method = "render", at = @At("HEAD"))
    private void bthtweaks$moveBelowJade(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height, CallbackInfo ci) {
        int halfBar = scanner.getWidth() / 2 + 3;
        int jadeBottom = JadeOverlay.bottomAtTop(width / 2 - halfBar, width / 2 + halfBar, height);
        // Never down into the crosshair, however tall Jade's box is.
        int lowest = height / 2 - 20 - BTHTWEAKS$BAR_HEIGHT;
        int target = Math.min(Math.max(BTHTWEAKS$REST_TOP, jadeBottom + BTHTWEAKS$GAP), lowest);
        bthtweaks$top += (target - bthtweaks$top) * 0.3F;
        if (Math.abs(target - bthtweaks$top) < 0.5F) {
            bthtweaks$top = target;
        }
        graphics.m_280168_().m_85836_(); // pose().pushPose()
        graphics.m_280168_().m_252880_(0, Math.round(bthtweaks$top) - BTHTWEAKS$BAR_TOP, 0); // translate
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void bthtweaks$restorePose(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height, CallbackInfo ci) {
        graphics.m_280168_().m_85849_(); // popPose()
    }
}
