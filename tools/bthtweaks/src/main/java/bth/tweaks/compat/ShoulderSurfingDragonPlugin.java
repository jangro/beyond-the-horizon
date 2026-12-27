package bth.tweaks.compat;

import com.github.exopandora.shouldersurfing.api.client.event.handler.ComputeCameraCouplingEventHandler;
import com.github.exopandora.shouldersurfing.api.client.event.handler.ComputePlayerRideBoatStateEventHandler;
import com.github.exopandora.shouldersurfing.api.client.event.handler.ForceVanillaPlayerInputEventHandler;
import com.github.exopandora.shouldersurfing.api.event.IEventBus;
import com.github.exopandora.shouldersurfing.api.plugin.IShoulderSurfingPlugin;
import com.github.kay9.dragonmounts.dragon.TameableDragon;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.ModList;

/**
 * Shoulder Surfing's decoupled camera turns movement keys relative to the camera: holding forward while
 * looking sideways arrives as left or right, which would turn a dragon flown with free look
 * (DragonFreeLookMixin). While flying one, leave the keys alone and treat the dragon like a boat, whose
 * turns the camera follows. Loaded by Shoulder Surfing through shouldersurfing_plugin.json.
 */
public final class ShoulderSurfingDragonPlugin implements IShoulderSurfingPlugin {
    @Override
    public void register(IEventBus bus) {
        if (!ModList.get().isLoaded("dragonmounts")) {
            return;
        }
        bus.register((ForceVanillaPlayerInputEventHandler) event -> {
            if (flyingWithFreeLook(event.getCameraEntity())) {
                event.setResult(true);
            }
        });
        // After Shoulder Surfing's own handler (1000), which sets the result either way.
        bus.register(2000, (ComputeCameraCouplingEventHandler) event -> {
            if (flyingWithFreeLook(Minecraft.m_91087_().f_91074_)) {
                event.setResult(true);
            }
        });
        bus.register((ComputePlayerRideBoatStateEventHandler) event -> {
            if (flyingWithFreeLook(event.getCameraEntity())) {
                event.setResult(true);
            }
        });
    }

    private static boolean flyingWithFreeLook(Entity rider) {
        return rider != null && rider.m_20202_() instanceof TameableDragon dragon && dragon.m_29443_()
            && dragon.hasLocalDriver() && DragonFlight.freeLook();
    }
}
