package bth.tweaks.mixin.compat;

import bth.tweaks.compat.mapmarkers.MarkerStore;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tells the map markers (see MapMarkersClient) that a map changed. At the tail, because Moonlight's own
 * client marker hook runs at the head, before the packet's vanilla markers (banners, monuments, red X)
 * are on the map.
 */
@Mixin(value = ClientboundMapItemDataPacket.class, remap = false)
public abstract class MapDataAppliedMixin {
    @Shadow @Final private int f_132415_; // mapId

    @Inject(method = "m_132437_", at = @At("TAIL"), remap = false) // applyToMap
    private void bth$mapUpdated(MapItemSavedData data, CallbackInfo ci) {
        if (ModList.get().isLoaded("ftbchunks") && ModList.get().isLoaded("moonlight")) MarkerStore.markUpdated(f_132415_);
    }
}
