package net.lghast.elemenix.common.system.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.menu.transformer.GerminatingPageMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerPageMenu;
import net.lghast.elemenix.config.CommonConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GerminatingPage extends TransformerSpecialPage {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("elemenix", "germinating");
    public static final int TEMPLATE_SLOT = 3;
    public static final int PRODUCT_SLOT_FIRST = 4;
    public static final int PRODUCT_SLOT_COUNT = 6;

    private static final int[] PRODUCT_SLOTS = createProductSlots();

    private static int[] createProductSlots() {
        int[] products = new int[PRODUCT_SLOT_COUNT];
        for (int i = 0; i < PRODUCT_SLOT_COUNT; i++) {
            products[i] = PRODUCT_SLOT_FIRST + i;
        }
        return products;
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("mode.elemenix.transformer.germinate");
    }

    @Override
    public ResourceLocation getBackgroundTexture() {
        return ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/germinal_accelerator_germinating.png");
    }

    @Override
    public void onActivated(TransformerBlockEntity blockEntity) {
        blockEntity.setTransformEnabled(false);
        blockEntity.setEnrichEnabled(false);
    }

    @Override
    public Component getWorkName() {
        return Component.translatable("status.elemenix.work.germinate");
    }

    @Override
    public int[] getSpecialOutputSlots() {
        return PRODUCT_SLOTS;
    }

    @Override
    public boolean canTakeFromSpecialSlot(int slot) {
        return slot >= PRODUCT_SLOT_FIRST && slot < PRODUCT_SLOT_FIRST + PRODUCT_SLOT_COUNT;
    }

    @Override
    public TransformerSpecialPageState createState() {
        return new GerminatingState(this);
    }

    @Override
    public TransformerPageMenu createMenuHandler(TransformerMenu menu, TransformerBlockEntity blockEntity) {
        return new GerminatingPageMenu(menu, blockEntity, this);
    }

    public int getGerminationInterval() {
        return Math.max(1, CommonConfig.GA_GERMINATION_INTERVAL.get());
    }
}
