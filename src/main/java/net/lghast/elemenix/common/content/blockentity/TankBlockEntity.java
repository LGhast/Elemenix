package net.lghast.elemenix.common.content.blockentity;

import net.lghast.elemenix.register.content.ModBlockEntities;
import net.lghast.elemenix.common.system.transfer.ElemenixHolder;
import net.lghast.elemenix.common.system.menu.LongContainerData;
import net.lghast.elemenix.core.Elemenix;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class TankBlockEntity extends BlockEntity implements ElemenixHolder {
    private static final String TAG_STORAGE = "ElemenixStorage";

    private final LongContainerData storage = new LongContainerData(6);

    public TankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TANK.get(), pos, state);
    }

    @Override
    public long getStored(Elemenix elemenix) {
        return storage.getLong(elemenix.getIndex());
    }

    @Override
    public boolean canExtract(Elemenix type) {
        return true;
    }

    @Override
    public boolean canReceive(Elemenix type) {
        return level == null || !level.hasNeighborSignal(worldPosition);
    }

    @Override
    public boolean hasRoom(Elemenix type) {
        return storage.getLong(type.getIndex()) < Long.MAX_VALUE;
    }

    @Override
    public void extract(Elemenix type, long amount) {
        deductElemenix(type, amount);
    }

    @Override
    public long receive(Elemenix type, long amount) {
        if (level != null && level.hasNeighborSignal(worldPosition)) return 0L;
        return addElemenix(type, amount);
    }

    public LongContainerData getDataAccess() {
        return storage;
    }

    public long[] getStoredAmounts() {
        return storage.getData();
    }

    public boolean isEmpty() {
        for (long value : storage.getData()) {
            if (value != 0L) {
                return false;
            }
        }
        return true;
    }

    private boolean skipDrop = false;

    public void setSkipDrop(boolean skipDrop) {
        this.skipDrop = skipDrop;
    }

    public boolean shouldSkipDrop() {
        return skipDrop;
    }

    public long addElemenix(Elemenix elemenix, long amount) {
        if (amount <= 0) return 0L;
        int index = elemenix.getIndex();
        if (index < 0 || index >= 6) return 0L;
        long current = storage.getLong(index);
        long accepted = Math.min(amount, Long.MAX_VALUE - current);
        if (accepted <= 0) return 0L;
        storage.setLong(index, current + accepted);
        setChanged();
        return accepted;
    }

    public void deductElemenix(Elemenix elemenix, long amount) {
        if (amount <= 0) return;
        int index = elemenix.getIndex();
        if (index >= 0 && index < 6) {
            long current = storage.getLong(index);
            storage.setLong(index, Math.max(current - amount, 0L));
            setChanged();
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        if (tag.contains(TAG_STORAGE, CompoundTag.TAG_LONG_ARRAY)) {
            long[] stored = tag.getLongArray(TAG_STORAGE);
            for (int i = 0; i < Math.min(stored.length, 6); i++) {
                storage.setLong(i, stored[i]);
            }
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putLongArray(TAG_STORAGE, storage.getData());
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putLongArray(TAG_STORAGE, storage.getData());
    }
}
