package bth.tweaks.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import vice.sol_valheim.accessors.PlayerEntityMixinDataAccessor;

/**
 * Spice of Life: Valheim Edition replaces the vanilla hunger bar with food slots. Only touch its
 * classes when it is loaded, so the mixins that call this keep working without it.
 */
public final class SolValheimCompat {
    private static Boolean loaded;

    private SolValheimCompat() {}

    public static boolean isLoaded() {
        if (loaded == null) {
            loaded = ModList.get() != null && ModList.get().isLoaded("sol_valheim");
        }
        return loaded;
    }

    /** True when a free (or expiring) Spice of Life food slot would accept this item. */
    public static boolean canEat(Player player, Item item) {
        return Access.canEat(player, item);
    }

    /** Kept in its own class so Spice of Life classes are only loaded when the mod is present. */
    private static final class Access {
        static boolean canEat(Player player, Item item) {
            return ((PlayerEntityMixinDataAccessor) player).sol_valheim$getFoodData().canEat(item);
        }
    }
}
