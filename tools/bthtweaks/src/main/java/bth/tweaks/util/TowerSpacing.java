package bth.tweaks.util;

import bth.tweaks.mixin.JigsawStructureAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

/**
 * Placement of the pack's Ancient Towers (the jigsaw structures in the bth:towers set).
 *
 * <ul>
 * <li><b>On the peaks.</b> Each spot of the set's (dense) placement grid looks for the highest
 * point within {@link #SEARCH_RADIUS} blocks that is in a tower biome, at least {@link #MIN_HEIGHT} high and has
 * {@link #MAX_DROP flat enough} ground, and the tower is built with its centre there.</li>
 * <li><b>Flat ground.</b> The ground under the edges of the 15 x 15 footprint may be at most
 * {@link #MAX_DROP} blocks below the centre, so towers don't stand on platforms in the air.</li>
 * <li><b>Spacing.</b> A spot gives up its tower when another spot's tower would stand within
 * {@link #MIN_DISTANCE} blocks and stands higher (a seeded tie-break on equal height), so the
 * towers that remain are the ones on the highest peaks. Every spot is judged by the same
 * rule, so the result doesn't depend on the order chunks generate in, and /locate and explorer
 * maps agree with what generates.</li>
 * </ul>
 */
public final class TowerSpacing {
    private static final ResourceLocation SET = new ResourceLocation("bth", "towers");
    private static final int MIN_DISTANCE = 1000;
    private static final int MIN_HEIGHT = 160; // surface Y of the tower's centre: only real mountains
    private static final int MAX_DROP = 8;
    private static final int SEARCH_RADIUS = 96;
    private static final int COARSE_STEP = 32;
    private static final int REFINE_RADIUS = 16;
    private static final int FINE_STEP = 8;
    private static final int MAX_CANDIDATES = 8;
    private static final int BIOME_PROBE_Y = 256; // well above the ground: the surface biome, no height needed
    private static final int HALF = 7; // tower templates are 15 x 15
    private static final int CACHE_LIMIT = 200_000;
    private static final long NONE = Long.MIN_VALUE;

    private static final ThreadLocal<Boolean> INNER = ThreadLocal.withInitial(() -> false);
    private static volatile Cache cache;

    private record Cache(long seed, RegistryAccess registries, RandomSpreadStructurePlacement placement,
                         List<Structure> towers, Map<Long, Long> peaks, Map<Long, Boolean> survives) {
    }

    private TowerSpacing() {
    }

    /** Replaces the result of Structure#findValidGenerationPoint for the towers. */
    public static Optional<Structure.GenerationStub> filter(Structure self, Structure.GenerationContext ctx,
                                                           Optional<Structure.GenerationStub> result) {
        if (INNER.get() || !(self instanceof JigsawStructure)) {
            return result;
        }
        Cache c = cache(ctx);
        if (c == null || !containsIdentity(c.towers(), self)) {
            return result;
        }
        ChunkPos pos = ctx.f_226628_(); // chunkPos
        long seed = ctx.f_226627_();
        // Only spots of the set's own grid; /place structure elsewhere is left as it is.
        if (!isGridSpot(c, seed, pos.f_45578_, pos.f_45579_)) {
            return result;
        }
        long peak = peak(c, ctx, pos.f_45578_, pos.f_45579_);
        if (peak == NONE || !survives(c, ctx, pos.f_45578_, pos.f_45579_)) {
            return Optional.empty();
        }
        BlockPos at = BlockPos.m_122022_(peak); // of(long)
        // The spot's peak can suit another of the set's towers better (biome); let that one have it.
        if (!self.m_226559_().m_203333_(biomeAt(ctx, at))) {
            return Optional.empty();
        }
        return build((JigsawStructure) self, ctx, at);
    }

    /** Builds the tower with the centre of its footprint at {@code at}. */
    private static Optional<Structure.GenerationStub> build(JigsawStructure s, Structure.GenerationContext ctx, BlockPos at) {
        JigsawStructureAccessor j = (JigsawStructureAccessor) (Object) s;
        ChunkPos cp = ctx.f_226628_();
        // First build at the spot to learn how the (random) rotation offsets the centre, then again,
        // with the same random sequence, moved so the centre lands on the peak.
        Optional<Structure.GenerationStub> first = buildAt(j, ctx, cp, at.m_123341_(), at.m_123343_());
        if (first.isEmpty()) {
            return first;
        }
        BlockPos c = first.get().f_226669_();
        int dx = at.m_123341_() - c.m_123341_(), dz = at.m_123343_() - c.m_123343_();
        return buildAt(j, ctx, cp, at.m_123341_() + dx, at.m_123343_() + dz);
    }

