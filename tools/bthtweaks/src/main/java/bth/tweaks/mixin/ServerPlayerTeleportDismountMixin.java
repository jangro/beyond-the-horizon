package bth.tweaks.mixin;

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
    /** Shorter teleports are left alone; mods use them to adjust a rider's position. */
    private static final double BTHTWEAKS$MAX_DISTANCE = 16;

    @Inject(method = "m_6021_(DDD)V", at = @At("HEAD"), remap = false)
    private void bthtweaks$dismountBeforeTeleport(double x, double y, double z, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        Entity vehicle = self.m_20202_();
        if (vehicle != null && vehicle.m_20275_(x, y, z) > BTHTWEAKS$MAX_DISTANCE * BTHTWEAKS$MAX_DISTANCE) {
            self.m_8127_();
        }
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
