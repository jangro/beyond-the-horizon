package bth.tweaks.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import vazkii.botania.api.item.Relic;
import vazkii.botania.api.mana.ManaItemHandler;
import vazkii.botania.xplat.XplatAbstractions;

/**
 * Lets feeding upgrades use Botania's Fruit of Grisaia, which is not a food item. With Spice of Life:
 * Valheim Edition, the pack makes it edible by hand with a script (kubejs/server_scripts/src/item_events.js):
 * a bite costs mana and fills a food slot with the bth:fruit_of_grisaia stand-in. This does the same.
 */
public final class GrisaiaFruitCompat {
    private static final ResourceLocation FRUIT = new ResourceLocation("botania", "infinite_fruit");
    private static final ResourceLocation STAND_IN = new ResourceLocation("bth", "fruit_of_grisaia");
    /** Same as GRISAIA_MANA_COST in the script. */
    private static final int MANA_COST = 16000;

    private GrisaiaFruitCompat() {}

    /** Whether this is the fruit and it can be eaten the way described above. */
    public static boolean isFruit(ItemStack stack) {
        return !stack.m_41619_() && FRUIT.equals(ForgeRegistries.ITEMS.getKey(stack.m_41720_()))
            && ForgeRegistries.ITEMS.containsKey(STAND_IN) && SolValheimCompat.isLoaded()
            && ModList.get().isLoaded("botania");
    }

    /** Takes a bite if there is room for it, the fruit belongs to the player and they carry enough mana. */
    public static boolean tryEat(Player player, ItemStack fruit) {
        if (player.m_9236_().f_46443_) {
            return false;
        }
        Item standIn = ForgeRegistries.ITEMS.getValue(STAND_IN);
        if (!SolValheimCompat.shouldAutoFeed(player, standIn) || !Access.pay(player, fruit)) {
            return false;
        }
        SolValheimCompat.eat(player, standIn);
        player.m_9236_().m_6263_(null, player.m_20185_(), player.m_20186_(), player.m_20189_(),
            SoundEvents.f_11912_, SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    /** Kept in its own class so Botania classes are only loaded when the mod is present. */
    private static final class Access {
        static boolean pay(Player player, ItemStack fruit) {
            Relic relic = XplatAbstractions.INSTANCE.findRelic(fruit);
            return relic != null && relic.isRightPlayer(player)
                && ManaItemHandler.instance().requestManaExact(fruit, player, MANA_COST, true);
        }
    }
}
