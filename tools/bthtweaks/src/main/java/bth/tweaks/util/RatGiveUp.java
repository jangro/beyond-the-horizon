package bth.tweaks.util;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Shared bookkeeping for Rats work goals that give up on targets they can't get to. */
public final class RatGiveUp {
    /** Ticks a rat may spend on a target without making progress before it gives up (20 s). */
    public static final int GIVE_UP_TICKS = 400;
    /** How long a given-up target is left alone before the rat tries it again (5 min). */
    public static final long SKIP_TICKS = 6000;

    private RatGiveUp() {}

    /** True if this target was given up on recently. Forgets expired entries. */
    public static boolean isSkipped(Map<BlockPos, Long> skipped, Level level, BlockPos pos) {
        if (skipped.isEmpty()) {
            return false;
        }
        long now = level.m_46467_(); // getGameTime
        skipped.values().removeIf(until -> until <= now);
        return skipped.containsKey(pos);
    }

    public static void skip(Map<BlockPos, Long> skipped, Level level, BlockPos pos) {
        skipped.put(pos.m_7949_(), level.m_46467_() + SKIP_TICKS); // immutable, getGameTime
    }
}
