package bth.tweaks.mixin.compat;

import blusunrize.immersiveengineering.api.wires.NetHandlerCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Immersive Engineering throws "No net handler found for dimension" when an entity touches a wire
 * block before the level's wire network capability is available (seen on the first tick of a new
 * world). Skip the wire damage check in that case instead of crashing the server.
 */
@Mixin(targets = "blusunrize.immersiveengineering.common.wires.WireCollisions", remap = false)
public class IEWireCollisionsMixin {
    private static final Logger BTH$LOG = LogManager.getLogger("BTH-Tweaks");

    @Inject(method = "handleEntityCollision", at = @At("HEAD"), cancellable = true, remap = false)
    private static void bth$skipWithoutNetwork(BlockPos pos, Entity entity, CallbackInfo ci) {
        Level level = entity.m_9236_();
        if (!level.f_46443_ && !level.getCapability(NetHandlerCapability.NET_CAPABILITY).isPresent()) {
            BTH$LOG.warn("Skipped Immersive Engineering wire collision in {}: wire network not loaded", level.m_46472_().m_135782_());
            ci.cancel();
        }
    }
}
