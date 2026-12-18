package bth.tweaks.compat;

import com.yungnickyoung.minecraft.betterdeserttemples.module.TagModule;
import com.yungnickyoung.minecraft.betterdeserttemples.world.state.ITempleStateCacheProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * YUNG's Better Desert Temples: a temple's mining fatigue only goes away when its pharaoh dies.
 * If the pharaoh is removed any other way (despawned, discarded by a mod or command, converted),
 * the temple can never be cleared and keeps its mining fatigue forever. Fixed upstream for 1.21.1
 * but not 1.20.1. When a pharaoh leaves the world for good without dying, clear its temple the
 * same way the mod does on a kill: mark it cleared, play the sound and lift the fatigue from
 * players inside it.
 */
public final class DesertTemplesCompat {
    private static final Logger LOG = LogManager.getLogger("BTH-Tweaks");
    /** Skin texture of the pharaoh's head, the same check Better Desert Temples uses. */
    private static final String PHARAOH_SKIN = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTM1MGMwNDk5YTY4YmNkOWM3NWIyNWMxOTIzMTQzOWIxMDhkMDI3NTlmNDM1ZTMzZTRhZWU5ZWQxZGQyNDFhMiJ9fX0=";

    private DesertTemplesCompat() {}

    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof Husk husk) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        // Unloading and dimension changes keep the pharaoh; a normal death is handled by the mod.
        if (husk.m_146911_() != Entity.RemovalReason.DISCARDED || husk.m_21224_() || !isPharaoh(husk)) {
            return;
        }
        BlockPos pos = husk.m_20183_();
        StructureStart temple = level.m_215010_().m_220491_(pos, TagModule.APPLIES_MINING_FATIGUE);
        if (!temple.m_73603_()) {
            LOG.warn("Pharaoh removed outside its temple at {}; no temple to clear", pos);
            return;
        }
        BlockPos templePos = temple.m_163625_().m_45615_();
        ((ITempleStateCacheProvider) level).getTempleStateCache().setTempleCleared(templePos, true);
        for (ServerPlayer player : level.m_6907_()) {
            BlockPos playerPos = player.m_20183_();
            if (level.m_46749_(playerPos)
                && level.m_215010_().m_220491_(playerPos, TagModule.APPLIES_MINING_FATIGUE).m_73603_()) {
                player.m_6330_(SoundEvents.f_11738_, SoundSource.HOSTILE, 1.0F, 1.0F); // playNotifySound
                player.m_21195_(MobEffects.f_19599_);
            }
        }
        LOG.info("Pharaoh at {} was removed without dying; cleared temple at {}", pos, templePos);
    }

    private static boolean isPharaoh(Husk husk) {
        for (ItemStack stack : husk.m_6168_()) {
            if (!stack.m_150930_(Items.f_42680_) || !stack.m_41782_()) {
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
            if (textures.size() == 1 && PHARAOH_SKIN.equals(textures.m_128728_(0).m_128461_("Value"))) {
                return true;
            }
        }
        return false;
    }
}
