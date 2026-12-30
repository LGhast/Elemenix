package net.lghast.elemenix.client.screen.transformer;

import net.lghast.elemenix.client.screen.TransformerScreen;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.minecraft.client.gui.GuiGraphics;

public interface TransformerPageRenderer {
    void renderBackground(GuiGraphics graphics, TransformerScreen screen, TransformerMenu menu, int x, int y);

    default boolean showsInventoryLabel() {
        return false;
    }
}
