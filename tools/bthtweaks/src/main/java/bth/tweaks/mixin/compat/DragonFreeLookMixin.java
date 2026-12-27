package bth.tweaks.mixin.compat;

import bth.tweaks.compat.DragonFlight;
import com.github.kay9.dragonmounts.dragon.TameableDragon;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Dragon Mounts: Legacy: with the mod's "camera driven flight" off (F7 in the pack), a flying dragon steers like
 * Immersive Aircraft: left and right turn it, and the rider can look around freely. The mod's own option
 * only stops looking up and down from climbing; the dragon still turned to where the rider looked.
 * On the ground, and with the option on, steering is the mod's own.
 *
 * <p>The rider's client steers and sends the dragon's rotation to the server. The mod also turned the
 * dragon towards the rider's view on the server and on other players' clients, which would fight that, so
 * in flight they now only take the rotation they are sent. That is the same in both steering modes.
 */
@Mixin(value = TameableDragon.class, remap = false)
public abstract class DragonFreeLookMixin {
    /** Degrees per tick; the mod's own turning speed. */
    @Unique private static final float BTH$MAX_TURN = 4.0F;
    @Unique private static final float BTH$TURN_EASING = 0.25F;

    @Unique private float bth$turn;
    @Unique private int bth$carriedViewAt = -1;

    @Shadow(remap = false) protected abstract float m_245547_(Player driver); // getRiddenSpeed

    @Unique
    private boolean bth$freeLook() {
        TameableDragon self = (TameableDragon) (Object) this;
        return self.m_29443_() && self.hasLocalDriver() && DragonFlight.freeLook();
    }

    /** getRiddenInput: forward and back only, no strafing, and height only from the keys. */
    @Inject(method = "m_274312_", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$planeInput(Player driver, Vec3 move, CallbackInfoReturnable<Vec3> cir) {
        if (this.bth$freeLook()) {
            float speed = this.m_245547_(driver);
            double forward = driver.f_20902_ > 0 ? 1 : driver.f_20902_ < 0 ? -0.25 : 0;
            cir.setReturnValue(new Vec3(0, DragonFlight.vertical(driver) * speed, forward * speed));
        }
    }

    /** tickRidden */
    @Inject(method = "m_274498_", at = @At("HEAD"), cancellable = true, remap = false)
    private void bth$planeTurn(Player driver, Vec3 move, CallbackInfo ci) {
        TameableDragon self = (TameableDragon) (Object) this;
        if (!self.m_29443_()) {
            this.bth$turn = 0;
            return;
        }
        if (!self.hasLocalDriver()) {
            self.f_20885_ = driver.f_20885_;
            ci.cancel();
            return;
        }
        if (!DragonFlight.freeLook()) {
            this.bth$turn = 0;
            return;
        }
        float target = -Math.signum(driver.f_20900_) * BTH$MAX_TURN; // Positive is left.
        this.bth$turn += (target - this.bth$turn) * BTH$TURN_EASING;
        if (target == 0 && Math.abs(this.bth$turn) < 0.05F) {
            this.bth$turn = 0;
        }
        self.m_146922_(self.m_146908_() + this.bth$turn);
        self.m_146926_(0);
        self.f_20885_ = self.m_146908_() + this.bth$turn * 5; // The head leads the turn.
        ci.cancel();
    }

    /** positionRider: the view turns along with the dragon. After the mod, which resets the old rotation. */
    @Inject(method = "m_19956_", at = @At("TAIL"), remap = false)
    private void bth$carryView(Entity rider, Entity.MoveFunction move, CallbackInfo ci) {
        TameableDragon self = (TameableDragon) (Object) this;
        if (rider != self.m_6688_() || !this.bth$freeLook() || this.bth$carriedViewAt == self.f_19797_) {
            return;
        }
        this.bth$carriedViewAt = self.f_19797_;
        float turned = Mth.m_14177_(self.m_146908_() - self.f_19859_);
        rider.m_146922_(rider.m_146908_() + turned); // yRotO keeps the old value, so the view turns smoothly.
        rider.m_5616_(rider.m_6080_() + turned);
    }
}
