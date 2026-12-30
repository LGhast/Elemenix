package net.lghast.elemenix.common.system.menu.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.advancement.MineralizeTrigger;
import net.lghast.elemenix.common.system.recipe.MineralizingRecipe;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.register.system.ModRecipes;
import net.lghast.elemenix.register.system.ModStats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class MineralizingPageMenu extends ManualTransformerPageMenu {
    public static final int MINERAL_SLOT = 3;
    public static final int MEDIUM_SLOT = 4;
    public static final int SPECIAL_OUTPUT_SLOT = 5;

    private static final int SLOT_X_MINERAL = 26;
    private static final int SLOT_Y_MINERAL = 52;
    private static final int SLOT_X_MEDIUM = 134;
    private static final int SLOT_Y_MEDIUM = 52;
    private static final int SLOT_X_ORE = 81;
    private static final int SLOT_Y_ORE = 52;

    public MineralizingPageMenu(TransformerMenu menu, TransformerBlockEntity blockEntity) {
        super(menu, blockEntity);
    }

    @Override
    public void addSlots() {
        menu.addPageSlot(new Slot(blockEntity, MINERAL_SLOT, SLOT_X_MINERAL, SLOT_Y_MINERAL) {
            @Override
            public boolean isActive() {
                return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return isMineral(stack);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                menu.slotsChanged(blockEntity);
            }
        });

        menu.addPageSlot(new Slot(blockEntity, MEDIUM_SLOT, SLOT_X_MEDIUM, SLOT_Y_MEDIUM) {
            @Override
            public boolean isActive() {
                return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return isMedium(stack);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                menu.slotsChanged(blockEntity);
            }
        });

        menu.addPageSlot(new Slot(previewContainer, 0, SLOT_X_ORE, SLOT_Y_ORE) {
            @Override
            public boolean isActive() {
                return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                if (BaseResolver.isWarmingUp()) return false;

                MineralizingRecipe recipe = getCurrentMineralizingRecipe();
                if (recipe == null || !hasItem()) return false;

                return blockEntity.getInputB() >= recipe.getFlumixCost(blockEntity.getItem(MINERAL_SLOT));
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                MineralizingRecipe recipe = getCurrentMineralizingRecipe();
                if (recipe != null) {
                    consumeMineralizingCraft(recipe, player);
                }
                player.awardStat(ModStats.MINERALIZING_COUNT.get());
                if (player instanceof ServerPlayer serverPlayer) {
                    MineralizeTrigger.TRIGGER.get().trigger(serverPlayer);
                }
                refreshPreview();
                menu.broadcastChanges();
                super.onTake(player, stack);
            }
        });
    }

    public boolean isMineral(ItemStack stack) {
        return !stack.isEmpty() && matchesMineralizingIngredient(stack, true);
    }

    public boolean isMedium(ItemStack stack) {
        return !stack.isEmpty() && matchesMineralizingIngredient(stack, false);
    }

    @Nullable
    public MineralizingRecipe getCurrentMineralizingRecipe() {
        Level level = blockEntity.getLevel();
        if (level == null) return null;
        return MineralizingRecipe.findRecipe(level, blockEntity.getItem(MINERAL_SLOT), blockEntity.getItem(MEDIUM_SLOT));
    }

    private boolean matchesMineralizingIngredient(ItemStack stack, boolean checkMineral) {
        Level level = blockEntity.getLevel();
        if (level == null) return false;
        for (RecipeHolder<MineralizingRecipe> holder :
                level.getRecipeManager().getAllRecipesFor(ModRecipes.MINERALIZING.get())) {
            MineralizingRecipe recipe = holder.value();
            boolean matches = checkMineral
                    ? recipe.mineral().test(stack)
                    : recipe.medium().test(stack);
            if (matches) return true;
        }
        return false;
    }

    private void consumeMineralizingCraft(MineralizingRecipe recipe, Player player) {
        ItemStack mineral = blockEntity.getItem(MINERAL_SLOT);
        ItemStack medium = blockEntity.getItem(MEDIUM_SLOT);
        if (mineral.isEmpty() || medium.isEmpty()) return;

        Item mediumItem = medium.getItem();
        int flumixCost = recipe.getFlumixCost(mineral);
        mineral.shrink(1);
        medium.shrink(1);
        blockEntity.setItem(MINERAL_SLOT, mineral);
        blockEntity.setItem(MEDIUM_SLOT, medium);

        if (flumixCost > 0) {
            long flumix = blockEntity.getInputB();
            blockEntity.setInputB(Math.max(0L, flumix - flumixCost));
            blockEntity.setChanged();
        }

        Level level = blockEntity.getLevel();
        if (level != null) {
            Block block = Block.byItem(mediumItem);
            if (block != Blocks.AIR) {
                BlockState state = block.defaultBlockState();
                level.playSound(null, player.blockPosition(),
                        state.getSoundType(level, player.blockPosition(), player).getBreakSound(),
                        SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
    }

    private ItemStack quickMoveForMineralizing(Player player) {
        MineralizingRecipe recipe = getCurrentMineralizingRecipe();
        Slot result = menu.getSlot(SPECIAL_OUTPUT_SLOT);
        if (recipe == null || !result.hasItem() || !result.mayPickup(player)) return ItemStack.EMPTY;

        ItemStack crafted = result.getItem().copy();
        if (crafted.getCount() != 1) return ItemStack.EMPTY;

        ItemStack toMove = crafted.copy();
        int playerInvStart = menu.getPlayerInvStart();
        if (!menu.movePageStack(toMove, playerInvStart, playerInvStart + 36, false)) return ItemStack.EMPTY;
        if (!toMove.isEmpty()) return ItemStack.EMPTY;

        result.set(ItemStack.EMPTY);
        consumeMineralizingCraft(recipe, player);
        player.awardStat(ModStats.MINERALIZING_COUNT.get());

        if (player instanceof ServerPlayer serverPlayer) {
            MineralizeTrigger.TRIGGER.get().trigger(serverPlayer);
        }

        refreshPreview();
        menu.broadcastChanges();
        return crafted;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index == SPECIAL_OUTPUT_SLOT) {
            return quickMoveForMineralizing(player);
        }

        ItemStack originalStack = ItemStack.EMPTY;
        Slot slot = menu.getSlot(index);

        if (slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            originalStack = slotStack.copy();

            boolean moved = false;
            int playerInvStart = menu.getPlayerInvStart();

            if (index <= SPECIAL_OUTPUT_SLOT) {
                moved = menu.movePageStack(slotStack, playerInvStart, playerInvStart + 36, true);
            } else {
                Slot mineralSlot = menu.getSlot(MINERAL_SLOT);
                if (mineralSlot.mayPlace(slotStack) && !mineralSlot.hasItem()) {
                    moved = menu.movePageStack(slotStack, MINERAL_SLOT, MINERAL_SLOT + 1, false);
                }
                if (!moved) {
                    Slot mediumSlot = menu.getSlot(MEDIUM_SLOT);
                    if (mediumSlot.mayPlace(slotStack) && !mediumSlot.hasItem()) {
                        moved = menu.movePageStack(slotStack, MEDIUM_SLOT, MEDIUM_SLOT + 1, false);
                    }
                }

                if (!moved) {
                    if (index < playerInvStart + 27) {
                        moved = menu.movePageStack(slotStack, playerInvStart + 27, playerInvStart + 36, false);
                    } else {
                        moved = menu.movePageStack(slotStack, playerInvStart, playerInvStart + 27, false);
                    }
                }
            }

            if (!moved) {
                return ItemStack.EMPTY;
            }

            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotStack.getCount() == originalStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotStack);
        }

        return originalStack;
    }

    @Override
    protected ItemStack previewInputA() {
        return blockEntity.getItem(MINERAL_SLOT);
    }

    @Override
    protected ItemStack previewInputB() {
        return blockEntity.getItem(MEDIUM_SLOT);
    }

    @Override
    protected ItemStack computePreview() {
        MineralizingRecipe recipe = getCurrentMineralizingRecipe();
        return recipe != null ? recipe.result().copy() : ItemStack.EMPTY;
    }
}
