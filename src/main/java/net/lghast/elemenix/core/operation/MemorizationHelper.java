package net.lghast.elemenix.core.operation;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.content.item.MemorizerItem;
import net.lghast.elemenix.common.content.item.WitchcraftMemorizerItem;
import net.lghast.elemenix.common.system.datacomponent.ItemMemories;
import net.lghast.elemenix.common.system.datacomponent.PotionMemories;
import net.lghast.elemenix.compat.ftbquests.util.TaskHelper;
import net.lghast.elemenix.config.CommonConfig;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.system.ModDataComponents;
import net.lghast.elemenix.register.system.ModStats;
import net.lghast.elemenix.register.system.ModTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.ArrayList;
import java.util.List;

public final class MemorizationHelper {
    private MemorizationHelper() {}

    public static boolean isMemorizingForbidden(Player player) {
        return !CommonConfig.ALLOW_NON_CREATIVE_RECORDING.get() && !player.getAbilities().instabuild;
    }

    public static boolean canMemorize(ItemStack inputStack, ItemStack memorizerStack, boolean potion, Player player) {
        return potion
                ? canMemorizePotion(inputStack, memorizerStack, player)
                : canMemorizeItem(inputStack, memorizerStack, player);
    }

    public static boolean canMemorizeItem(ItemStack inputStack, ItemStack memorizerStack, Player player) {
        if (inputStack.isEmpty() || inputStack.is(ModTags.UNMEMORIZABLE)) {
            return false;
        }
        if (inputStack.is(ModTags.POTIONLIKE)) {
            return false;
        }
        if (!memorizerStack.is(ModItems.ELEMENIC_MEMORIZER)) {
            return false;
        }
        if (isMemorizingForbidden(player)) {
            return false;
        }

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(inputStack.getItem());
        List<ResourceLocation> memories = MemorizerItem.getOrCreateMemories(memorizerStack).memories();
        return !MemorizerItem.isReadonly(memorizerStack)
                && MemorizerItem.hasRoom(memorizerStack)
                && !memories.contains(itemId);
    }

    public static boolean canMemorizePotion(ItemStack inputStack, ItemStack memorizerStack, Player player) {
        if (inputStack.isEmpty()) return false;
        if (!memorizerStack.is(ModItems.WITCHCRAFT_MEMORIZER)) return false;
        if (!inputStack.is(ModTags.POTIONLIKE)) return false;
        if (isMemorizingForbidden(player)) {
            return false;
        }

        PotionContents contents = inputStack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) return false;

        ResourceLocation potionId = PotionStackHelper.getPotionId(contents);
        if (potionId == null) return false;

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(inputStack.getItem());
        List<PotionMemories.Entry> entries = WitchcraftMemorizerItem.getOrCreateMemories(memorizerStack).entries();
        return !WitchcraftMemorizerItem.isReadonly(memorizerStack)
                && WitchcraftMemorizerItem.hasRoom(memorizerStack)
                && !entries.contains(new PotionMemories.Entry(itemId, potionId));
    }

    public static boolean memorize(ItemStack inputStack, ItemStack memorizerStack, boolean potion, Player player) {
        if (!canMemorize(inputStack, memorizerStack, potion, player)) {
            return false;
        }

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(inputStack.getItem());
        if (potion) {
            ResourceLocation potionId = PotionStackHelper.getPotionId(inputStack.get(DataComponents.POTION_CONTENTS));
            if (potionId == null) return false;
            PotionMemories current = WitchcraftMemorizerItem.getOrCreateMemories(memorizerStack);
            List<PotionMemories.Entry> newEntries = new ArrayList<>(current.entries());
            newEntries.add(new PotionMemories.Entry(itemId, potionId));
            memorizerStack.set(ModDataComponents.POTION_MEMORIES.get(), current.withEntries(newEntries));
        } else {
            ItemMemories current = MemorizerItem.getOrCreateMemories(memorizerStack);
            List<ResourceLocation> newMemories = new ArrayList<>(current.memories());
            newMemories.add(itemId);
            memorizerStack.set(ModDataComponents.ITEM_MEMORIES.get(), current.withMemories(newMemories));
        }

        player.awardStat(ModStats.MEMORIZER_RECORDS_ADDED.get());
        if (Elemenics.isFtbQuestsLoaded() && player instanceof ServerPlayer serverPlayer) {
            TaskHelper.handleMemorizeProgress(serverPlayer, inputStack.copy());
        }
        return true;
    }

}
