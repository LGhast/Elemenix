package net.lghast.elemenix.core.operation;

import net.lghast.elemenix.core.data.LongContainerData;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.core.Elemenix;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class ReconstructionHelper {
    private ReconstructionHelper() {}

    public static int maxCraftable(Constituents required, LongContainerData storage, int limit) {
        if (required == null || required.isUnanalysable() || limit <= 0) {
            return 0;
        }

        int max = limit;
        for (Elemenix type : Elemenix.values()) {
            long req = required.get(type);
            if (req <= 0) continue;

            long available = Math.max(0L, storage.getLong(type.getIndex()));
            max = (int) Math.min(max, available / req);
        }

        return max;
    }

    public static boolean isUnaffordable(Constituents required, LongContainerData storage) {
        return maxCraftable(required, storage, 1) <= 0;
    }

    public static void consume(Constituents required, LongContainerData storage, int amount) {
        if (required == null || amount <= 0) {
            return;
        }

        for (Elemenix type : Elemenix.values()) {
            long req = required.get(type);
            if (req <= 0) continue;

            long remaining = storage.getLong(type.getIndex()) - req * amount;
            storage.setLong(type.getIndex(), Math.max(0L, remaining));
        }
    }

    public static boolean conflictsWithCarried(ItemStack carried, ItemStack result) {
        return !carried.isEmpty() && !ItemStack.isSameItemSameComponents(carried, result);
    }

    public static int clampToCarriedRoom(ItemStack carried, int maxStackSize, int amount) {
        if (carried.isEmpty()) {
            return amount;
        }

        int room = maxStackSize - carried.getCount();
        if (room <= 0) {
            return 0;
        }
        return Math.min(amount, room);
    }

    @Nullable
    public static ReconstructionResult reconstruct(ItemStack resultStack, LongContainerData storage,
                                                   ItemStack carried, boolean shiftClick) {
        if (resultStack.isEmpty() || BaseResolver.isUnreconstructable(resultStack)) {
            return null;
        }
        if (conflictsWithCarried(carried, resultStack)) {
            return null;
        }

        Constituents required = BaseResolver.getPremiumAppliedConstituents(resultStack);
        if (required.isUnanalysable()) {
            return null;
        }

        int maxStackSize = resultStack.getMaxStackSize();
        int maxAmount = shiftClick ? maxStackSize : 1;
        maxAmount = maxCraftable(required, storage, maxAmount);
        maxAmount = clampToCarriedRoom(carried, maxStackSize, maxAmount);
        if (maxAmount <= 0) {
            return null;
        }

        consume(required, storage, maxAmount);
        resultStack.setCount(maxAmount);
        boolean setsCarried = carried.isEmpty();
        if (!setsCarried) {
            carried.grow(maxAmount);
        }
        return new ReconstructionResult(resultStack, maxAmount, setsCarried);
    }

    public record ReconstructionResult(ItemStack stack, int amount, boolean setsCarried) {
    }
}
