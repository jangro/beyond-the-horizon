package bth.tweaks.mixin;

import bth.tweaks.compat.TeleportDismount;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.util.ITeleporter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * /tp dismounts a player before teleporting, but teleportTo(x, y, z) and changeDimension don't, and some mods
 * call them on riders (Iron's Spells' Recall). The server then keeps the player on the mount they left behind,
 * while the client stays where it was and falls through the unloaded world. The mount can also be lost: one with
 * a player on it isn't saved with its chunk.
 */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerTeleportDismountMixin {
    @Inject(method = "m_6021_(DDD)V", at = @At("HEAD"), remap = false)
    private void bthtweaks$checkMountAfterTeleport(double x, double y, double z, CallbackInfo ci) {
        TeleportDismount.onTeleport((ServerPlayer) (Object) this, x, y, z);
    }

    @Inject(method = "changeDimension(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraftforge/common/util/ITeleporter;)Lnet/minecraft/world/entity/Entity;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;m_143261_(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/Entity$RemovalReason;)V"),
        remap = false)
    private void bthtweaks$dismountBeforeChangingDimension(ServerLevel level, ITeleporter teleporter,
                                                           CallbackInfoReturnable<Entity> cir) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (self.m_20159_()) {
            self.m_8127_();
        }
    }
}
