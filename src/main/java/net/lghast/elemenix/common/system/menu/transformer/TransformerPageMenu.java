package net.lghast.elemenix.common.system.menu.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public abstract class TransformerPageMenu {
    protected final TransformerMenu menu;
    protected final TransformerBlockEntity blockEntity;

    protected TransformerPageMenu(TransformerMenu menu, TransformerBlockEntity blockEntity) {
        this.menu = menu;
        this.blockEntity = blockEntity;
    }

    public void addSlots() {
    }

    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    public boolean previewInputsChanged() {
        return false;
    }

    public void refreshPreview() {
    }

    public int getProgress() {
        return 0;
    }

    public void setProgress(int value) {
    }
}
