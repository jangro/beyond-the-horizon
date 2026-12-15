package bth.tweaks.mixin.compat;

import com.enderio.api.capability.StoredEntityData;
import com.enderio.machines.common.blockentity.SoulEngineBlockEntity;
import com.enderio.machines.common.souldata.EngineSoul;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Ender IO soul engine only looks up its mob's soul data when a static "reload" flag differs
 * from the value it saw when the block entity was created. That flag is flipped by a client-side
 * event (RecipesUpdatedEvent), which in single player runs on the client thread while the server
 * loads chunks. If an engine is loaded and the flag flips before the engine's first tick (for
 * example while its chunk is loaded but outside simulation distance), the lookup never happens
 * and the engine stays "not soulbound" until it is broken and replaced. Keep retrying the lookup
 * while the soul data is missing; it is a single map lookup.
 */
@Mixin(value = SoulEngineBlockEntity.class, remap = false)
public class EnderIOSoulEngineMixin {
    @Shadow private static boolean reload;
    @Shadow private boolean reloadCache;
    @Shadow private EngineSoul.SoulData soulData;
    @Shadow private StoredEntityData entityData;
    @Unique private static final Logger BTH$LOG = LogManager.getLogger("BTH-Tweaks");
    @Unique private boolean bth$logged;

    @Inject(method = "serverTick", at = @At("HEAD"), remap = false)
    private void bth$retrySoulData(CallbackInfo ci) {
        if (this.soulData == null && this.entityData.getEntityType().isPresent()) {
            if (this.reloadCache == reload && !this.bth$logged) {
                // Ender IO would skip the lookup here and the engine would stay unbound.
                this.bth$logged = true;
                BTH$LOG.info("Looking up soul data for Ender IO soul engine at {} ({})",
                    ((BlockEntity) (Object) this).m_58899_(), this.entityData.getEntityType().get());
            }
            this.reloadCache = !reload;
        }
    }
}
