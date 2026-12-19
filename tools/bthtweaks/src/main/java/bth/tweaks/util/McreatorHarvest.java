package bth.tweaks.util;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Enlightened End (made with MCreator) replaces the harvest check of most of its blocks with
 * "the held item is a vanilla PickaxeItem of at least tier N". Paxels, the PneumaticCraft
 * jackhammer, Tetra and other mining tools that aren't PickaxeItems then break the block
 * without dropping anything.
 *
 * When that check fails for a tool that can mine the block, it is asked again as if the player
 * held the vanilla pickaxe of the tool's tier, so each block keeps its own tier requirement.
 * Tools without a vanilla tier (Tetra) pass when they can mine the block at all.
 */
public final class McreatorHarvest {
    private static final String[] NAMESPACES = {"enlightened_end"};

    private McreatorHarvest() {}

    public static boolean canHarvest(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        if (state.canHarvestBlock(level, pos, player)) {
            return true;
        }
        if (!affected(state)) {
            return false;
        }
        ItemStack held = player.m_21205_(); // getMainHandItem
        Item item = held.m_41720_(); // getItem
        if (held.m_41619_() || item instanceof PickaxeItem) { // isEmpty
            return false; // the block's own answer stands for real pickaxes
        }
        if (!held.m_41735_(state)) { // isCorrectToolForDrops: right tool type and tier
            return false;
        }
        if (!(item instanceof TieredItem tiered)) {
            return true;
        }
        Inventory inv = player.m_150109_(); // getInventory
        int slot = inv.f_35977_; // selected
        ItemStack original = inv.f_35974_.get(slot); // items
        if (original != held) {
            return true; // main hand isn't the selected slot; nothing to stand in for
        }
        inv.f_35974_.set(slot, new ItemStack(pickaxeFor(tiered.m_43314_().m_6604_()))); // getTier, getLevel
        try {
            return state.canHarvestBlock(level, pos, player);
        } finally {
            inv.f_35974_.set(slot, original);
        }
    }

    private static boolean affected(BlockState state) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.m_60734_()); // getBlock
        if (id == null) {
            return false;
        }
        String ns = id.m_135827_(); // getNamespace
        for (String n : NAMESPACES) {
            if (n.equals(ns)) {
                return true;
            }
        }
        return false;
    }

    private static Item pickaxeFor(int level) {
        if (level <= 0) return Items.f_42422_; // wooden_pickaxe
        if (level == 1) return Items.f_42427_; // stone_pickaxe
        if (level == 2) return Items.f_42385_; // iron_pickaxe
        if (level == 3) return Items.f_42390_; // diamond_pickaxe
        return Items.f_42395_; // netherite_pickaxe
    }
}
