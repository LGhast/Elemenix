package net.lghast.elemenix.client.screen.transformer;

import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.client.screen.TransformerScreen;
import net.lghast.elemenix.common.system.menu.transformer.GerminatingPageMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.Elemenix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import javax.annotation.Nullable;

public class GerminatingPageRenderer implements TransformerPageRenderer {
    private static final int GERM_FLUMIX_X = 90;
    private static final int GERM_FLUMIX_Y = 29;
    private static final int GERM_TERRIX_X = 90;
    private static final int GERM_TERRIX_Y = 39;
    private static final int PROGRESS_X1 = 49;
    private static final int PROGRESS_X2 = 155;
    private static final int PROGRESS_Y = 56;

    @Override
    public void renderBackground(GuiGraphics graphics, TransformerScreen screen, TransformerMenu menu, int x, int y) {
        GerminatingPageMenu pageMenu = (GerminatingPageMenu) menu.getSpecialPageMenu();
        if(pageMenu == null) return;

        Font font = Minecraft.getInstance().font;
        int[] cost = pageMenu.getCost();
        renderGerminatingElemenix(graphics, font, x + GERM_FLUMIX_X, y + GERM_FLUMIX_Y, menu.getInputB(), cost, 1, Elemenix.FLUMIX);
        renderGerminatingElemenix(graphics, font, x + GERM_TERRIX_X, y + GERM_TERRIX_Y, menu.getInputA(), cost, 0, Elemenix.TERRIX);

        int organixColor = Elemenix.ORGANIX.getColor();
        graphics.fill(x + PROGRESS_X1, y + PROGRESS_Y, x + PROGRESS_X2, y + PROGRESS_Y + 3,
                Palette.darken(organixColor, 0.35f));
        int progress = pageMenu.getProgress();
        if (progress > 0) {
            int interval = pageMenu.getGerminationInterval();
            int width = (int) Math.min(PROGRESS_X2 - PROGRESS_X1,
                    1 + (long) (PROGRESS_X2 - PROGRESS_X1) * progress / Math.max(1, interval));
            graphics.fill(x + PROGRESS_X1, y + PROGRESS_Y, x + PROGRESS_X1 + width, y + PROGRESS_Y + 3,
                    organixColor);
        }
    }

    private void renderGerminatingElemenix(GuiGraphics graphics, Font font, int textX, int textY,
                                           long reserve, @Nullable int[] cost, int costIndex, Elemenix elemenix) {
        String valueText = ModUtils.formatNumber(reserve);
        graphics.drawString(font, valueText, textX, textY, elemenix.getColor(), false);
        if (cost == null || costIndex < 0 || costIndex >= cost.length) {
            return;
        }
        int deduction = cost[costIndex];
        if (deduction > 0) {
            String preview = ModUtils.formatNumber(deduction, "-%s");
            graphics.drawString(font, preview, textX + font.width(valueText) + 4, textY, Palette.WARN, false);
        }
    }
}
