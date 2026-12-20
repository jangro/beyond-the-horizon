package bth.tweaks.mixin.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import noobanidus.mods.lootr.block.entities.TileTicker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Lootr queues each structure loot container when its chunk loads and converts it once the 5x5
 * chunks around it have all been fully loaded. It drops a queued container after max_age
 * (15 minutes) and only queues it again when its chunk loads again. A container whose chunk
 * loaded at the edge of view distance (or for Distant Horizons LODs) and then stayed loaded was
 * therefore never converted: the first player to open it took all the loot.
 *
 * Don't let a container age out while its own chunk is loaded. It stays queued until the area
 * around it loads (usually when a player comes near) and Lootr converts it, before anyone opens
 * it. Containers in unloaded chunks still age out as before and are queued again when their chunk
 * loads, so the queue doesn't grow without bound.
 */
@Mixin(value = TileTicker.class, remap = false)
public class LootrTickerMixin {
    @Redirect(method = "serverTick", remap = false, at = @At(value = "INVOKE", remap = false,
        target = "Lnoobanidus/mods/lootr/block/entities/TileTicker$Entry;age(Lnet/minecraft/server/MinecraftServer;)J"))
    private static long bth$noAgeWhileLoaded(TileTicker.Entry entry, MinecraftServer server) {
        ServerLevel level = server.m_129880_(entry.getDimension()); // getLevel
        BlockPos pos = entry.getPosition();
        if (level != null && level.m_7726_().m_5563_(pos.m_123341_() >> 4, pos.m_123343_() >> 4)) { // hasChunk
            return 0L;
        }
        return entry.age(server);
    }
}
