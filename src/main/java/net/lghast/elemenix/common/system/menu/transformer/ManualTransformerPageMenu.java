package net.lghast.elemenix.common.system.menu.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public abstract class ManualTransformerPageMenu extends TransformerPageMenu {
    protected final Container previewContainer = new SimpleContainer(1);
    private int cachedPreviewMode = Integer.MIN_VALUE;
    private ItemStack cachedPreviewA = ItemStack.EMPTY;
    private ItemStack cachedPreviewB = ItemStack.EMPTY;

    protected ManualTransformerPageMenu(TransformerMenu menu, TransformerBlockEntity blockEntity) {
        super(menu, blockEntity);
    }

    protected abstract ItemStack previewInputA();

    protected abstract ItemStack previewInputB();

    protected abstract ItemStack computePreview();

    @Override
    public boolean previewInputsChanged() {
        int mode = menu.getMode();
        ItemStack a = previewInputA();
        ItemStack b = previewInputB();
        boolean changed = mode != cachedPreviewMode
                || !ItemStack.matches(a, cachedPreviewA) || a.getCount() != cachedPreviewA.getCount()
                || !ItemStack.matches(b, cachedPreviewB) || b.getCount() != cachedPreviewB.getCount();
        if (!changed) {
            return false;
        }
        cachedPreviewMode = mode;
        cachedPreviewA = a.copy();
        cachedPreviewB = b.copy();
        return true;
    }

    @Override
    public void refreshPreview() {
        previewInputsChanged();
        ItemStack preview = menu.getMode() == TransformerBlockEntity.MODE_SPECIAL
                ? computePreview()
                : ItemStack.EMPTY;
        previewContainer.setItem(0, preview);
    }
}
