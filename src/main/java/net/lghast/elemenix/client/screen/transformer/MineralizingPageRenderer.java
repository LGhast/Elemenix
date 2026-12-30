package net.lghast.elemenix.client.screen.transformer;

import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.client.screen.TransformerScreen;
import net.lghast.elemenix.common.system.menu.transformer.MineralizingPageMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.system.recipe.MineralizingRecipe;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.Elemenix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class MineralizingPageRenderer implements TransformerPageRenderer {
    private static final int ELEMENIX_VALUE_X = 62;
    private static final int ELEMENIX_VALUE_Y = 21;
    private static final int MINERAL_LABEL_X = 26;
    private static final int MEDIUM_LABEL_X = 134;
    private static final int MINERALIZING_LABEL_Y = 36;

    @Override
    public void renderBackground(GuiGraphics graphics, TransformerScreen screen, TransformerMenu menu, int x, int y) {
        MineralizingPageMenu pageMenu = (MineralizingPageMenu) menu.getSpecialPageMenu();
        if(pageMenu == null) return;

        Font font = Minecraft.getInstance().font;
        String valueText = ModUtils.formatNumber(menu.getInputB());
        graphics.drawString(font, valueText, x + ELEMENIX_VALUE_X, y + ELEMENIX_VALUE_Y,
                Elemenix.FLUMIX.getColor(), false);

        MineralizingRecipe recipe = pageMenu.getCurrentMineralizingRecipe();
        if (recipe != null) {
            ItemStack mineral = menu.getBlockEntity().getItem(MineralizingPageMenu.MINERAL_SLOT);
            ItemStack medium = menu.getBlockEntity().getItem(MineralizingPageMenu.MEDIUM_SLOT);
            int cost = recipe.getFlumixCost(mineral);
            if (cost > 0) {
                int possibleCrafts = Math.min(mineral.getCount(), medium.getCount());
                long totalCost = (long) cost * possibleCrafts;
                if (totalCost > 0) {
                    String previewText = ModUtils.formatNumber(totalCost, "-%s");
                    graphics.drawString(font, previewText,
                            x + ELEMENIX_VALUE_X + font.width(valueText) + 4,
                            y + ELEMENIX_VALUE_Y, Palette.WARN, false);
                }
            }
        }

        drawCenteredLabel(graphics, font,
                Component.translatable("gui.elemenix.mineralizing.mineral"),
                x + MINERAL_LABEL_X + 8, y + MINERALIZING_LABEL_Y);
        drawCenteredLabel(graphics, font,
                Component.translatable("gui.elemenix.mineralizing.medium"),
                x + MEDIUM_LABEL_X + 8, y + MINERALIZING_LABEL_Y);
    }

    @Override
    public boolean showsInventoryLabel() {
        return true;
    }

    private void drawCenteredLabel(GuiGraphics graphics, Font font, Component label, int centerX, int textY) {
        String text = label.getString();
        int textWidth = font.width(text);
        graphics.drawString(font, text, centerX - textWidth / 2, textY, Palette.TEXT_COMMON, false);
    }
}