    private static Optional<Structure.GenerationStub> buildAt(JigsawStructureAccessor j, Structure.GenerationContext ctx,
                                                             ChunkPos cp, int x, int z) {
        WorldgenRandom rnd = new WorldgenRandom(new LegacyRandomSource(0L));
        rnd.m_190068_(ctx.f_226627_(), cp.f_45578_, cp.f_45579_); // setLargeFeatureSeed
        Structure.GenerationContext g = new Structure.GenerationContext(ctx.f_226621_(), ctx.f_226622_(),
                ctx.f_226623_(), ctx.f_226624_(), ctx.f_226625_(), rnd, ctx.f_226627_(), cp, ctx.f_226629_(),
                ctx.f_226630_());
        int y = j.bth$startHeight().m_213859_(rnd, new WorldGenerationContext(ctx.f_226622_(), ctx.f_226629_()));
        return JigsawPlacement.m_227238_(g, j.bth$startPool(), j.bth$startJigsawName(), j.bth$maxDepth(),
                new BlockPos(x, y, z), j.bth$useExpansionHack(), j.bth$projectStartToHeightmap(),
                j.bth$maxDistanceFromCenter());
    }

    /**
     * The spot's tower position (packed BlockPos), or NONE: the highest sampled point within
     * SEARCH_RADIUS of the spot's chunk that is in one of the set's tower biomes and is flat enough.
     */
    private static long peak(Cache c, Structure.GenerationContext ctx, int cx, int cz) {
        long k = key(cx, cz);
        Long known = c.peaks().get(k);
        if (known != null) {
            return known;
        }
        // Terrain heights are expensive (a full noise column each), so: a cheap biome check rules out
        // spots with no tower biome nearby, heights are taken on a coarse grid and then refined only
        // around the highest coarse point, and only the highest few candidates are checked in full.
        ChunkGenerator gen = ctx.f_226622_();
        int mx = cx * 16 + 8, mz = cz * 16 + 8;
        List<int[]> pts = new ArrayList<>();
        int[] best = null;
        for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx += COARSE_STEP) {
            for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz += COARSE_STEP) {
                if (dx * dx + dz * dz <= SEARCH_RADIUS * SEARCH_RADIUS && likelyTowerBiome(c, ctx, mx + dx, mz + dz)) {
                    int[] p = {mx + dx, mz + dz, height(ctx, gen, mx + dx, mz + dz), dx * dx + dz * dz};
                    pts.add(p);
                    if (best == null || p[2] > best[2]) {
                        best = p;
                    }
                }
            }
        }
        long found = NONE;
        if (best != null) {
            int bx = best[0], bz = best[1];
            for (int dx = -REFINE_RADIUS; dx <= REFINE_RADIUS; dx += FINE_STEP) {
                for (int dz = -REFINE_RADIUS; dz <= REFINE_RADIUS; dz += FINE_STEP) {
                    int x = bx + dx, z = bz + dz;
                    long ox = x - mx, oz = z - mz;
                    if ((dx != 0 || dz != 0) && ox * ox + oz * oz <= (long) SEARCH_RADIUS * SEARCH_RADIUS
                            && likelyTowerBiome(c, ctx, x, z)) {
                        pts.add(new int[]{x, z, height(ctx, gen, x, z), (int) (ox * ox + oz * oz)});
                    }
                }
            }
            // Highest first; nearer the spot first on equal height.
            pts.sort((a, b) -> a[2] != b[2] ? Integer.compare(b[2], a[2]) : Integer.compare(a[3], b[3]));
            for (int i = 0; i < pts.size() && i < MAX_CANDIDATES; i++) {
                int[] p = pts.get(i);
                if (p[2] < MIN_HEIGHT) {
                    break; // sorted highest first: the rest are lower still
                }
                BlockPos at = new BlockPos(p[0], p[2], p[1]);
                if (inAnyTowerBiome(c, ctx, at) && flat(ctx, gen, p[0], p[1], p[2])) {
                    found = at.m_121878_(); // asLong
                    break;
                }
            }
        }
        c.peaks().put(k, found);
        return found;
    }

    /** Whether the spot at (ax, az) keeps its tower: no higher surviving tower within MIN_DISTANCE. */
    private static boolean survives(Cache c, Structure.GenerationContext ctx, int ax, int az) {
        long k = key(ax, az);
        Boolean known = c.survives().get(k);
        if (known != null) {
            return known;
        }
        long seed = ctx.f_226627_();
        long rank = rank(seed, ax, az);
        BlockPos a = BlockPos.m_122022_(peak(c, ctx, ax, az));
        int spacing = c.placement().m_205003_();
        // Spot chunks whose towers could be within MIN_DISTANCE of this one.
        int reach = (MIN_DISTANCE + 2 * SEARCH_RADIUS + 15) / 16 + 1;
        boolean keep = true;
        search:
        for (int rx = Math.floorDiv(ax - reach, spacing); rx <= Math.floorDiv(ax + reach, spacing); rx++) {
            for (int rz = Math.floorDiv(az - reach, spacing); rz <= Math.floorDiv(az + reach, spacing); rz++) {
                ChunkPos b = c.placement().m_227008_(seed, rx * spacing, rz * spacing); // getPotentialStructureChunk
                int bx = b.f_45578_, bz = b.f_45579_;
                if (bx == ax && bz == az) {
                    continue;
                }
                long bp = peak(c, ctx, bx, bz);
                if (bp == NONE) {
                    continue;
                }
                BlockPos p = BlockPos.m_122022_(bp);
                // B takes priority when its tower stands higher; equal heights go by the seeded rank.
                if (p.m_123342_() < a.m_123342_() || (p.m_123342_() == a.m_123342_() && rank(seed, bx, bz) <= rank)) {
                    continue;
                }
                long dx = p.m_123341_() - a.m_123341_(), dz = p.m_123343_() - a.m_123343_();
                if (dx * dx + dz * dz < (long) MIN_DISTANCE * MIN_DISTANCE && survives(c, ctx, bx, bz)) {
                    keep = false;
                    break search;
                }
            }
        }
        c.survives().put(k, keep);
        return keep;
    }

    private static boolean inAnyTowerBiome(Cache c, Structure.GenerationContext ctx, BlockPos at) {
        Holder<Biome> biome = biomeAt(ctx, at);
        for (Structure t : c.towers()) {
            HolderSet<Biome> biomes = t.m_226559_();
            if (biomes.m_203333_(biome)) {
                return true;
            }
        }
        return false;
    }

    /** Cheap pre-check: a tower biome at this column, judged high above the ground. */
    private static boolean likelyTowerBiome(Cache c, Structure.GenerationContext ctx, int x, int z) {
        return inAnyTowerBiome(c, ctx, new BlockPos(x, BIOME_PROBE_Y, z));
    }

    private static Holder<Biome> biomeAt(Structure.GenerationContext ctx, BlockPos at) {
        return ctx.f_226623_().m_203407_(QuartPos.m_175400_(at.m_123341_()), QuartPos.m_175400_(at.m_123342_()),
                QuartPos.m_175400_(at.m_123343_()), ctx.f_226624_().m_224579_()); // getNoiseBiome
    }

    /** The ground at the footprint's edges is at most MAX_DROP blocks below the centre. */
    private static boolean flat(Structure.GenerationContext ctx, ChunkGenerator gen, int x, int z, int h0) {
        int[][] edges = {{-HALF, -HALF}, {0, -HALF}, {HALF, -HALF}, {-HALF, 0}, {HALF, 0}, {-HALF, HALF}, {0, HALF}, {HALF, HALF}};
        for (int[] e : edges) {
            if (h0 - height(ctx, gen, x + e[0], z + e[1]) > MAX_DROP) {
                return false;
            }
        }
        return true;
    }

    private static int height(Structure.GenerationContext ctx, ChunkGenerator gen, int x, int z) {
        return gen.m_214096_(x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.f_226629_(), ctx.f_226624_()); // getBaseHeight
    }

    private static boolean containsIdentity(List<Structure> list, Structure s) {
        for (Structure t : list) {
            if (t == s) {
                return true;
            }
        }
        return false;
    }

    private static Cache cache(Structure.GenerationContext ctx) {
        long seed = ctx.f_226627_();
        RegistryAccess ra = ctx.f_226621_();
        Cache c = cache;
        if (c != null && c.seed() == seed && c.registries() == ra) {
            if (c.peaks().size() + c.survives().size() > CACHE_LIMIT) {
                c.peaks().clear();
                c.survives().clear();
            }
            return c;
        }
        StructureSet set = ra.m_175515_(Registries.f_256998_).m_7745_(SET); // registryOrThrow, get
        if (set == null || !(set.f_210004_() instanceof RandomSpreadStructurePlacement placement)) {
            return null;
        }
        List<Structure> towers = new ArrayList<>();
        for (StructureSet.StructureSelectionEntry e : set.f_210003_()) {
            towers.add(e.f_210026_().m_203334_());
        }
        c = new Cache(seed, ra, placement, towers, new ConcurrentHashMap<>(), new ConcurrentHashMap<>());
        cache = c;
        return c;
    }

    private static boolean isGridSpot(Cache c, long seed, int cx, int cz) {
        ChunkPos p = c.placement().m_227008_(seed, cx, cz); // getPotentialStructureChunk
        return p.f_45578_ == cx && p.f_45579_ == cz;
    }

    private static long key(int cx, int cz) {
        return ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
    }

    private static long rank(long seed, int cx, int cz) {
        long h = seed ^ (cx * 0x9E3779B97F4A7C15L) ^ (cz * 0xC2B2AE3D27D4EB4FL);
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return h;
    }
}
