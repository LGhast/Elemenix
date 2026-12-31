package net.lghast.elemenix.common.content.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SoulReshaperBlock extends ThreeStateDeviceBlock {
    public static final MapCodec<SoulReshaperBlock> CODEC = simpleCodec(SoulReshaperBlock::new);

    private static final VoxelShape COLLISION_SHAPE = Shapes.or(
            Block.box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0),
            Block.box(6.0, 9.0, 6.0, 10.0, 12.0, 10.0),
            Block.box(0.0, 9.0, 0.0, 6.0, 11.0, 6.0),
            Block.box(0.0, 11.0, 0.0, 4.0, 13.0, 4.0),
            Block.box(0.0, 13.0, 0.0, 2.0, 16.0, 2.0),
            Block.box(0.0, 9.0, 10.0, 6.0, 11.0, 16.0),
            Block.box(0.0, 11.0, 12.0, 4.0, 13.0, 16.0),
            Block.box(0.0, 13.0, 14.0, 2.0, 16.0, 16.0),
            Block.box(10.0, 9.0, 10.0, 16.0, 11.0, 16.0),
            Block.box(12.0, 11.0, 12.0, 16.0, 13.0, 16.0),
            Block.box(14.0, 13.0, 14.0, 16.0, 16.0, 16.0),
            Block.box(10.0, 9.0, 0.0, 16.0, 11.0, 6.0),
            Block.box(12.0, 11.0, 0.0, 16.0, 13.0, 4.0),
            Block.box(14.0, 13.0, 0.0, 16.0, 16.0, 2.0)
    );

    public SoulReshaperBlock(Properties properties) {
        super(properties.mapColor(MapColor.METAL).sound(SoundType.METAL).strength(3.5f).requiresCorrectToolForDrops()
                .lightLevel(state -> state.getValue(WORKING) || state.getValue(DISABLED) ? 6 : 0));
        this.registerDefaultState(this.stateDefinition.any().setValue(WORKING, false).setValue(DISABLED, false));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(DISABLED, level.hasNeighborSignal(pos)), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide) {
            boolean disabled = level.hasNeighborSignal(pos);
            if (state.getValue(DISABLED) != disabled) {
                level.setBlock(pos, state.setValue(DISABLED, disabled), Block.UPDATE_ALL);
            }
        }
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPE;
    }

    @Override
    public @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPE;
    }

    @Override
    public @NotNull RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }
}
