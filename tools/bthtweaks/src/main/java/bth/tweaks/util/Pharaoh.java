package bth.tweaks.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Recognises YUNG's Better Desert Temples pharaoh the same way that mod does: a husk wearing his head. */
public final class Pharaoh {
    /** Skin texture of the pharaoh's head. */
    private static final String SKIN = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTM1MGMwNDk5YTY4YmNkOWM3NWIyNWMxOTIzMTQzOWIxMDhkMDI3NTlmNDM1ZTMzZTRhZWU5ZWQxZGQyNDFhMiJ9fX0=";

    private Pharaoh() {}

    public static boolean is(Husk husk) {
        for (ItemStack stack : husk.m_6168_()) { // getArmorSlots
            if (!stack.m_150930_(Items.f_42680_) || !stack.m_41782_()) { // is(PLAYER_HEAD), hasTag
                continue;
            }
            CompoundTag tag = stack.m_41783_();
            if (!tag.m_128425_("SkullOwner", 10)) {
                continue;
            }
            CompoundTag owner = tag.m_128469_("SkullOwner");
            if (!owner.m_128425_("Properties", 10)) {
                continue;
            }
            ListTag textures = owner.m_128469_("Properties").m_128437_("textures", 10);
            if (textures.size() == 1 && SKIN.equals(textures.m_128728_(0).m_128461_("Value"))) {
                return true;
            }
        }
        return false;
    }
}
