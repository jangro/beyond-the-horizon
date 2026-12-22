package bth.tweaks.mixin;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read access to a jigsaw structure's settings, to build Ancient Towers at a chosen spot. */
@Mixin(value = JigsawStructure.class, remap = false)
public interface JigsawStructureAccessor {
    @Accessor(value = "f_227605_", remap = false)
    Holder<StructureTemplatePool> bth$startPool();

    @Accessor(value = "f_227606_", remap = false)
    Optional<ResourceLocation> bth$startJigsawName();

    @Accessor(value = "f_227607_", remap = false)
    int bth$maxDepth();

    @Accessor(value = "f_227608_", remap = false)
    HeightProvider bth$startHeight();

    @Accessor(value = "f_227609_", remap = false)
    boolean bth$useExpansionHack();

    @Accessor(value = "f_227610_", remap = false)
    Optional<Heightmap.Types> bth$projectStartToHeightmap();

    @Accessor(value = "f_227611_", remap = false)
    int bth$maxDistanceFromCenter();
}
