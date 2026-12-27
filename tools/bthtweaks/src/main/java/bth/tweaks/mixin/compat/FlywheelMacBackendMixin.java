package bth.tweaks.mixin.compat;

import dev.engine_room.flywheel.api.backend.Backend;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * GLA reports OpenGL 4.6 on macOS, so Flywheel's "DEFAULT" backend picks the indirect renderer there
 * (macOS itself stops at 4.1, which only allows instancing). With Colorwheel 1.3.3 that led to random
 * JVM crashes from corrupted memory (djefrey/Colorwheel#93); instancing was stable. Leave the indirect
 * backends out of the automatic choice on Macs when Colorwheel is installed. Both mods' are left out
 * because they share the suspected bug. A backend set in flywheel-client.toml is still used as is.
 */
@Mixin(targets = "dev.engine_room.flywheel.impl.BackendManagerImpl", remap = false)
public abstract class FlywheelMacBackendMixin {
    @Inject(method = "backendsByPriority", at = @At("RETURN"), remap = false)
    private static void bth$preferInstancingOnMac(CallbackInfoReturnable<ArrayList<Backend>> cir) {
        if (Minecraft.f_91002_ && Backend.REGISTRY.get(new ResourceLocation("colorwheel", "instancing")) != null) {
            cir.getReturnValue().removeIf(backend -> {
                ResourceLocation id = Backend.REGISTRY.getId(backend);
                return id != null && id.m_135815_().equals("indirect");
            });
        }
    }
}
