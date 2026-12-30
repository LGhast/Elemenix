package net.lghast.elemenix.client.screen.registrar;

import com.mojang.blaze3d.vertex.PoseStack;
import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.client.render.ItemIconRenderer;
import net.lghast.elemenix.client.render.ScaledText;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.core.Elemenix;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RegistrarDetailView {
    private static final ResourceLocation QUESTION_MARK_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/question_mark.png");
    private static final ResourceLocation ICONS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/registrar_icons.png");

    private static final int DETAIL_ITEM_X = 23;
    private static final int DETAIL_ITEM_Y = 40;
    private static final float DETAIL_ITEM_SCALE = 28.0f / 16.0f;
    private static final int DETAIL_LEFT_OFFSET = 7;

    private static final int BASIC_INFO_X = 60;
    private static final int BASIC_INFO_Y = 39;
    private static final int BASIC_INFO_MAX_WIDTH = 59;
    private static final float BASIC_INFO_MIN_SCALE = 0.75f;

    private static final int CONSTITUENTS_TITLE_CENTER_X = 70;
    private static final int CONSTITUENTS_TITLE_Y = 75;
    private static final int CONSTITUENTS_X = 33;
    private static final int CONSTITUENTS_START_Y = 86;
    private static final int CONSTITUENTS_GAP = 13;
    private static final int CONSTITUENTS_MAX_WIDTH = 84;
    private static final float CONSTITUENTS_MIN_SCALE = 0.5f;
    private static final int CONSTITUENTS_TITLE_MAX_WIDTH = 95;

    private static final int ICONS_X = 19;
    private static final int ICONS_Y = 165;
    private static final int ICONS_GAP = 13;
    private static final int ICON_SIZE = 12;

    private static final int TAG_AREA_X = 129;
    private static final int TAG_AREA_Y = 31;
    private static final int TAG_AREA_W = 114;
    private static final int TAG_AREA_H = 56;
    private static final int TAG_SCROLLBAR_W = 6;
    private static final int TAG_ROW_H = 14;
    private static final int TAG_ICON_SIZE = 12;
    private static final float TAG_TEXT_SCALE = 0.8f;
    private static final int TAG_TEXT_MAX_WIDTH = 109;

    private static final int DESCRIPTION_X = 129;
    private static final int DESCRIPTION_Y = 88;
    private static final int DESCRIPTION_W = 114;
    private static final int DESCRIPTION_H = 93;
    private static final int DESCRIPTION_TEXT_PADDING = 4;
    private static final int DESCRIPTION_TOP_PADDING = 3;
    private static final int DESCRIPTION_BOTTOM_PADDING = 3;
    private static final float DESCRIPTION_TEXT_SCALE = 0.9f;
    private static final int DESCRIPTION_TEXT_MAX_WIDTH = DESCRIPTION_W - TAG_SCROLLBAR_W - DESCRIPTION_TEXT_PADDING * 2;

    private ItemStack detailStack = ItemStack.EMPTY;
    private int tagScroll = 0;
    private float descriptionScroll = 0.0f;
    private List<RegistrarIconEntry> detailIcons = List.of();
    private ItemStack cachedDetailStack = ItemStack.EMPTY;
    private String cachedDetailLanguage = null;
    private List<RegistrarTagInfo> cachedDetailTags = List.of();
    private String cachedDescription = null;
    private List<String> cachedDescriptionLines = List.of();
    private int cachedDescriptionHeight = 0;
    private final Map<RegistrarTagInfo, String> cachedTagNames = new HashMap<>();
    private final Map<RegistrarTagInfo, String> cachedTagTexts = new HashMap<>();
    private final Map<RegistrarTagInfo, RegistrarTagIcon> cachedTagIcons = new HashMap<>();

    public boolean isEmpty() {
        return detailStack.isEmpty();
    }

    public ItemStack getStack() {
        return detailStack;
    }

    public boolean hasIcons() {
        return !detailIcons.isEmpty();
    }

    public void open(ItemStack stack) {
        detailStack = stack.copy();
        detailIcons = RegistrarItemInfo.getDetailIcons(detailStack);
        tagScroll = 0;
        descriptionScroll = 0.0f;
    }

    public void close() {
        detailStack = ItemStack.EMPTY;
    }

    public void reset() {
        detailStack = ItemStack.EMPTY;
        detailIcons = List.of();
        tagScroll = 0;
        descriptionScroll = 0.0f;
    }

    public void render(GuiGraphics graphics, int leftPos, int topPos, int mouseX, int mouseY) {
        ItemStack stack = detailStack;
        int contentYOffset = detailIcons.isEmpty() ? DETAIL_LEFT_OFFSET : 0;
        renderLargeItem(graphics, stack, leftPos + DETAIL_ITEM_X, topPos + DETAIL_ITEM_Y + contentYOffset);
        renderBasicInfo(graphics, stack, leftPos, topPos, mouseX, mouseY, contentYOffset);
        renderConstituents(graphics, stack, leftPos, topPos, contentYOffset);
        renderDescription(graphics, leftPos, topPos);
        renderTagArea(graphics, leftPos, topPos, mouseX, mouseY);
        renderIcons(graphics, leftPos, topPos, detailIcons, mouseX, mouseY);
        int itemSize = Math.round(16 * DETAIL_ITEM_SCALE);
        if (mouseX >= leftPos + DETAIL_ITEM_X && mouseX < leftPos + DETAIL_ITEM_X + itemSize
                && mouseY >= topPos + DETAIL_ITEM_Y + contentYOffset && mouseY < topPos + DETAIL_ITEM_Y + contentYOffset + itemSize) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            graphics.renderTooltip(Minecraft.getInstance().font,
                    List.of(Component.translatable("gui.elemenix.registrar.item_id"), Component.literal(id.toString())),
                    Optional.empty(), mouseX, mouseY);
        }
    }

    public boolean mouseScrolled(int leftPos, int topPos, double mouseX, double mouseY, double scrollY) {
        int listX = leftPos + TAG_AREA_X;
        int listY = topPos + TAG_AREA_Y;
        int listW = TAG_AREA_W - TAG_SCROLLBAR_W;
        if (mouseX >= listX && mouseX < listX + listW && mouseY >= listY && mouseY < listY + TAG_AREA_H) {
            int total = getCachedTags().size();
            int visible = TAG_AREA_H / TAG_ROW_H;
            int maxScroll = Math.max(0, total - visible);
            if (maxScroll > 0) {
                tagScroll = Math.max(0, Math.min(tagScroll - (int) scrollY, maxScroll));
                return true;
            }
        }

        int descX = leftPos + DESCRIPTION_X;
        int descY = topPos + DESCRIPTION_Y;
        int descW = DESCRIPTION_W - TAG_SCROLLBAR_W;
        if (mouseX >= descX && mouseX < descX + descW && mouseY >= descY && mouseY < descY + DESCRIPTION_H) {
            int hidden = Math.max(0, getDescriptionContentHeight() - DESCRIPTION_H);
            if (hidden > 0) {
                float delta = (float) (scrollY * 18.0 / hidden);
                descriptionScroll = Math.max(0.0f, Math.min(descriptionScroll - delta, 1.0f));
                return true;
            }
        }
        return false;
    }

    public boolean isSourceHovered(int leftPos, int topPos, int mouseX, int mouseY) {
        int yOffset = detailIcons.isEmpty() ? DETAIL_LEFT_OFFSET : 0;
        return isSourceHovered(leftPos, topPos, mouseX, mouseY, yOffset);
    }

    private boolean isSourceHovered(int leftPos, int topPos, int mouseX, int mouseY, int yOffset) {
        int textX = leftPos + BASIC_INFO_X;
        int textY = topPos + BASIC_INFO_Y + 11 + yOffset;
        return mouseX >= textX && mouseX < textX + BASIC_INFO_MAX_WIDTH
                && mouseY >= textY && mouseY < textY + Minecraft.getInstance().font.lineHeight;
    }

    public RegistrarTagInfo getHoveredTag(int leftPos, int topPos, int mouseX, int mouseY) {
        List<RegistrarTagInfo> tags = getCachedTags();
        int visible = TAG_AREA_H / TAG_ROW_H;
        int maxScroll = Math.max(0, tags.size() - visible);
        if (tagScroll > maxScroll) tagScroll = maxScroll;
        int listX = leftPos + TAG_AREA_X;
        int listY = topPos + TAG_AREA_Y;
        int listW = TAG_AREA_W - TAG_SCROLLBAR_W;
        for (int i = 0; i < visible; i++) {
            int tagIndex = tagScroll + i;
            if (tagIndex >= tags.size()) break;
            int rowY = listY + i * TAG_ROW_H;
            if (mouseX >= listX && mouseX < listX + listW + 1 && mouseY >= rowY && mouseY < rowY + TAG_ROW_H) {
                return tags.get(tagIndex);
            }
        }
        return null;
    }

    private void renderLargeItem(GuiGraphics graphics, ItemStack stack, int x, int y) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        pose.scale(DETAIL_ITEM_SCALE, DETAIL_ITEM_SCALE, 1.0F);
        ItemIconRenderer.renderShrunk(graphics, stack, 0, 0);
        graphics.pose().popPose();
    }

    private void renderBasicInfo(GuiGraphics graphics, ItemStack stack, int leftPos, int topPos,
                                 int mouseX, int mouseY, int yOffset) {
        Font font = Minecraft.getInstance().font;
        String name = stack.getHoverName().getString();
        String namespace = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
        String source = Component.translatable("gui.elemenix.registrar.source",
                RegistrarTextSupport.getModDisplayName(namespace)).getString();
        String stackSize = Component.translatable("gui.elemenix.registrar.stack_size", stack.getMaxStackSize()).getString();

        int infoX = leftPos + BASIC_INFO_X;

        float nameScale = computeTextScale(font, name, true);
        ScaledText.Fit nameFit = ScaledText.Fit.atScale(font, name, BASIC_INFO_MAX_WIDTH, nameScale, true);
        ScaledText.render(graphics, font, nameFit, infoX, topPos + BASIC_INFO_Y - 1 + yOffset, Palette.TEXT_COMMON, false);
        ScaledText.renderTooltip(graphics, font, nameFit, infoX, topPos + BASIC_INFO_Y - 1 + yOffset, mouseX, mouseY);

        float infoScale = Math.min(computeTextScale(font, source, false), computeTextScale(font, stackSize, false));
        infoScale = Math.min(infoScale, nameScale);
        ScaledText.Fit sourceFit = ScaledText.Fit.atScale(font, source, BASIC_INFO_MAX_WIDTH, infoScale, false);
        ScaledText.Fit stackFit = ScaledText.Fit.atScale(font, stackSize, BASIC_INFO_MAX_WIDTH, infoScale, false);
        int sourceColor = isSourceHovered(leftPos, topPos, mouseX, mouseY, yOffset)
                ? Palette.TEXT_HOVER : Palette.TEXT_COMMON;
        ScaledText.render(graphics, font, sourceFit, infoX, topPos + BASIC_INFO_Y + 11 + yOffset, sourceColor, false);
        ScaledText.render(graphics, font, stackFit, infoX, topPos + BASIC_INFO_Y + 21 + yOffset, Palette.TEXT_COMMON, false);
        ScaledText.renderTooltip(graphics, font, sourceFit, infoX, topPos + BASIC_INFO_Y + 11 + yOffset, mouseX, mouseY);
        ScaledText.renderTooltip(graphics, font, stackFit, infoX, topPos + BASIC_INFO_Y + 21 + yOffset, mouseX, mouseY);
    }

    private float computeTextScale(Font font, String text, boolean bold) {
        int width = bold ? font.width(Component.literal(text).withStyle(net.minecraft.ChatFormatting.BOLD)) : font.width(text);
        if (width <= BASIC_INFO_MAX_WIDTH) return 1.0f;
        return Math.max(BASIC_INFO_MIN_SCALE, (float) BASIC_INFO_MAX_WIDTH / width);
    }

    private void renderConstituents(GuiGraphics graphics, ItemStack stack, int leftPos, int topPos, int yOffset) {
        Font font = Minecraft.getInstance().font;
        Constituents constituents = BaseResolver.getConstituents(stack);
        if (constituents == null) return;

        renderConstituentsTitle(graphics, font, leftPos, topPos, yOffset);

        Elemenix[] order = {Elemenix.ORGANIX, Elemenix.TERRIX, Elemenix.FLUMIX, Elemenix.METALLIX, Elemenix.ENERGIX, Elemenix.ARCANIX};
        if (constituents.isUnanalysable()) {
            String questionMarks = Component.translatable("gui.elemenix.unregistered").getString();
            for (int i = 0; i < order.length; i++) {
                ScaledText.Fit fit = ScaledText.Fit.of(font, questionMarks, CONSTITUENTS_MAX_WIDTH, CONSTITUENTS_MIN_SCALE);
                ScaledText.render(graphics, font, fit, leftPos + CONSTITUENTS_X, topPos + CONSTITUENTS_START_Y + i * CONSTITUENTS_GAP + yOffset, Palette.WARN, false);
            }
            return;
        }

        for (int i = 0; i < order.length; i++) {
            Elemenix e = order[i];
            long value = constituents.get(e);
            String text = Long.toString(value);
            ScaledText.Fit fit = ScaledText.Fit.of(font, text, CONSTITUENTS_MAX_WIDTH, CONSTITUENTS_MIN_SCALE);
            ScaledText.render(graphics, font, fit, leftPos + CONSTITUENTS_X, topPos + CONSTITUENTS_START_Y + i * CONSTITUENTS_GAP + yOffset, e.getColor(), false);
        }
    }

    private void renderConstituentsTitle(GuiGraphics graphics, Font font, int leftPos, int topPos, int yOffset) {
        String title = Component.translatable("gui.elemenix.registrar.constituents").getString();
        float scale = Math.min(0.9f, (float) CONSTITUENTS_TITLE_MAX_WIDTH / font.width(title));
        ScaledText.renderCentered(graphics, font, title, scale, leftPos + CONSTITUENTS_TITLE_CENTER_X, topPos + CONSTITUENTS_TITLE_Y + yOffset, Palette.TEXT_COMMON, false);
    }

    private void renderIcons(GuiGraphics graphics, int leftPos, int topPos, List<RegistrarIconEntry> icons,
                             int mouseX, int mouseY) {
        Font font = Minecraft.getInstance().font;
        int x = leftPos + ICONS_X;
        int y = topPos + ICONS_Y;
        RegistrarIconEntry hovered = null;

        List<RegistrarIconEntry> display = icons;
        if (icons.size() > 8) {
            display = new ArrayList<>(icons.subList(0, 7));
            display.add(createEllipsisIcon(icons.subList(7, icons.size())));
        }

        for (RegistrarIconEntry icon : display) {
            graphics.blit(ICONS_TEXTURE, x, y, icon.u(), icon.v(), ICON_SIZE, ICON_SIZE, 48, 36);
            if (mouseX >= x && mouseX < x + ICON_SIZE && mouseY >= y && mouseY < y + ICON_SIZE) {
                graphics.fill(x, y, x + ICON_SIZE, y + ICON_SIZE, Palette.HIGHLIGHT);
                hovered = icon;
            }
            x += ICONS_GAP;
        }
        if (hovered != null) {
            graphics.renderTooltip(font, hovered.tooltip(), Optional.empty(), mouseX, mouseY);
        }
    }

    private RegistrarIconEntry createEllipsisIcon(List<RegistrarIconEntry> omitted) {
        List<Component> tooltip = new ArrayList<>();
        for (int i = 0; i < omitted.size(); i++) {
            if (i > 0) tooltip.add(Component.empty());
            tooltip.addAll(omitted.get(i).tooltip());
        }
        return new RegistrarIconEntry(36, 24, tooltip);
    }

    private void ensureDetailCache() {
        Minecraft minecraft = Minecraft.getInstance();
        String language = minecraft.getLanguageManager().getSelected();
        if (ItemStack.matches(cachedDetailStack, detailStack) && language.equals(cachedDetailLanguage)) {
            return;
        }

        Font font = Minecraft.getInstance().font;
        cachedDetailStack = detailStack.copy();
        cachedDetailLanguage = language;
        cachedDetailTags = RegistrarTagSupport.buildSortedTags(detailStack);
        cachedDescription = RegistrarTextSupport.computeDescription(detailStack);

        cachedTagNames.clear();
        cachedTagTexts.clear();
        cachedTagIcons.clear();
        for (RegistrarTagInfo info : cachedDetailTags) {
            String name = RegistrarTagSupport.computeTagName(info);
            cachedTagNames.put(info, name);
            cachedTagTexts.put(info, ModUtils.truncateToWidth(font, name, TAG_TEXT_MAX_WIDTH));
            cachedTagIcons.put(info, RegistrarTagSupport.computeTagIcon(info));
        }

        int lineHeight = Math.round((font.lineHeight + 2) * DESCRIPTION_TEXT_SCALE);
        if (cachedDescription == null || cachedDescription.isEmpty()) {
            String text = Component.translatable("gui.elemenix.registrar.no_description").getString();
            cachedDescriptionLines = ScaledText.wrap(font, text, DESCRIPTION_TEXT_MAX_WIDTH);
            cachedDescriptionHeight = 0;
        } else {
            int wrapWidth = (int) (DESCRIPTION_TEXT_MAX_WIDTH / DESCRIPTION_TEXT_SCALE);
            cachedDescriptionLines = RegistrarTextSupport.wrapDescription(font, cachedDescription, wrapWidth);
            cachedDescriptionHeight = cachedDescriptionLines.size() * lineHeight + DESCRIPTION_BOTTOM_PADDING;
        }
    }

    private List<RegistrarTagInfo> getCachedTags() {
        ensureDetailCache();
        return cachedDetailTags;
    }

    private String getCachedTagName(RegistrarTagInfo info) {
        ensureDetailCache();
        return cachedTagNames.getOrDefault(info, info.tag().toString());
    }

    private String getCachedTagText(RegistrarTagInfo info) {
        ensureDetailCache();
        return cachedTagTexts.getOrDefault(info, info.tag().toString());
    }

    private RegistrarTagIcon getCachedTagIcon(RegistrarTagInfo info) {
        ensureDetailCache();
        return cachedTagIcons.getOrDefault(info, RegistrarTagIcon.MISSING);
    }

    private void renderTagArea(GuiGraphics graphics, int leftPos, int topPos, int mouseX, int mouseY) {
        Font font = Minecraft.getInstance().font;
        List<RegistrarTagInfo> tags = getCachedTags();
        int visible = TAG_AREA_H / TAG_ROW_H;
        int maxScroll = Math.max(0, tags.size() - visible);
        if (tagScroll > maxScroll) tagScroll = maxScroll;

        int listX = leftPos + TAG_AREA_X;
        int listY = topPos + TAG_AREA_Y;
        int listW = TAG_AREA_W - TAG_SCROLLBAR_W;

        if (tags.isEmpty()) {
            String noTags = Component.translatable("gui.elemenix.registrar.no_tags").getString();
            int textWidth = Math.round(font.width(noTags) * TAG_TEXT_SCALE);
            int cx = listX + TAG_AREA_W / 2;
            int cy = listY + TAG_AREA_H / 2;
            graphics.pose().pushPose();
            graphics.pose().translate(cx - textWidth / 2.0f, cy - Math.round(font.lineHeight * TAG_TEXT_SCALE / 2.0f), 0.0F);
            graphics.pose().scale(TAG_TEXT_SCALE, TAG_TEXT_SCALE, 1.0F);
            graphics.drawString(font, noTags, 0, 0, Palette.WHITE, false);
            graphics.pose().popPose();
            return;
        }

        RegistrarTagInfo hoveredTag = null;
        for (int i = 0; i < visible; i++) {
            int tagIndex = tagScroll + i;
            if (tagIndex >= tags.size()) break;
            RegistrarTagInfo info = tags.get(tagIndex);
            int rowY = listY + i * TAG_ROW_H;
            boolean hovered = mouseX >= listX && mouseX < listX + listW + 1 && mouseY >= rowY && mouseY < rowY + TAG_ROW_H;

            int bgColor = info.entity()
                    ? ((tagIndex % 2 == 0) ? Palette.FRINGE_BRIGHT_BLUE : Palette.FRINGE_DARK_BLUE)
                    : ((tagIndex % 2 == 0) ? Palette.FRINGE_BRIGHT_BROWN : Palette.FRINGE_DARK_BROWN);
            graphics.fill(listX, rowY, listX + listW + 1, rowY + TAG_ROW_H, bgColor);
            if (hovered) {
                graphics.fill(listX, rowY, listX + listW + 1, rowY + TAG_ROW_H, Palette.HIGHLIGHT_SOFT);
                hoveredTag = info;
            }

            RegistrarTagIcon icon = getCachedTagIcon(info);
            if (!icon.stack().isEmpty()) {
                renderSmallItem(graphics, icon.stack(), listX + 2, rowY + 1);
            } else if (icon.texture() != null) {
                if (icon.sprite()) {
                    renderSmallSprite(graphics, icon.texture(), listX + 2, rowY + 1);
                } else {
                    renderSmallTexture(graphics, icon.texture(), listX + 2, rowY + 1);
                }
            } else {
                renderSmallQuestionMark(graphics, listX + 2, rowY + 1);
            }
            String text = getCachedTagText(info);
            ScaledText.render(graphics, font, ScaledText.Fit.fixed(text, TAG_TEXT_SCALE), listX + TAG_ICON_SIZE + 5, rowY + 4, Palette.TEXT_BODY, false);
        }

        renderTagScrollbar(graphics, listX + listW + 1, listY, tags.size(), visible, tagScroll);

        if (hoveredTag != null) {
            String tagName = getCachedTagName(hoveredTag);
            String shownText = getCachedTagText(hoveredTag);
            if (!tagName.equals(hoveredTag.tag().toString()) && !tagName.equals(shownText)) {
                graphics.renderTooltip(font, List.of(
                        Component.literal(tagName),
                        Component.literal(hoveredTag.tag().toString()).withColor(Palette.GRAY_LIGHT)
                ), Optional.empty(), mouseX, mouseY);
            } else {
                graphics.renderTooltip(font, Component.literal(hoveredTag.tag().toString()), mouseX, mouseY);
            }
        }
    }

    private void renderSmallItem(GuiGraphics graphics, ItemStack stack, int x, int y) {
        float scale = TAG_ICON_SIZE / 16.0f;
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        pose.scale(scale, scale, 1.0F);
        ItemIconRenderer.renderShrunk(graphics, stack, 0, 0);
        graphics.pose().popPose();
    }

    private void renderSmallSprite(GuiGraphics graphics, ResourceLocation texture, int x, int y) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        graphics.blit(x, y, 0, TAG_ICON_SIZE, TAG_ICON_SIZE, sprite);
    }

    private void renderSmallTexture(GuiGraphics graphics, ResourceLocation texture, int x, int y) {
        float scale = TAG_ICON_SIZE / 16.0f;
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.blit(texture, 0, 0, 0, 0, 16, 16, 16, 16);
        graphics.pose().popPose();
    }

    private void renderSmallQuestionMark(GuiGraphics graphics, int x, int y) {
        float scale = TAG_ICON_SIZE / 16.0f;
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.blit(QUESTION_MARK_TEXTURE, 0, 0, 0, 0, 16, 16, 16, 16);
        graphics.pose().popPose();
    }

    private void renderTagScrollbar(GuiGraphics graphics, int x, int y, int total, int visible, int scroll) {
        graphics.fill(x + 1, y, x + TAG_SCROLLBAR_W, y + TAG_AREA_H, Palette.SCROLL_BASE_PALE);
        if (total <= visible) return;
        int maxScroll = total - visible;
        int thumbH = Math.max(8, TAG_AREA_H * visible / total);
        int thumbY = y + (TAG_AREA_H - thumbH) * scroll / maxScroll;
        graphics.fill(x + 1, thumbY, x + TAG_SCROLLBAR_W, thumbY + thumbH, Palette.SCROLL_BAR_DARK);
    }

    private void renderDescription(GuiGraphics graphics, int leftPos, int topPos) {
        Font font = Minecraft.getInstance().font;
        int areaX = leftPos + DESCRIPTION_X;
        int areaY = topPos + DESCRIPTION_Y;
        int listW = DESCRIPTION_W - TAG_SCROLLBAR_W;

        ensureDetailCache();
        String description = cachedDescription;
        if (description == null || description.isEmpty()) {
            List<String> lines = cachedDescriptionLines;
            int lineHeight = font.lineHeight;
            int totalHeight = lines.size() * lineHeight;
            int startY = areaY + (DESCRIPTION_H - totalHeight) / 2;
            for (int i = 0; i < lines.size(); i++) {
                int lineWidth = font.width(lines.get(i));
                int cx = areaX + listW / 2;
                graphics.drawString(font, lines.get(i), cx - lineWidth / 2, startY + i * lineHeight, Palette.WHITE, false);
            }
            renderDescriptionScrollbar(graphics, areaX + listW + 1, areaY, 0, 0.0f);
            return;
        }

        List<String> lines = cachedDescriptionLines;
        int lineHeight = Math.round((font.lineHeight + 2) * DESCRIPTION_TEXT_SCALE);
        int scrollableHeight = cachedDescriptionHeight;
        int hidden = Math.max(0, scrollableHeight - DESCRIPTION_H);
        if (descriptionScroll > 1.0f) descriptionScroll = 1.0f;
        float scrollPixels = hidden * descriptionScroll;

        graphics.enableScissor(areaX, areaY, areaX + listW, areaY + DESCRIPTION_H);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, -scrollPixels, 0.0F);
        try {
            for (int i = 0; i < lines.size(); i++) {
                graphics.pose().pushPose();
                graphics.pose().translate(areaX + DESCRIPTION_TEXT_PADDING, areaY + DESCRIPTION_TOP_PADDING + i * lineHeight, 0.0F);
                graphics.pose().scale(DESCRIPTION_TEXT_SCALE, DESCRIPTION_TEXT_SCALE, 1.0F);
                graphics.drawString(font, lines.get(i), 0, 0, Palette.TEXT_BODY, false);
                graphics.pose().popPose();
            }
        } finally {
            graphics.pose().popPose();
            graphics.disableScissor();
        }

        renderDescriptionScrollbar(graphics, areaX + listW + 1, areaY, scrollableHeight, descriptionScroll);
    }

    private int getDescriptionContentHeight() {
        ensureDetailCache();
        return cachedDescriptionHeight;
    }

    private void renderDescriptionScrollbar(GuiGraphics graphics, int x, int y, int contentHeight, float scroll) {
        graphics.fill(x + 1, y, x + TAG_SCROLLBAR_W, y + DESCRIPTION_H, Palette.SCROLL_BASE_PALE);
        if (contentHeight <= DESCRIPTION_H) return;
        int thumbH = Math.max(8, DESCRIPTION_H * DESCRIPTION_H / contentHeight);
        int thumbY = y + Math.round((DESCRIPTION_H - thumbH) * scroll);
        graphics.fill(x + 1, thumbY, x + TAG_SCROLLBAR_W, thumbY + thumbH, Palette.SCROLL_BAR_DARK);
    }
}
