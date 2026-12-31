package net.lghast.elemenix.common.system.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.recipe.SoultractingRecipe;
import net.lghast.elemenix.config.CommonConfig;
import net.lghast.elemenix.register.content.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SoultractingState extends TransformerSpecialPageState {
    private int soultractTimer = 0;
    private int assemblyTimer = 0;

    @Override
    public void tick(Level level, BlockPos pos, BlockState state, TransformerBlockEntity blockEntity) {
        if (blockEntity.getTransformerBlock() == null) return;

        boolean timerAdvanced = false;

        soultractTimer++;
        if (soultractTimer >= Math.max(1, CommonConfig.TI_SOULTRACT_INTERVAL.get())) {
            soultractTimer = 0;
            timerAdvanced = true;
            trySoultract(level, blockEntity);
        }

        assemblyTimer++;
        if (assemblyTimer >= Math.max(1, CommonConfig.TI_SOUL_ASSEMBLY_INTERVAL.get())) {
            assemblyTimer = 0;
            timerAdvanced = true;
            if (blockEntity.isSoulAssemblyEnabled()) {
                tryAssemble(blockEntity);
            }
        }

        if (timerAdvanced) {
            blockEntity.setChangedWithoutSync();
        }
    }

    private void trySoultract(Level level, TransformerBlockEntity blockEntity) {
        ItemStack input = blockEntity.getItem(SoultractingPage.INPUT_SLOT);
        SoultractingRecipe recipe = SoultractingRecipe.findRecipe(level, input);
        if (recipe == null) return;

        long energixCost = 2L * recipe.soul();
        if (blockEntity.getInputB() < energixCost) return;
        if ((long) blockEntity.getSoul() + recipe.soul() > Integer.MAX_VALUE) return;

        ItemStack exuvia = recipe.exuvia();
        if (!exuvia.isEmpty() && !canInsertExuvia(blockEntity, exuvia)) return;

        input.shrink(recipe.inputCount());
        blockEntity.setInputB(blockEntity.getInputB() - energixCost);
        blockEntity.setSoul(blockEntity.getSoul() + recipe.soul());
        if (!exuvia.isEmpty()) {
            insertExuvia(blockEntity, exuvia);
        }
        blockEntity.setChanged();
    }

    private void tryAssemble(TransformerBlockEntity blockEntity) {
        int soulCost = Math.max(1, CommonConfig.TI_SOUL_ASSEMBLY_COST.get());
        if (blockEntity.getSoul() < soulCost) return;

        ItemStack output = blockEntity.getItem(SoultractingPage.OUTPUT_SLOT);
        if (!output.isEmpty() && (output.getItem() != ModItems.SOUL_WISP.get()
                || output.getCount() >= output.getMaxStackSize())) {
            return;
        }

        blockEntity.setSoul(blockEntity.getSoul() - soulCost);
        if (output.isEmpty()) {
            blockEntity.setItemWithoutSync(SoultractingPage.OUTPUT_SLOT, new ItemStack(ModItems.SOUL_WISP.get()));
        } else {
            output.grow(1);
        }
        blockEntity.setChanged();
    }

    private boolean canInsertExuvia(TransformerBlockEntity blockEntity, ItemStack exuvia) {
        int remaining = exuvia.getCount();
        for (int i = 0; i < SoultractingPage.EXUVIA_SLOT_COUNT && remaining > 0; i++) {
            ItemStack slotStack = blockEntity.getItem(SoultractingPage.EXUVIA_SLOT_FIRST + i);
            if (slotStack.isEmpty()) {
                remaining -= Math.min(remaining, exuvia.getMaxStackSize());
            } else if (ItemStack.isSameItemSameComponents(slotStack, exuvia)) {
                remaining -= Math.max(0, Math.min(remaining, slotStack.getMaxStackSize() - slotStack.getCount()));
            }
        }
        return remaining <= 0;
    }

    private void insertExuvia(TransformerBlockEntity blockEntity, ItemStack exuvia) {
        int remaining = exuvia.getCount();
        for (int i = 0; i < SoultractingPage.EXUVIA_SLOT_COUNT && remaining > 0; i++) {
            int slot = SoultractingPage.EXUVIA_SLOT_FIRST + i;
            ItemStack slotStack = blockEntity.getItem(slot);
            if (slotStack.isEmpty()) {
                ItemStack toInsert = exuvia.copy();
                int amount = Math.min(remaining, toInsert.getMaxStackSize());
                toInsert.setCount(amount);
                blockEntity.setItemWithoutSync(slot, toInsert);
                remaining -= amount;
            } else if (ItemStack.isSameItemSameComponents(slotStack, exuvia)) {
                int amount = Math.min(remaining, slotStack.getMaxStackSize() - slotStack.getCount());
                if (amount > 0) {
                    slotStack.grow(amount);
                    remaining -= amount;
                }
            }
        }
    }

    @Override
    public void onInactive(TransformerBlockEntity blockEntity) {
        soultractTimer = 0;
        assemblyTimer = 0;
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putInt("SoultractTimer", soultractTimer);
        tag.putInt("SoulAssemblyTimer", assemblyTimer);
    }

    @Override
    public void load(CompoundTag tag) {
        soultractTimer = tag.getInt("SoultractTimer");
        assemblyTimer = tag.getInt("SoulAssemblyTimer");
    }

    @Override
    public void writeUpdateTag(CompoundTag tag) {
        tag.putInt("SoultractTimer", soultractTimer);
        tag.putInt("SoulAssemblyTimer", assemblyTimer);
    }
}
