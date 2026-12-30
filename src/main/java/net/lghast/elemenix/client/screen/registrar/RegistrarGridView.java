package net.lghast.elemenix.client.screen.registrar;

import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.client.render.ItemIconRenderer;
import net.lghast.elemenix.client.render.ScaledText;
import net.lghast.elemenix.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class RegistrarGridView {
    private static final ResourceLocation QUESTION_MARK_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/question_mark.png");
    private static final ResourceLocation ITEM_BACKGROUND_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/item_background.png");

    private final RegistrarEntryModel model;

    public RegistrarGridView(RegistrarEntryModel model) {
        this.model = model;
    }

    public void renderGrid(GuiGraphics graphics, int leftPos, int topPos, int mouseX, int mouseY) {
        Font font = Minecraft.getInstance().font;
        int startIndex = model.getCurrentPage() * RegistrarLayout.PAGE_SIZE;
        int endIndex = Math.min(startIndex + RegistrarLayout.PAGE_SIZE, model.getEntries().size());
        int hovered = getHoveredIndex(leftPos, topPos, mouseX, mouseY);

        for (int i = startIndex; i < endIndex; i++) {
            int offset = i - startIndex;
            int row = offset / RegistrarLayout.COLS;
            int col = offset % RegistrarLayout.COLS;
            RegistrarEntry entry = model.getEntries().get(i);
            int itemX = leftPos + RegistrarLayout.GRID_X + RegistrarLayout.GRID_PAD + col * RegistrarLayout.SLOT_W;
            int itemY = topPos + RegistrarLayout.GRID_Y + RegistrarLayout.GRID_PAD + row * RegistrarLayout.SLOT_H;

            graphics.blit(ITEM_BACKGROUND_TEXTURE, itemX - 1, itemY - 1, 0, 0, 18, 18, 18, 18);
            if (i == hovered) {
                graphics.fill(itemX - 1, itemY - 1, itemX + 17, itemY + 17, Palette.HIGHLIGHT_SOFT);
            }
            if (entry.registered() || ClientConfig.SHOW_UNCOLLECTED_ICON.get()) {
                ItemIconRenderer.renderShrunk(graphics, entry.stack(), itemX, itemY);
            } else {
                graphics.blit(QUESTION_MARK_TEXTURE, itemX, itemY, 0, 0.0f, 0.0f, 16, 16, 16, 16);
            }
        }

        if (model.getEntries().isEmpty()) {
            renderNoResults(graphics, font, leftPos, topPos);
        }
    }

    private void renderNoResults(GuiGraphics graphics, Font font, int leftPos, int topPos) {
        String text = Component.translatable("gui.elemenix.registrar.no_results").getString();
        int maxWidth = RegistrarLayout.COLS * RegistrarLayout.SLOT_W;
        List<String> lines = wrapNoResults(font, text, maxWidth);
        int centerX = leftPos + RegistrarLayout.GRID_X + RegistrarLayout.GRID_PAD + maxWidth / 2;
        int centerY = topPos + RegistrarLayout.GRID_Y + RegistrarLayout.GRID_PAD + RegistrarLayout.ROWS * RegistrarLayout.SLOT_H / 2;
        int lineGap = 2;
        int totalHeight = lines.size() * font.lineHeight + Math.max(0, lines.size() - 1) * lineGap;
        int y = centerY - totalHeight / 2;
        for (String line : lines) {
            ScaledText.renderCentered(graphics, font, line, 1.0f, centerX, y, Palette.WHITE, false);
            y += font.lineHeight + lineGap;
        }
    }

    private List<String> wrapNoResults(Font font, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            String candidate = line.toString() + c;
            if (!line.isEmpty() && font.width(candidate) > maxWidth) {
                lines.add(line.toString());
                line.setLength(0);
            }
            line.append(c);
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        if (lines.isEmpty()) {
            lines.add("");
        }
        return lines;
    }

    public void renderPageNumber(GuiGraphics graphics, int leftPos, int topPos, int mouseX, int mouseY,
                                 String rawQuery, boolean developerMode) {
        Font font = Minecraft.getInstance().font;
        String text = (model.getCurrentPage() + 1) + " / " + model.getTotalPages();
        int textWidth = font.width(text);
        int x = leftPos + RegistrarLayout.PAGE_CENTER_X - Math.round(textWidth * RegistrarLayout.PAGE_SCALE / 2.0f);
        int y = topPos + RegistrarLayout.PAGE_Y;
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(RegistrarLayout.PAGE_SCALE, RegistrarLayout.PAGE_SCALE, 1.0F);
        graphics.drawString(font, text, 0, 0, Palette.WHITE, false);
        graphics.pose().popPose();

        if (developerMode) return;

        int w = Math.round(textWidth * RegistrarLayout.PAGE_SCALE);
        int h = Math.round(font.lineHeight * RegistrarLayout.PAGE_SCALE);
        if (mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h) {
            int registered;
            int total;
            String query = rawQuery == null ? "" : rawQuery.trim();
            if (query.startsWith("#") || query.startsWith("@")) {
                registered = 0;
                for (RegistrarEntry entry : model.getEntries()) {
                    if (entry.registered()) registered++;
                }
                total = model.getEntries().size();
            } else {
                registered = model.getRegisteredCount();
                total = model.getTotalCount();
            }
            graphics.renderTooltip(font,
                    Component.translatable("gui.elemenix.registrar.progress", registered, total), mouseX, mouseY);
        }
    }

    public void renderGridTooltip(GuiGraphics graphics, int leftPos, int topPos, int mouseX, int mouseY) {
        int index = getHoveredIndex(leftPos, topPos, mouseX, mouseY);
        if (index < 0 || index >= model.getEntries().size()) return;
        RegistrarEntry entry = model.getEntries().get(index);
        Component text;
        if (entry.registered()) {
            text = entry.stack().getHoverName();
        } else if (ClientConfig.SHOW_UNCOLLECTED_NAME.get()) {
            text = Component.translatable("gui.elemenix.registrar.unregistered_named", entry.stack().getHoverName());
        } else {
            text = Component.translatable("gui.elemenix.unregistered");
        }
        graphics.renderTooltip(Minecraft.getInstance().font, text, mouseX, mouseY);
    }

    public boolean isOverGrid(int leftPos, int topPos, int mouseX, int mouseY) {
        int relX = mouseX - (leftPos + RegistrarLayout.GRID_X + RegistrarLayout.GRID_PAD);
        int relY = mouseY - (topPos + RegistrarLayout.GRID_Y + RegistrarLayout.GRID_PAD);
        if (relX < 0 || relY < 0) return false;
        return relX / RegistrarLayout.SLOT_W < RegistrarLayout.COLS
                && relY / RegistrarLayout.SLOT_H < RegistrarLayout.ROWS;
    }

    public int getHoveredIndex(int leftPos, int topPos, int mouseX, int mouseY) {
        int relX = mouseX - (leftPos + RegistrarLayout.GRID_X + RegistrarLayout.GRID_PAD);
        int relY = mouseY - (topPos + RegistrarLayout.GRID_Y + RegistrarLayout.GRID_PAD);
        if (relX < 0 || relY < 0) return -1;
        int col = relX / RegistrarLayout.SLOT_W;
        int row = relY / RegistrarLayout.SLOT_H;
        if (col >= RegistrarLayout.COLS || row >= RegistrarLayout.ROWS) return -1;
        int dx = relX - col * RegistrarLayout.SLOT_W;
        int dy = relY - row * RegistrarLayout.SLOT_H;
        if (dx < -1 || dx >= 17 || dy < -1 || dy >= 17) return -1;
        int index = model.getCurrentPage() * RegistrarLayout.PAGE_SIZE + row * RegistrarLayout.COLS + col;
        return (index >= 0 && index < model.getEntries().size()) ? index : -1;
    }
}
