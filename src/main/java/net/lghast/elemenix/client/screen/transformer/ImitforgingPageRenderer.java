package net.lghast.elemenix.client.screen.transformer;

import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.client.render.ScaledText;
import net.lghast.elemenix.client.screen.TransformerScreen;
import net.lghast.elemenix.common.system.menu.transformer.ImitforgingPageMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.Elemenix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class ImitforgingPageRenderer implements TransformerPageRenderer {
    private static final int ELEMENIX_VALUE_X = 62;
    private static final int ELEMENIX_VALUE_Y = 21;
    private static final int IMITFORGING_ERROR_Y = 34;
    private static final int IMITFORGING_ERROR_MAX_WIDTH = 176 - 16;

    @Override
    public void renderBackground(GuiGraphics graphics, TransformerScreen screen, TransformerMenu menu, int x, int y) {
        ImitforgingPageMenu pageMenu = (ImitforgingPageMenu) menu.getSpecialPageMenu();
        if(pageMenu == null) return;

        Font font = Minecraft.getInstance().font;
        String valueText = ModUtils.formatNumber(menu.getInputB());
        graphics.drawString(font, valueText, x + ELEMENIX_VALUE_X, y + ELEMENIX_VALUE_Y,
                Elemenix.ENERGIX.getColor(), false);

        int cost = pageMenu.getImitforgingCost();
        if (cost > 0) {
            String previewText = ModUtils.formatNumber(cost, "-%s");
            graphics.drawString(font, previewText,
                    x + ELEMENIX_VALUE_X + font.width(valueText) + 4,
                    y + ELEMENIX_VALUE_Y, Palette.WARN, false);
        }

        Component error = pageMenu.getImitforgingError();
        if (error != null) {
            drawFitCenteredLabel(graphics, font, error, x + 176 / 2, y + IMITFORGING_ERROR_Y);
        }
    }

    @Override
    public boolean showsInventoryLabel() {
        return true;
    }

    private void drawFitCenteredLabel(GuiGraphics graphics, Font font, Component label, int centerX, int textY) {
        String text = label.getString();
        ScaledText.Fit fit = ScaledText.Fit.of(font, text, IMITFORGING_ERROR_MAX_WIDTH, 0);
        ScaledText.renderCentered(graphics, font, fit, centerX, textY, Palette.WARN, false);
    }
}
