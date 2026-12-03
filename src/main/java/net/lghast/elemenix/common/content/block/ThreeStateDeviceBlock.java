package net.lghast.elemenix.common.content.block;

import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class ThreeStateDeviceBlock extends BaseEntityBlock {
    public static final BooleanProperty WORKING = BooleanProperty.create("working");
    public static final BooleanProperty DISABLED = BooleanProperty.create("disabled");

    protected ThreeStateDeviceBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WORKING, DISABLED);
    }

    public static BlockState setDeviceState(BlockState state, boolean working, boolean disabled) {
        return state.setValue(WORKING, working).setValue(DISABLED, disabled);
    }
}
