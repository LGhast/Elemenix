package net.lghast.elemenix.common.content.blockentity;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.content.block.ChannelBlock;
import net.lghast.elemenix.common.content.block.OutletBlock;
import net.lghast.elemenix.common.content.block.ThreeStateDeviceBlock;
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
import java.util.ArrayList;
import java.util.List;

@ParametersAreNonnullByDefault
public class OutletBlockEntity extends BlockEntity {
    public static final int DEFAULT_OUTPUT_PERCENT = 100;
    public static final int MIN_OUTPUT_PERCENT = 0;
    public static final int MAX_OUTPUT_PERCENT = 100;

    private int outputPercent = DEFAULT_OUTPUT_PERCENT;
    private int outputTimer = 0;
    private int workGrace = 0;
    @Nullable
    private PathCache cachedPath = null;
    @Nullable
    private FailedPath failedPath = null;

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
            cachedPath = null;
            failedPath = null;
        } else {
            PathCache path = resolvePath(level);
            ElemenixHolder source = path == null ? null : path.sourceHolder();
            ElemenixHolder target = path == null ? null : path.targetHolder();
            if (source != null && target != null && source != target && canTransfer(source, target)) {
                outputTimer++;
                if (outputTimer >= CommonConfig.OUTLET_OUTPUT_INTERVAL.get()) {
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
            level.setBlock(pos, ThreeStateDeviceBlock.setDeviceState(state, isWorking, disabled), Block.UPDATE_ALL);
        }
    }

    @Nullable
    private PathCache resolvePath(Level level) {
        PathCache cached = this.cachedPath;
        if (cached != null && cached.isValid(level, this)) {
            return cached;
        }
        FailedPath failed = this.failedPath;
        if (failed != null && failed.isValid(level, this)) {
            return null;
        }
        PathCache rebuilt = buildPath(level);
        this.cachedPath = rebuilt;
        return rebuilt;
    }

    @Nullable
    private PathCache buildPath(Level level) {
        BlockState outletState = getBlockState();
        if (!(outletState.getBlock() instanceof OutletBlock)) {
            failedPath = null;
            return null;
        }
        Direction facing = outletState.getValue(OutletBlock.FACING);
        BlockPos sourcePos = worldPosition.relative(facing.getOpposite());
        BlockEntity source = level.getBlockEntity(sourcePos);
        if (!(source instanceof ElemenixHolder)) {
            rememberFailure(facing, List.of(), List.of(), sourcePos, level.getBlockState(sourcePos));
            return null;
        }

        Direction current = facing;
        BlockPos cursor = worldPosition;
        List<BlockPos> positions = new ArrayList<>();
        List<BlockState> states = new ArrayList<>();

        int maxChannels = CommonConfig.OUTLET_MAX_CHANNEL_LENGTH.get();
        for (int i = 0; i < maxChannels; i++) {
            cursor = cursor.relative(current);
            BlockState state = level.getBlockState(cursor);

            if (!(state.getBlock() instanceof ChannelBlock)) {
                return connectTarget(level, facing, sourcePos, source, positions, states, cursor, state);
            }
            if (state.getValue(ChannelBlock.INPUT) != current.getOpposite()) {
                rememberFailure(facing, positions, states, cursor, state);
                return null;
            }
            positions.add(cursor.immutable());
            states.add(state);
            current = state.getValue(ChannelBlock.FACING);
        }

        cursor = cursor.relative(current);
        BlockState state = level.getBlockState(cursor);
        if (state.getBlock() instanceof ChannelBlock) {
            rememberFailure(facing, positions, states, cursor, state);
            return null;
        }
        return connectTarget(level, facing, sourcePos, source, positions, states, cursor, state);
    }

    @Nullable
    private PathCache connectTarget(Level level, Direction facing, BlockPos sourcePos, BlockEntity source,
                                    List<BlockPos> positions, List<BlockState> states,
                                    BlockPos targetPos, BlockState targetState) {
        BlockEntity target = level.getBlockEntity(targetPos);
        if (!(target instanceof ElemenixHolder)) {
            rememberFailure(facing, positions, states, targetPos, targetState);
            return null;
        }
        failedPath = null;
        return new PathCache(facing, sourcePos, source,
                positions.toArray(BlockPos[]::new), states.toArray(BlockState[]::new),
                targetPos.immutable(), targetState.getBlock(), target);
    }

    private void rememberFailure(Direction facing, List<BlockPos> positions, List<BlockState> states,
                                 BlockPos failPos, BlockState failState) {
        this.failedPath = new FailedPath(facing,
                positions.toArray(BlockPos[]::new), states.toArray(BlockState[]::new),
                failPos.immutable(), failState, CommonConfig.OUTLET_MAX_CHANNEL_LENGTH.get());
    }

    private record FailedPath(Direction facing, BlockPos[] positions, BlockState[] states,
                              BlockPos failPos, BlockState failState, int maxChannels) {
        private boolean isValid(Level level, OutletBlockEntity outlet) {
            BlockState outletState = outlet.getBlockState();
            if (!(outletState.getBlock() instanceof OutletBlock)) {
                return false;
            }
            if (outletState.getValue(OutletBlock.FACING) != facing) {
                return false;
            }
            if (CommonConfig.OUTLET_MAX_CHANNEL_LENGTH.get() != maxChannels) {
                return false;
            }
            for (int i = 0; i < positions.length; i++) {
                if (level.getBlockState(positions[i]) != states[i]) {
                    return false;
                }
            }
            return level.getBlockState(failPos) == failState;
        }
    }

    private static final class PathCache {
        private final Direction facing;
        private final BlockPos sourcePos;
        private final BlockEntity source;
        private final BlockPos[] positions;
        private final BlockState[] states;
        private final BlockPos targetPos;
        private final Block targetBlock;
        private final BlockEntity target;

        private PathCache(Direction facing, BlockPos sourcePos, BlockEntity source,
                          BlockPos[] positions, BlockState[] states,
                          BlockPos targetPos, Block targetBlock, BlockEntity target) {
            this.facing = facing;
            this.sourcePos = sourcePos;
            this.source = source;
            this.positions = positions;
            this.states = states;
            this.targetPos = targetPos;
            this.targetBlock = targetBlock;
            this.target = target;
        }

        private boolean isValid(Level level, OutletBlockEntity outlet) {
            BlockState outletState = outlet.getBlockState();
            if (!(outletState.getBlock() instanceof OutletBlock)) {
                return false;
            }
            if (outletState.getValue(OutletBlock.FACING) != facing) {
                return false;
            }
            if (positions.length > CommonConfig.OUTLET_MAX_CHANNEL_LENGTH.get()) {
                return false;
            }
            if (level.getBlockEntity(sourcePos) != source) {
                return false;
            }
            for (int i = 0; i < positions.length; i++) {
                if (level.getBlockState(positions[i]) != states[i]) {
                    return false;
                }
            }
            if (level.getBlockState(targetPos).getBlock() != targetBlock) {
                return false;
            }
            return level.getBlockEntity(targetPos) == target;
        }

        private ElemenixHolder sourceHolder() {
            return (ElemenixHolder) source;
        }

        private ElemenixHolder targetHolder() {
            return (ElemenixHolder) target;
        }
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
        if (level == null) return new boolean[6];
        return getAllowedOutputs(resolvePath(level));
    }

    private boolean[] getAllowedOutputs(@Nullable PathCache path) {
        boolean[] allowed = new boolean[6];
        if (path == null) return allowed;
        ElemenixHolder source = path.sourceHolder();
        ElemenixHolder target = path.targetHolder();
        if (source == target) return allowed;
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
        if (level == null) return current;
        PathCache path = resolvePath(level);
        if (path == null) return current;
        boolean[] allowed = getAllowedOutputs(path);
        ElemenixHolder source = path.sourceHolder();
        for (Elemenix type : Elemenix.values()) {
            current[type.getIndex()] = allowed[type.getIndex()] && source.getStored(type) > 0;
        }
        return current;
    }

    public OutletPath getPath() {
        if (level == null) {
            return new OutletPath(null, null, false);
        }
        PathCache path = resolvePath(level);
        if (path == null || path.source == path.target) {
            return new OutletPath(null, null, false);
        }
        return new OutletPath(path.source.getBlockState().getBlock(), path.target.getBlockState().getBlock(),
                isPathValid(path.sourceHolder(), path.targetHolder()));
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
