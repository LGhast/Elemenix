package net.lghast.elemenix.common.system.menu.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.advancement.GerminateTrigger;
import net.lghast.elemenix.common.system.menu.HintSlot;
import net.lghast.elemenix.common.system.recipe.GerminatingRecipe;
import net.lghast.elemenix.common.system.transformer.GerminatingPage;
import net.lghast.elemenix.common.system.transformer.GerminatingState;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.register.system.ModRecipes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class GerminatingPageMenu extends TransformerPageMenu {
    private static final int SLOT_X_TEMPLATE = 46;
    private static final int SLOT_Y_TEMPLATE = 30;
    private static final int SLOT_Y_PRODUCT = 60;

    private final GerminatingPage page;
    private final GerminatingState state;

    public GerminatingPageMenu(TransformerMenu menu, TransformerBlockEntity blockEntity, GerminatingPage page) {
        super(menu, blockEntity);
        this.page = page;
        this.state = (GerminatingState) blockEntity.getPageState();
    }

    @Override
    public void addSlots() {
        menu.addPageSlot(new HintSlot(blockEntity, GerminatingPage.TEMPLATE_SLOT, SLOT_X_TEMPLATE, SLOT_Y_TEMPLATE,
                Component.translatable("gui.elemenix.germinating.template")) {
            @Override
            public boolean isActive() {
                return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return isGerminatingTemplate(stack);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                menu.slotsChanged(blockEntity);
            }
        });

        for (int i = 0; i < GerminatingPage.PRODUCT_SLOT_COUNT; i++) {
            menu.addPageSlot(new Slot(blockEntity, GerminatingPage.PRODUCT_SLOT_FIRST + i, 49 + i * 18, SLOT_Y_PRODUCT) {
                @Override
                public boolean isActive() {
                    return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public void onTake(Player player, ItemStack stack) {
                    if (player instanceof ServerPlayer serverPlayer) {
                        GerminateTrigger.TRIGGER.get().trigger(serverPlayer);
                    }
                    super.onTake(player, stack);
                }
            });
        }
    }

    public boolean isGerminatingTemplate(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Level level = blockEntity.getLevel();
        if (level == null) return false;
        for (RecipeHolder<GerminatingRecipe> holder :
                level.getRecipeManager().getAllRecipesFor(ModRecipes.GERMINATING.get())) {
            if (holder.value().template().test(stack)) return true;
        }
        return false;
    }

    @Nullable
    public int[] getCost() {
        if (BaseResolver.isWarmingUp()) return null;
        return state.getCost(blockEntity);
    }

    public int getGerminationInterval() {
        return page.getGerminationInterval();
    }

    @Override
    public int getProgress() {
        return state.getProgress();
    }

    @Override
    public void setProgress(int value) {
        state.setProgress(value);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack originalStack = ItemStack.EMPTY;
        Slot slot = menu.getSlot(index);

        if (slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            originalStack = slotStack.copy();

            boolean moved;
            if (index >= GerminatingPage.TEMPLATE_SLOT && index < menu.getPlayerInvStart()) {
                moved = menu.movePageStack(slotStack, menu.getPlayerInvStart(), menu.getPlayerInvStart() + 36, true);
                if (moved && slotStack.isEmpty() && index > GerminatingPage.TEMPLATE_SLOT && player instanceof ServerPlayer serverPlayer) {
                    GerminateTrigger.TRIGGER.get().trigger(serverPlayer);
                }
            } else {
                Slot template = menu.getSlot(GerminatingPage.TEMPLATE_SLOT);
                if (template.mayPlace(slotStack) && !template.hasItem()) {
                    moved = menu.movePageStack(slotStack, GerminatingPage.TEMPLATE_SLOT, GerminatingPage.TEMPLATE_SLOT + 1, false);
                } else {
                    moved = index < menu.getPlayerInvStart() + 27
                            ? menu.movePageStack(slotStack, menu.getPlayerInvStart() + 27, menu.getPlayerInvStart() + 36, false)
                            : menu.movePageStack(slotStack, menu.getPlayerInvStart(), menu.getPlayerInvStart() + 27, false);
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
}
