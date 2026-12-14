package bth.nullguard.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ModelEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ModelEvent.RegisterAdditional.class, remap = false)
public class RegisterAdditionalMixin {
    private static final Logger BTH$LOG = LogManager.getLogger("BTH-NullGuard");

    // Drop null registrations; the stack trace names the mod that made one.
    @Inject(method = "register", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$dropNull(ResourceLocation model, CallbackInfo ci) {
        if (model == null) {
            BTH$LOG.error("A mod registered a null extra model; ignoring it", new Throwable("registered from"));
            ci.cancel();
        }
    }
}
