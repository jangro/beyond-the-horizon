package bth.tweaks.compat.bloodmoon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Shows the chance of a blood moon, and gives a redstone signal that rises with it: 14 at 100%, 15 while one is up. */
public class BloodMoonDialBlock extends Block implements EntityBlock {
    public static final IntegerProperty POWER = BlockStateProperties.f_61426_;
    private static final VoxelShape SHAPE = Block.m_49796_(0, 0, 0, 16, 6, 16);

    public BloodMoonDialBlock() {
        super(BlockBehaviour.Properties.m_284310_().m_284180_(MapColor.f_283947_).m_60978_(1.5F).m_60918_(SoundType.f_154677_)
            .m_60953_(state -> state.m_61143_(POWER) == 15 ? 7 : 0));
        m_49959_(m_49966_().m_61124_(POWER, 0));
    }

    @Override
    protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
        builder.m_61104_(POWER);
    }

    @Override
    public VoxelShape m_5940_(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean m_7923_(BlockState state) {
        return true;
    }

    @Override
    public boolean m_7899_(BlockState state) {
        return true;
    }

    @Override
    public int m_6378_(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.m_61143_(POWER);
    }

    @Override
    public InteractionResult m_6227_(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.m_5776_() && level.m_7702_(pos) instanceof BloodMoonDialBlockEntity dial) {
            dial.update();
            player.m_5661_(dial.text(), true);
        }
        return InteractionResult.m_19078_(level.m_5776_());
    }

    @Override
    public BlockEntity m_142194_(BlockPos pos, BlockState state) {
        return new BloodMoonDialBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> m_142354_(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.m_5776_()) {
            return null;
        }
        return (l, pos, s, entity) -> {
            if (entity instanceof BloodMoonDialBlockEntity dial) {
                dial.serverTick();
            }
        };
    }
}
