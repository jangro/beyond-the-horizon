package bth.tweaks.compat;

import com.github.alexmodguy.alexscaves.server.level.biome.MultiNoiseBiomeSourceAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraftforge.event.level.LevelEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Alex's Caves only records which dimension a multi-noise biome source belongs to when a chunk
 * goes through vanilla's generation step, and its "dimensions" config check passes while that is
 * still unknown. Any biome lookup before that (other chunk generation paths, LOD generation) can
 * then put Alex's Caves biomes in the Nether. Record the dimension and seed as soon as the level
 * loads, so the check always has it.
 */
public final class AlexsCavesCompat {
    private static final Logger LOG = LogManager.getLogger("BTH-Tweaks");

    private AlexsCavesCompat() {}

    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            BiomeSource source = level.m_7726_().m_8481_().m_62218_();
            if (source instanceof MultiNoiseBiomeSourceAccessor accessor) {
                accessor.setLastSampledSeed(level.m_7328_());
                accessor.setLastSampledDimension(level.m_46472_());
                LOG.debug("Set Alex's Caves biome source dimension for {}", level.m_46472_().m_135782_());
            }
        }
    }
}
