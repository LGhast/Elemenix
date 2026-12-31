package net.lghast.elemenix.common.system.menu.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.menu.HintSlot;
import net.lghast.elemenix.common.system.transformer.SoultractingPage;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SoultractingPageMenu extends TransformerPageMenu {
    private static final int SLOT_Y = 28;
    private static final int INPUT_SLOT_X = 25;
    private static final int WISP_SLOT_X = 72;
    private static final int EXUVIA_FIRST_X = 100;

    public SoultractingPageMenu(TransformerMenu menu, TransformerBlockEntity blockEntity) {
        super(menu, blockEntity);
    }

    @Override
    public void addSlots() {
        menu.addPageSlot(new HintSlot(blockEntity, SoultractingPage.INPUT_SLOT, INPUT_SLOT_X, SLOT_Y,
                Component.translatable("gui.elemenix.transformer.soultracting_input_hint")) {
            @Override
            public boolean isActive() {
                return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return blockEntity.canPlaceItem(SoultractingPage.INPUT_SLOT, stack);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                menu.slotsChanged(blockEntity);
            }
        });

        menu.addPageSlot(new Slot(blockEntity, SoultractingPage.OUTPUT_SLOT, WISP_SLOT_X, SLOT_Y) {
            @Override
            public boolean isActive() {
                return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        for (int i = 0; i < SoultractingPage.EXUVIA_SLOT_COUNT; i++) {
            menu.addPageSlot(new HintSlot(blockEntity, SoultractingPage.EXUVIA_SLOT_FIRST + i,
                    EXUVIA_FIRST_X + i * 18, SLOT_Y,
                    Component.translatable("gui.elemenix.transformer.soultracting_exuvia_hint")) {
                @Override
                public boolean isActive() {
                    return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack originalStack = ItemStack.EMPTY;
        Slot slot = menu.getSlot(index);

        if (!slot.hasItem()) {
            return originalStack;
        }

        ItemStack slotStack = slot.getItem();
        originalStack = slotStack.copy();

        boolean moved;
        int playerInvStart = menu.getPlayerInvStart();
        if (index == SoultractingPage.INPUT_SLOT || SoultractingPage.isOutputSlot(index)) {
            moved = menu.movePageStack(slotStack, playerInvStart, playerInvStart + 36, true);
        } else {
            Slot inputSlot = menu.getSlot(SoultractingPage.INPUT_SLOT);
            if (inputSlot.mayPlace(slotStack) && !inputSlot.hasItem()) {
                moved = menu.movePageStack(slotStack, SoultractingPage.INPUT_SLOT, SoultractingPage.INPUT_SLOT + 1, false);
            } else {
                moved = index < playerInvStart + 27
                        ? menu.movePageStack(slotStack, playerInvStart + 27, playerInvStart + 36, false)
                        : menu.movePageStack(slotStack, playerInvStart, playerInvStart + 27, false);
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
        return originalStack;
    }
}
