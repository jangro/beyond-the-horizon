package bth.nullguard.mixin;

import java.util.Map;
import java.util.Set;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ForgeHooksClient.class, remap = false)
public class ForgeHooksClientMixin {
    private static final Logger BTH$LOG = LogManager.getLogger("BTH-NullGuard");

    // A null extra model ends up as a null key in the baked model map, which crashes
    // The Aether's ModifyBakingResult handler and makes Minecraft deselect all resource packs.
    @Inject(method = "onRegisterAdditionalModels", at = @At("RETURN"), remap = false)
    private static void bth$dropNullAdditional(Set<ResourceLocation> models, CallbackInfo ci) {
        if (models.remove(null)) {
            BTH$LOG.error("Removed a null extra model added without RegisterAdditional.register");
        }
    }

    @Inject(method = "onModifyBakingResult", at = @At("HEAD"), remap = false)
    private static void bth$dropNullBaked(Map<ResourceLocation, BakedModel> models, ModelBakery bakery, CallbackInfo ci) {
        if (models.containsKey(null)) {
            models.remove(null);
            BTH$LOG.error("Removed a null key from the baked model map");
        }
    }
}
