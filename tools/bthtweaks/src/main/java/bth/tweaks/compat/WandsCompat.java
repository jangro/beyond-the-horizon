package bth.tweaks.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * Per-wand choice of where Building Wands puts the items it mines. The mod puts them into any
 * Sophisticated Backpack you carry, with no setting. BTH Tweaks adds a "Mined items to backpack"
 * toggle to the wand menu's Backpack section; turned off, mined items go to your inventory and
 * backpacks only take what doesn't fit. Stored on the wand like the mod's own settings.
 */
public final class WandsCompat {
    /** Wand NBT key; true means mined items skip the backpack until the inventory is full. */
    public static final String KEY = "bthtweaks_inventory_first";

    private WandsCompat() {}

    public static boolean inventoryFirst(ItemStack wand) {
        CompoundTag tag = wand == null ? null : wand.m_41783_(); // getTag
        return tag != null && tag.m_128471_(KEY); // getBoolean
    }

    public static void setInventoryFirst(ItemStack wand, boolean value) {
        wand.m_41784_().m_128379_(KEY, value); // getOrCreateTag, putBoolean
    }

    /** Carries the setting along when the server copies the client's wand settings. */
    public static void copy(ItemStack from, ItemStack to) {
        CompoundTag tag = from == null ? null : from.m_41783_();
        if (to != null && tag != null && tag.m_128441_(KEY)) { // contains
            setInventoryFirst(to, tag.m_128471_(KEY));
        }
    }
}
