package bth.tweaks.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.ModList;
import vice.sol_valheim.ValheimFoodData;
import vice.sol_valheim.accessors.PlayerEntityMixinDataAccessor;

/**
 * Spice of Life: Valheim Edition replaces the vanilla hunger bar with food slots. Only touch its
 * classes when it is loaded, so the mixins that call this keep working without it.
 *
 * Leaving the End through the exit portal replaces the player with a new one, the same way
 * respawning does, and vanilla copies inventory, experience and hunger over. Spice of Life never
 * copies its eaten food, so the new player started with empty food slots. onClone copies them over
 * unless the player died (death clears the slots on purpose).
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

    /** PlayerEvent.Clone listener, only registered when Spice of Life is loaded. */
    public static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath() && !event.getEntity().m_9236_().f_46443_) {
            Access.copyFood(event.getOriginal(), event.getEntity());
        }
    }

    /** Kept in its own class so Spice of Life classes are only loaded when the mod is present. */
    private static final class Access {
        static boolean canEat(Player player, Item item) {
            return ((PlayerEntityMixinDataAccessor) player).sol_valheim$getFoodData().canEat(item);
        }

        private static java.lang.reflect.Field foodField;

        static void copyFood(Player from, Player to) {
            ValheimFoodData source = ownFoodData(from);
            ValheimFoodData target = ownFoodData(to);
            if (source == null || target == null || source == target) {
                return;
            }
            ValheimFoodData copy = ValheimFoodData.read(source.save(new CompoundTag()));
            target.MaxItemSlots = copy.MaxItemSlots;
            target.DrinkSlot = copy.DrinkSlot;
            target.ItemEntries = copy.ItemEntries;
        }

        /**
         * The food data Spice of Life's tick works on. A new player's synced copy (what
         * sol_valheim$getFoodData returns) is a different object until the tick first syncs it, so
         * write the mod's own field; the tick then sends it to the client.
         */
        private static ValheimFoodData ownFoodData(Player player) {
            try {
                if (foodField == null) {
                    for (java.lang.reflect.Field f : Player.class.getDeclaredFields()) {
                        if (f.getType() == ValheimFoodData.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                            f.setAccessible(true);
                            foodField = f;
                            break;
                        }
                    }
                }
                return foodField == null ? null : (ValheimFoodData) foodField.get(player);
            } catch (ReflectiveOperationException | RuntimeException e) {
                return null;
            }
        }
    }
}
