package bth.tweaks.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Lightman's Currency: a wallet that can collect coins also grabs ancient coins, because the
 * ancient coin item counts itself as a coin in code (ICoinLike), not through a tag or config.
 * Ancient coins are a collectible found in the pack's structures, not money, so they should go
 * to the inventory. Lightman's pickup handler (normal priority) returns early when the event's
 * result is already DENY, and Forge treats DENY like DEFAULT for the actual pickup, so setting
 * it first at HIGH priority keeps ancient coins out of the wallet and lets them be picked up as
 * normal items. Nothing is changed on the item itself.
 */
public final class LightmansCurrencyCompat {
    private static final ResourceLocation ANCIENT_COIN = new ResourceLocation("lightmanscurrency", "coin_ancient");

    private LightmansCurrencyCompat() {}

    public static void onItemPickup(EntityItemPickupEvent event) {
        if (event.getResult() == Event.Result.DEFAULT
            && ANCIENT_COIN.equals(ForgeRegistries.ITEMS.getKey(event.getItem().m_32055_().m_41720_()))) {
            event.setResult(Event.Result.DENY);
        }
    }
}
