package bth.tweaks.mixin.compat;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Rats gives husks (12%) and desert skeletons (25%) an Archeologist Hat every time they join the
 * world, which includes every time their chunk loads from disk, and it replaces whatever they wear
 * on their head. That deleted helmets and, worst of all, the head of YUNG's Better Desert Temples'
 * pharaoh, which is how that mod recognises him: killing him then no longer cleared his temple.
 * Only hand out the hat to mobs with nothing on their head.
 */
@Mixin(targets = "com.github.alexthe666.rats.server.events.ForgeEvents", remap = false)
public class RatsHatMixin {
    private static final String JOIN = "onEntityJoinWorld(Lnet/minecraftforge/event/entity/EntityJoinLevelEvent;)V";

    @Redirect(method = JOIN, remap = false, at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/world/entity/monster/Husk;m_8061_(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V"))
    private static void bth$huskHat(Husk mob, EquipmentSlot slot, ItemStack hat) {
        bth$giveHat(mob, slot, hat);
    }

    @Redirect(method = JOIN, remap = false, at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/world/entity/monster/Husk;m_21409_(Lnet/minecraft/world/entity/EquipmentSlot;F)V"))
    private static void bth$huskHatDrop(Husk mob, EquipmentSlot slot, float chance) {
        bth$hatDropChance(mob, slot, chance);
    }

    @Redirect(method = JOIN, remap = false, at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/world/entity/monster/AbstractSkeleton;m_8061_(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V"))
    private static void bth$skeletonHat(AbstractSkeleton mob, EquipmentSlot slot, ItemStack hat) {
        bth$giveHat(mob, slot, hat);
    }

    @Redirect(method = JOIN, remap = false, at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/world/entity/monster/AbstractSkeleton;m_21409_(Lnet/minecraft/world/entity/EquipmentSlot;F)V"))
    private static void bth$skeletonHatDrop(AbstractSkeleton mob, EquipmentSlot slot, float chance) {
        bth$hatDropChance(mob, slot, chance);
    }

    private static void bth$giveHat(Mob mob, EquipmentSlot slot, ItemStack hat) {
        if (mob.m_6844_(slot).m_41619_()) { // getItemBySlot(slot).isEmpty()
            mob.m_8061_(slot, hat); // setItemSlot
        }
    }

    /** The hat always drops; leave the drop chance of whatever the mob kept on its head alone. */
    private static void bth$hatDropChance(Mob mob, EquipmentSlot slot, float chance) {
        var key = ForgeRegistries.ITEMS.getKey(mob.m_6844_(slot).m_41720_()); // getItem
        if (key != null && key.toString().equals("rats:archeologist_hat")) {
            mob.m_21409_(slot, chance); // setDropChance
        }
    }
}
