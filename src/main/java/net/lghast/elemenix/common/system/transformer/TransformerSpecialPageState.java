package net.lghast.elemenix.common.system.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class TransformerSpecialPageState {
    public static final TransformerSpecialPageState NONE = new TransformerSpecialPageState();

    public void tick(Level level, BlockPos pos, BlockState state, TransformerBlockEntity blockEntity) {
    }

    public void onInactive(TransformerBlockEntity blockEntity) {
    }

    public boolean shouldSuppressTransformingConsumption(TransformerBlockEntity blockEntity) {
        return false;
    }

    public void save(CompoundTag tag) {
        tag.putInt("GerminatingProgress", 0);
    }

    public void load(CompoundTag tag) {
    }

    public void writeUpdateTag(CompoundTag tag) {
        tag.putInt("GerminatingProgress", 0);
    }
}
