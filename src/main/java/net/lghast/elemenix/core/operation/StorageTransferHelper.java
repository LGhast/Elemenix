package net.lghast.elemenix.core.operation;

import net.lghast.elemenix.common.content.blockentity.InfuserBlockEntity;
import net.lghast.elemenix.common.content.item.StorageItem;
import net.lghast.elemenix.common.system.datacomponent.ElemenicStorage;
import net.lghast.elemenix.common.system.datacomponent.RemoteStorageBinding;
import net.lghast.elemenix.core.data.LongContainerData;
import net.lghast.elemenix.common.system.transfer.ReceptacleHelper;
import net.lghast.elemenix.register.system.ModDataComponents;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Optional;

public final class StorageTransferHelper {
    private StorageTransferHelper() {}

    public static boolean transferIntoStorage(long[] sourceElemenix, LongContainerData storage) {
        boolean anyTransferred = false;
        for (int i = 0; i < 6; i++) {
            long amount = sourceElemenix[i];
            if (amount <= 0) continue;
            long current = storage.getLong(i);
            long maxTransfer = Long.MAX_VALUE - current;
            if (maxTransfer <= 0) continue;
            long transferAmount = Math.min(amount, maxTransfer);
            storage.setLong(i, current + transferAmount);
            sourceElemenix[i] -= transferAmount;
            anyTransferred = true;
        }
        return anyTransferred;
    }

    public static boolean transferFromReceptacle(ItemStack receptacleStack, ElemenicStorage storageData,
                                                LongContainerData storage) {
        long[] elemenix = storageData.elemenix().clone();
        int count = Math.max(1, receptacleStack.getCount());
        for (int i = 0; i < 6; i++) {
            elemenix[i] = ReceptacleHelper.multiplySaturated(elemenix[i], count);
        }
        if (!transferIntoStorage(elemenix, storage)) {
            return false;
        }
        for (int i = 0; i < 6; i++) {
            elemenix[i] /= count;
        }
        ReceptacleHelper.setStored(receptacleStack, elemenix);
        return true;
    }

    public static long deductFromRemote(ItemStack remoteStack, int index, long amount, Player player) {
        if (amount <= 0) return 0L;
        RemoteStorageBinding binding = remoteStack.get(ModDataComponents.REMOTE_STORAGE_BINDING.get());
        if (binding == null || !binding.isBound() || !(player.level() instanceof ServerLevel serverLevel)) {
            return 0L;
        }

        Optional<GlobalPos> globalPosOptional = binding.boundPos();
        if (globalPosOptional.isEmpty()) {
            return 0L;
        }

        GlobalPos globalPos = globalPosOptional.get();
        if (serverLevel.dimension() != globalPos.dimension()) {
            return 0L;
        }

        BlockEntity blockEntity = serverLevel.getBlockEntity(globalPos.pos());
        if (!(blockEntity instanceof InfuserBlockEntity infuser)) {
            return 0L;
        }

        ItemStack storageStack = infuser.getItem(0);
        if (!(storageStack.getItem() instanceof StorageItem)) {
            return 0L;
        }

        ElemenicStorage currentStorage = StorageItem.getOrCreateData(storageStack);
        long[] newElemenix = currentStorage.elemenix().clone();
        long deducted = Math.min(amount, newElemenix[index]);
        if (deducted <= 0) {
            return 0L;
        }

        newElemenix[index] -= deducted;
        storageStack.set(ModDataComponents.ELEMENIC_STORAGE.get(), new ElemenicStorage(newElemenix));
        infuser.setChanged();
        return deducted;
    }
}
