package bth.tweaks.mixin.compat;

import bth.tweaks.compat.bloodmoon.BloodMoonConfig;
import bth.tweaks.compat.bloodmoon.BloodMoonState;
import corgitaco.enhancedcelestials.api.EnhancedCelestialsRegistry;
import corgitaco.enhancedcelestials.api.lunarevent.LunarDimensionSettings;
import corgitaco.enhancedcelestials.api.lunarevent.LunarEvent;
import corgitaco.enhancedcelestials.lunarevent.LunarEventInstance;
import corgitaco.enhancedcelestials.lunarevent.LunarForecast;
import corgitaco.enhancedcelestials.lunarevent.ServerLunarForecast;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Enhanced Celestials plans its moon events 100 days ahead from the calendar. With random blood moons on, nothing is
 * planned: tonight's event is rolled at dusk, with a chance that grows every night without a blood moon.
 */
@Mixin(value = ServerLunarForecast.class, remap = false)
public abstract class ServerLunarForecastMixin extends LunarForecast {
    private ServerLunarForecastMixin(Level level, Holder<LunarDimensionSettings> settings) {
        super(level, settings);
    }

    @Unique
    private boolean bthtweaks$random() {
        return BloodMoonConfig.ENABLED.get() && this.level.m_46472_() == Level.f_46428_;
    }

    @Unique
    private static ResourceKey<LunarEvent> bthtweaks$event(String name) {
        return ResourceKey.m_135785_(EnhancedCelestialsRegistry.LUNAR_EVENT_KEY, new ResourceLocation("enhancedcelestials", name));
    }

    @Inject(method = "createOrUpdateForecast", at = @At("HEAD"), cancellable = true)
    private void bthtweaks$rollTonight(long lastCheckedDay, boolean[] sendPacket, CallbackInfo ci) {
        if (!bthtweaks$random()) {
            return;
        }
        ci.cancel();
        long day = getCurrentDay();
        // Drop what was planned before this was switched on, and let it plan again if it's switched off.
        if (this.forecast.removeIf(event -> event.scheduledDay() > day)) {
            sendPacket[0] = true;
        }
        this.lastCheckedDay = day;
        ServerLevel overworld = (ServerLevel) this.level;
        BloodMoonState.Roll roll = BloodMoonState.get(overworld).tick(overworld, overworld.m_213780_());
        if (roll != BloodMoonState.Roll.NONE) {
            this.forecast.removeIf(event -> event.scheduledDay() == day);
            this.forecast.add(0, new LunarEventInstance(bthtweaks$event(roll == BloodMoonState.Roll.SUPER ? "super_blood_moon" : "blood_moon"), day));
            sendPacket[0] = true;
        }
    }

    /** An empty forecast is normal here; the mod would crash the game. */
    @Inject(method = "checkEmptyForecastOrThrow", at = @At("HEAD"), cancellable = true)
    private void bthtweaks$allowEmpty(CallbackInfo ci) {
        if (bthtweaks$random()) {
            ci.cancel();
        }
    }

    /** /setLunarEvent looks at the first planned event without checking that there is one. */
    @Redirect(method = "setLunarEvent", at = @At(value = "INVOKE", target = "Ljava/util/List;get(I)Ljava/lang/Object;"))
    private Object bthtweaks$firstOrNone(List<?> events, int index) {
        return events.isEmpty() ? new LunarEventInstance(bthtweaks$event("default"), -1L) : events.get(index);
    }

    @Inject(method = "setLunarEvent", at = @At("TAIL"))
    private void bthtweaks$setByCommand(ResourceKey<LunarEvent> event, CallbackInfo ci) {
        if (bthtweaks$random()) {
            BloodMoonState state = BloodMoonState.get((ServerLevel) this.level);
            if (event.equals(bthtweaks$event("blood_moon")) || event.equals(bthtweaks$event("super_blood_moon"))) {
                state.startedOn(getCurrentDay());
            } else {
                state.cancelledOn(getCurrentDay());
            }
        }
    }
}
