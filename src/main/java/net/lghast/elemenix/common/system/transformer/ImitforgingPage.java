package net.lghast.elemenix.common.system.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.menu.transformer.ImitforgingPageMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerPageMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class ImitforgingPage extends TransformerSpecialPage {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("elemenix", "imitforging");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("mode.elemenix.transformer.imitforge");
    }

    @Override
    public ResourceLocation getBackgroundTexture() {
        return ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/metallurgical_activator_imitforging.png");
    }

    @Override
    public TransformerPageMenu createMenuHandler(TransformerMenu menu, TransformerBlockEntity blockEntity) {
        return new ImitforgingPageMenu(menu, blockEntity);
    }
}
