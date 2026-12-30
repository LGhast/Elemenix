package net.lghast.elemenix.common.system.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.menu.transformer.MineralizingPageMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerPageMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class MineralizingPage extends TransformerSpecialPage {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("elemenix", "mineralizing");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("mode.elemenix.transformer.mineralize");
    }

    @Override
    public ResourceLocation getBackgroundTexture() {
        return ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/geological_simulator_mineralizing.png");
    }

    @Override
    public TransformerPageMenu createMenuHandler(TransformerMenu menu, TransformerBlockEntity blockEntity) {
        return new MineralizingPageMenu(menu, blockEntity);
    }
}
