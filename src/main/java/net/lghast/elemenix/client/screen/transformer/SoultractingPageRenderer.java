package net.lghast.elemenix.client.screen.transformer;

import net.lghast.elemenix.client.screen.TransformerScreen;
import net.lghast.elemenix.common.system.menu.transformer.SoultractingPageMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.core.Elemenix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class SoultractingPageRenderer implements TransformerPageRenderer {
    private static final int ENERGIX_VALUE_X = 63;
    private static final int ENERGIX_VALUE_Y = 54;
    private static final int SOUL_VALUE_X = 63;
    private static final int SOUL_VALUE_Y = 64;

    @Override
    public void renderBackground(GuiGraphics graphics, TransformerScreen screen, TransformerMenu menu, int x, int y) {
        if (!(menu.getSpecialPageMenu() instanceof SoultractingPageMenu)) return;

        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, ModUtils.formatNumber(menu.getInputB()), x + ENERGIX_VALUE_X, y + ENERGIX_VALUE_Y,
                Elemenix.ENERGIX.getColor(), false);
        graphics.drawString(font, ModUtils.formatNumber(menu.getSoul()), x + SOUL_VALUE_X, y + SOUL_VALUE_Y,
                Palette.SOUL, false);
    }

    @Override
    public boolean showsInventoryLabel() {
        return true;
    }
}
