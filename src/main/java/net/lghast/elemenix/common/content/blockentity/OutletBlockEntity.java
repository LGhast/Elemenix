package net.lghast.elemenix.common.content.blockentity;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.content.block.ChannelBlock;
import net.lghast.elemenix.common.content.block.OutletBlock;
import net.lghast.elemenix.common.content.block.ShuntBlock;
import net.lghast.elemenix.common.content.block.AbstractTransformerBlock;
import net.lghast.elemenix.config.CommonConfig;
import net.lghast.elemenix.register.content.ModBlockEntities;
import net.lghast.elemenix.common.system.transfer.ElemenixHolder;
import net.lghast.elemenix.core.Elemenix;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class OutletBlockEntity extends BlockEntity {
    public static final int DEFAULT_OUTPUT_PERCENT = 100;
    public static final int MIN_OUTPUT_PERCENT = 0;
    public static final int MAX_OUTPUT_PERCENT = 100;
    public static final int OUTPUT_INTERVAL = 20;
    public static final int MAX_PATH_LENGTH = 16;

    private int outputPercent = DEFAULT_OUTPUT_PERCENT;
    private int outputTimer = 0;
    private int workGrace = 0;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return outputPercent;
        }

        @Override
        public void set(int index, int value) {
            outputPercent = clampPercent(value);
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public OutletBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OUTLET.get(), pos, state);
    }

    public void setOutputPercent(int percent) {
        this.outputPercent = clampPercent(percent);
        setChanged();
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    private static int clampPercent(int value) {
        return Math.max(MIN_OUTPUT_PERCENT, Math.min(MAX_OUTPUT_PERCENT, value));
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) return;
        if (!Elemenics.started) return;

        boolean wasWorking = state.getValue(OutletBlock.WORKING);
        boolean wasDisabled = state.getValue(OutletBlock.DISABLED);
        boolean disabled = level.hasNeighborSignal(pos) || outputPercent == 0;

        boolean isWorking = false;

        if (disabled) {
            outputTimer = 0;
        } else {
            ElemenixHolder source = findSource(level);
            ElemenixHolder target = findTarget(level);
            if (source != null && target != null && source != target && canTransfer(source, target)) {
                outputTimer++;
                if (outputTimer >= OUTPUT_INTERVAL) {
                    outputTimer = 0;
                    transfer(source, target);
                }
                isWorking = true;
            } else {
                outputTimer = 0;
            }
        }

        if (isWorking) {
            workGrace = 20;
        } else if (workGrace > 0) {
            workGrace--;
            isWorking = true;
        }

        if (wasWorking != isWorking || wasDisabled != disabled) {
            level.setBlock(pos, state.setValue(OutletBlock.WORKING, isWorking).setValue(OutletBlock.DISABLED, disabled), Block.UPDATE_ALL);
        }
    }

    private ElemenixHolder findSource(Level level) {
        Direction facing = getBlockState().getValue(OutletBlock.FACING);
        BlockPos sourcePos = worldPosition.relative(facing.getOpposite());
        BlockEntity be = level.getBlockEntity(sourcePos);
        return be instanceof ElemenixHolder holder ? holder : null;
    }

    private ElemenixHolder findTarget(Level level) {
        Direction current = getBlockState().getValue(OutletBlock.FACING);
        BlockPos cursor = worldPosition;

        for (int i = 0; i < MAX_PATH_LENGTH; i++) {
            cursor = cursor.relative(current);
            BlockState state = level.getBlockState(cursor);

            if (state.getBlock() instanceof ChannelBlock) {
                if (state.getValue(ChannelBlock.INPUT) != current.getOpposite()) {
                    return null;
                }
                current = state.getValue(ChannelBlock.FACING);
            } else {
                BlockEntity be = level.getBlockEntity(cursor);
                return be instanceof ElemenixHolder holder ? holder : null;
            }
        }
        return null;
    }

    private boolean canTransfer(ElemenixHolder source, ElemenixHolder target) {
        if (!isPathValid(source, target)) return false;

        for (Elemenix type : Elemenix.values()) {
            if (!isTypeTransferable(source, target, type)) continue;
            if (source.canExtract(type) && target.canReceive(type) && source.getStored(type) > 0) {
                return true;
            }
        }
        return false;
    }

    private void transfer(ElemenixHolder source, ElemenixHolder target) {
        boolean filterSingle = isFrontSingleFilter(source);

        long cap = getMaxOutputPerType();
        if (filterSingle) {
            cap = (long) (cap * CommonConfig.EJECTOR_FRONT_BONUS.get());
        }

        for (Elemenix type : Elemenix.values()) {
            if (!isTypeTransferable(source, target, type)) continue;
            if (!source.canExtract(type) || !target.canReceive(type)) continue;
            long available = source.getStored(type);
            if (available <= 0) continue;
            long amount = Math.min(available, cap);
            long accepted = target.receive(type, amount);
            if (accepted > 0) {
                source.extract(type, accepted);
            }
        }
    }

    private boolean isExtractingFromFront(EjectorBlockEntity ejector) {
        Direction outletFacing = getBlockState().getValue(OutletBlock.FACING);
        return outletFacing == ejector.getFront();
    }

    private boolean isExtractingFromFront(ShuntBlockEntity shunt) {
        Direction outletFacing = getBlockState().getValue(OutletBlock.FACING);
        return outletFacing == shunt.getFront();
    }

    private boolean isReceivingFromFront(EjectorBlockEntity ejector) {
        Direction outletFacing = getBlockState().getValue(OutletBlock.FACING);
        return outletFacing == ejector.getFront().getOpposite();
    }

    private boolean isReceivingFromFront(ShuntBlockEntity shunt) {
        Direction outletFacing = getBlockState().getValue(OutletBlock.FACING);
        return outletFacing == shunt.getFront().getOpposite();
    }

    private boolean canExtractFromEjector(EjectorBlockEntity ejector, Elemenix type) {
        int filterIndex = ejector.getFilterIndex();
        if (filterIndex == EjectorBlockEntity.FILTER_ALL) {
            return true;
        }
        if (isExtractingFromFront(ejector)) {
            return type.getIndex() == filterIndex;
        }
        return type.getIndex() != filterIndex;
    }

    private boolean canExtractFromShunt(ShuntBlockEntity shunt, Elemenix type) {
        int filterIndex = shunt.getFilterIndex();
        if (filterIndex == ShuntBlockEntity.FILTER_UNSPECIFIED) {
            return false;
        }
        if (isExtractingFromFront(shunt)) {
            return type.getIndex() == filterIndex;
        }
        return type.getIndex() != filterIndex;
    }

    private boolean canReceiveIntoEjector(EjectorBlockEntity ejector) {
        return !isReceivingFromFront(ejector);
    }

    private boolean canReceiveIntoShunt(ShuntBlockEntity shunt) {
        return !isReceivingFromFront(shunt);
    }

    private boolean isFrontSingleFilter(ElemenixHolder source) {
        return source instanceof EjectorBlockEntity ejector && isExtractingFromFront(ejector)
                && ejector.getFilterIndex() != EjectorBlockEntity.FILTER_ALL;
    }

    private boolean isTypeTransferable(ElemenixHolder source, ElemenixHolder target, Elemenix type) {
        if (source instanceof EjectorBlockEntity ejector && !canExtractFromEjector(ejector, type)) {
            return false;
        }
        if (source instanceof ShuntBlockEntity shunt && !canExtractFromShunt(shunt, type)) {
            return false;
        }
        if (target instanceof EjectorBlockEntity ejector && !canReceiveIntoEjector(ejector)) {
            return false;
        }
        return !(target instanceof ShuntBlockEntity shunt) || canReceiveIntoShunt(shunt);
    }

    private boolean isPathValid(ElemenixHolder source, ElemenixHolder target) {
        if (target instanceof EjectorBlockEntity ejector && isReceivingFromFront(ejector)) {
            return false;
        }
        if (target instanceof ShuntBlockEntity shunt && isReceivingFromFront(shunt)) {
            return false;
        }
        if (source instanceof EjectorBlockEntity ejector && isExtractingFromFront(ejector)) {
            if (ejector.isDisabled()) return false;
            int filterIndex = ejector.getFilterIndex();
            if (filterIndex != EjectorBlockEntity.FILTER_ALL) {
                Elemenix filterType = Elemenix.values()[filterIndex];
                if (target instanceof TransformerBlockEntity transformer) {
                    AbstractTransformerBlock block = transformer.getTransformerBlock();
                    return block == null || filterType == block.getInputElemenixA() || filterType == block.getInputElemenixB();
                }
            }
        }
        if (source instanceof ShuntBlockEntity shunt && isExtractingFromFront(shunt)) {
            if (shunt.getBlockState().getValue(ShuntBlock.DISABLED)) return false;
            int filterIndex = shunt.getFilterIndex();
            if (filterIndex != ShuntBlockEntity.FILTER_UNSPECIFIED) {
                Elemenix filterType = Elemenix.values()[filterIndex];
                if (target instanceof TransformerBlockEntity transformer) {
                    AbstractTransformerBlock block = transformer.getTransformerBlock();
                    return block == null || filterType == block.getInputElemenixA() || filterType == block.getInputElemenixB();
                }
            }
        }
        return true;
    }

    public int getOutputMultiplier() {
        return getBlockState().getBlock() instanceof OutletBlock outletBlock ? outletBlock.getOutputMultiplier() : 1;
    }

    private long getMaxOutputPerType() {
        return (long) CommonConfig.OUTLET_MAX_OUTPUT_PER_TYPE.get() * getOutputMultiplier() * outputPercent / MAX_OUTPUT_PERCENT;
    }

    public boolean[] getAllowedOutputs() {
        boolean[] allowed = new boolean[6];
        if (level == null) return allowed;
        ElemenixHolder source = findSource(level);
        ElemenixHolder target = findTarget(level);
        if (source == null || target == null || source == target) return allowed;
        for (Elemenix type : Elemenix.values()) {
            if (isTypeTransferable(source, target, type)
                    && source.canExtract(type)
                    && target.canReceive(type)
                    && target.hasRoom(type)) {
                allowed[type.getIndex()] = true;
            }
        }
        return allowed;
    }

    public boolean[] getCurrentOutputs() {
        boolean[] current = new boolean[6];
        boolean[] allowed = getAllowedOutputs();
        if (level == null) return current;
        ElemenixHolder source = findSource(level);
        if (source == null) return current;
        for (Elemenix type : Elemenix.values()) {
            current[type.getIndex()] = allowed[type.getIndex()] && source.getStored(type) > 0;
        }
        return current;
    }

    public OutletPath getPath() {
        if (level == null) {
            return new OutletPath(null, null, false);
        }
        ElemenixHolder source = findSource(level);
        ElemenixHolder target = findTarget(level);
        if (source instanceof BlockEntity sourceBe && target instanceof BlockEntity targetBe && sourceBe != targetBe) {
            return new OutletPath(sourceBe.getBlockState().getBlock(), targetBe.getBlockState().getBlock(), isPathValid(source, target));
        }
        return new OutletPath(null, null, false);
    }

    public record OutletPath(@Nullable Block source, @Nullable Block target, boolean valid) {
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        outputPercent = clampPercent(tag.getInt("OutputPercent"));
        outputTimer = tag.getInt("OutputTimer");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putInt("OutputPercent", outputPercent);
        tag.putInt("OutputTimer", outputTimer);
    }
}
