package net.lghast.elemenix.core.operation;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.core.data.LongContainerData;
import net.lghast.elemenix.compat.ftbquests.util.TaskHelper;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.core.Elemenix;
import net.lghast.elemenix.register.system.ModStats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class DeconstructionHelper {
    private DeconstructionHelper() {}

    public static void addConstituents(Constituents constituents, int count, LongContainerData storage) {
        for (Elemenix type : Elemenix.values()) {
            long amount = constituents.get(type) * count;
            if (amount > 0) {
                long current = storage.getLong(type.getIndex());
                storage.setLong(type.getIndex(), current + amount);
            }
        }
    }

    public static void awardDeconstruction(Player player, ItemStack matchedStack, int count) {
        player.awardStat(ModStats.DECONSTRUCTED_ITEMS.get(), count);
        if (Elemenics.isFtbQuestsLoaded() && player instanceof ServerPlayer serverPlayer) {
            TaskHelper.handleDeconstructProgress(serverPlayer, matchedStack.copy(), count);
        }
    }
}
