package bth.tweaks.util;

/**
 * Marks spawn checks made for a trial spawner, which (as in 1.21) spawn their mobs regardless of
 * light level. See {@link bth.tweaks.mixin.compat.IronsTrialSpawnerMixin}.
 */
public final class SpawnerLight {
    private static final ThreadLocal<Boolean> IGNORE = ThreadLocal.withInitial(() -> false);

    private SpawnerLight() {
    }

    public static boolean ignored() {
        return IGNORE.get();
    }

    public static void set(boolean ignore) {
        IGNORE.set(ignore);
    }
}
