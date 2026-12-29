package bth.tweaks.compat.bloodmoon;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps the dial's chance up to date and synced, so Jade can show it. Works in every dimension. */
public class BloodMoonDialBlockEntity extends BlockEntity {
    private int mode;
    private int percent;
    private int ticks;

    public BloodMoonDialBlockEntity(BlockPos pos, BlockState state) {
        super(BloodMoon.DIAL_ENTITY.get(), pos, state);
    }

    void serverTick() {
        if (ticks++ % 20 == 0) {
            update();
        }
    }

    void update() {
        if (!(f_58857_ instanceof ServerLevel level)) {
            return;
        }
        ServerLevel overworld = level.m_7654_().m_129783_();
        BloodMoonState moon = BloodMoonState.get(overworld);
        int newMode = moon.mode(overworld);
        int newPercent = moon.percent(overworld);
        BlockState state = m_58900_();
        if (newMode != mode || newPercent != percent) {
            mode = newMode;
            percent = newPercent;
            m_6596_();
            level.m_7260_(f_58858_, state, state, 2);
        }
        int power = mode == BloodMoonState.NOW ? 15 : (percent * 14 + 99) / 100;
        if (state.m_61143_(BloodMoonDialBlock.POWER) != power) {
            level.m_7731_(f_58858_, state.m_61124_(BloodMoonDialBlock.POWER, power), 3);
        }
    }

    public Component text() {
        if (mode == BloodMoonState.NOW) {
            return Component.m_237115_("message.bthtweaks.blood_moon_now").m_130940_(ChatFormatting.RED);
        }
        return Component.m_237110_(mode == BloodMoonState.TONIGHT ? "message.bthtweaks.blood_moon_tonight" : "message.bthtweaks.blood_moon_tomorrow", percent);
    }

    @Override
    public void m_142466_(CompoundTag tag) {
        super.m_142466_(tag);
        mode = tag.m_128451_("Mode");
        percent = tag.m_128451_("Percent");
    }

    @Override
    protected void m_183515_(CompoundTag tag) {
        super.m_183515_(tag);
        tag.m_128405_("Mode", mode);
        tag.m_128405_("Percent", percent);
    }

    @Override
    public CompoundTag m_5995_() {
        CompoundTag tag = new CompoundTag();
        m_183515_(tag);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> m_58483_() {
        return ClientboundBlockEntityDataPacket.m_195640_(this);
    }
}
