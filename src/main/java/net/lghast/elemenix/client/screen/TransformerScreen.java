package net.lghast.elemenix.client.screen;

import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.client.screen.transformer.TransformerPageRenderer;
import net.lghast.elemenix.client.screen.transformer.TransformerPageRenderers;
import net.lghast.elemenix.client.screen.widget.SmallCheckbox;
import net.lghast.elemenix.common.content.block.AbstractTransformerBlock;
import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.system.menu.HintSlot;
import net.lghast.elemenix.common.system.transformer.SoultractingPage;
import net.lghast.elemenix.common.system.transformer.TransformerSpecialPage;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.network.transformer.TransformerSwitchPagePayload;
import net.lghast.elemenix.network.transformer.TransformerTogglePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.Optional;

@OnlyIn(Dist.CLIENT)
@ParametersAreNonnullByDefault
public class TransformerScreen extends AbstractContainerScreen<TransformerMenu> {
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 170;
    private static final int TITLE_X = 6;
    private static final int TITLE_Y = 6;
    private static final int INVENTORY_LABEL_Y_SPECIAL = GUI_HEIGHT - 96 + 2;

    private static final int TOGGLE_X = 156;
    private static final int TOGGLE_TRANSFORM_Y = 62;
    private static final int TOGGLE_ENRICH_Y = 74;
    private static final int SOUL_TOGGLE_X = 140;
    private static final int SOUL_TOGGLE_Y = 62;
    private static final int PRIORITIZE_EXUVIA_TOGGLE_X = 156;

    private static final ResourceLocation DEFAULT_SECOND_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/geological_simulator_mineralizing.png");

    private final ResourceLocation guiTexture;

    private ModeSwitchButton modeButton;
    private SmallCheckbox transformCheckbox;
    private SmallCheckbox enrichCheckbox;
    private SmallCheckbox soulAssemblyCheckbox;
    private SmallCheckbox prioritizeExuviaCheckbox;

    public TransformerScreen(TransformerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
        this.inventoryLabelY = 10000;
        this.titleLabelY = TITLE_Y;
        this.titleLabelX = TITLE_X;
        this.guiTexture = menu.getGuiTexture();
    }

    @Override
    protected void init() {
        super.init();
        if (menu.getPageCount() >= 2) {
            modeButton = new ModeSwitchButton(leftPos + GUI_WIDTH - 20, topPos + 4, button -> {
                int next = (menu.getMode() + 1) % menu.getPageCount();
                PacketDistributor.sendToServer(new TransformerSwitchPagePayload(next));
            });
            this.addRenderableWidget(modeButton);
        }

        transformCheckbox = new SmallCheckbox(leftPos + TOGGLE_X, topPos + TOGGLE_TRANSFORM_Y,
                Component.empty(), this.font, menu.isTransformEnabled(),
                (checkbox, selected) -> PacketDistributor.sendToServer(
                        new TransformerTogglePayload(TransformerTogglePayload.OPTION_TRANSFORM)));
        this.addRenderableWidget(transformCheckbox);

        enrichCheckbox = new SmallCheckbox(leftPos + TOGGLE_X, topPos + TOGGLE_ENRICH_Y,
                Component.empty(), this.font, menu.isEnrichEnabled(),
                (checkbox, selected) -> PacketDistributor.sendToServer(
                        new TransformerTogglePayload(TransformerTogglePayload.OPTION_ENRICH)));
        this.addRenderableWidget(enrichCheckbox);

        if (menu.getSpecialPage() instanceof SoultractingPage) {
            soulAssemblyCheckbox = new SmallCheckbox(leftPos + SOUL_TOGGLE_X, topPos + SOUL_TOGGLE_Y,
                    Component.empty(), this.font, menu.isSoulAssemblyEnabled(),
                    (checkbox, selected) -> PacketDistributor.sendToServer(
                            new TransformerTogglePayload(TransformerTogglePayload.OPTION_SOUL_ASSEMBLY)));
            this.addRenderableWidget(soulAssemblyCheckbox);

            prioritizeExuviaCheckbox = new SmallCheckbox(leftPos + PRIORITIZE_EXUVIA_TOGGLE_X, topPos + SOUL_TOGGLE_Y,
                    Component.empty(), this.font, menu.isPrioritizeExuvia(),
                    (checkbox, selected) -> PacketDistributor.sendToServer(
                            new TransformerTogglePayload(TransformerTogglePayload.OPTION_PRIORITIZE_EXUVIA)));
            this.addRenderableWidget(prioritizeExuviaCheckbox);
        }
        updateCheckboxVisibility();
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (transformCheckbox != null) transformCheckbox.setSelected(menu.isTransformEnabled());
        if (enrichCheckbox != null) enrichCheckbox.setSelected(menu.isEnrichEnabled());
        if (soulAssemblyCheckbox != null) soulAssemblyCheckbox.setSelected(menu.isSoulAssemblyEnabled());
        if (prioritizeExuviaCheckbox != null) prioritizeExuviaCheckbox.setSelected(menu.isPrioritizeExuvia());
        updateCheckboxVisibility();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        if (menu.getMode() == TransformerBlockEntity.MODE_SPECIAL) {
            TransformerSpecialPage page = menu.getSpecialPage();
            ResourceLocation secondTexture = page != null ? page.getBackgroundTexture() : null;
            if (secondTexture == null) secondTexture = DEFAULT_SECOND_TEXTURE;

            graphics.blit(secondTexture, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

            TransformerPageRenderer renderer = page != null ? TransformerPageRenderers.get(page.getId()) : null;
            if (renderer != null) {
                renderer.renderBackground(graphics, this, menu, x, y);
            }
        } else {
            graphics.blit(guiTexture, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
            renderElemenixValues(graphics, x, y);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (modeButton != null && modeButton.isHovered()) {
            Component tip = getModeSwitchTooltips();
            graphics.renderTooltip(this.font, tip, mouseX, mouseY);
        }
        if (transformCheckbox != null && transformCheckbox.visible && transformCheckbox.isHovered()) {
            graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.transformer.toggle_transform"), mouseX, mouseY);
        }
        if (enrichCheckbox != null && enrichCheckbox.visible && enrichCheckbox.isHovered()) {
            graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.transformer.toggle_enrich"), mouseX, mouseY);
        }
        if (soulAssemblyCheckbox != null && soulAssemblyCheckbox.visible && soulAssemblyCheckbox.isHovered()) {
            graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.transformer.toggle_soul_assembly"), mouseX, mouseY);
        }
        if (prioritizeExuviaCheckbox != null && prioritizeExuviaCheckbox.visible && prioritizeExuviaCheckbox.isHovered()) {
            graphics.renderTooltip(this.font, List.of(
                    Component.translatable("gui.elemenix.transformer.toggle_prioritize_exuvia"),
                    Component.translatable("gui.elemenix.transformer.toggle_prioritize_exuvia_hint").withColor(Palette.GRAY_LIGHT)
            ), Optional.empty(), mouseX, mouseY);
        }
        renderEmptySlotHints(graphics, mouseX, mouseY);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    private void renderEmptySlotHints(GuiGraphics graphics, int mouseX, int mouseY) {
        Slot slot = this.getSlotUnderMouse();
        if (slot instanceof HintSlot hintSlot && !slot.hasItem()) {
            graphics.renderTooltip(this.font, hintSlot.getHint(), mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int titleWidth = this.font.width(this.title);
        int centeredX = (this.imageWidth - titleWidth) / 2;
        graphics.drawString(this.font, this.title, centeredX, TITLE_Y, Palette.TEXT_COMMON, false);
        if (menu.getMode() == TransformerBlockEntity.MODE_SPECIAL) {
            TransformerSpecialPage page = menu.getSpecialPage();
            TransformerPageRenderer renderer = page != null ? TransformerPageRenderers.get(page.getId()) : null;
            if (renderer != null && renderer.showsInventoryLabel()) {
                graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX,
                        INVENTORY_LABEL_Y_SPECIAL, Palette.TEXT_COMMON, false);
            }
        }
    }

    private void renderElemenixValues(GuiGraphics graphics, int x, int y) {
        TransformerBlockEntity blockEntity = menu.getBlockEntity();
        if (blockEntity == null) return;

        BlockState blockState = blockEntity.getBlockState();
        if (!(blockState.getBlock() instanceof AbstractTransformerBlock block)) return;

        long inputA = menu.getInputA();
        long inputB = menu.getInputB();
        long outputC = menu.getOutputC();

        String textA = ModUtils.formatNumber(inputA);
        graphics.drawString(this.font, textA, x + 77, y + 26, block.getInputElemenixA().getColor(), false);

        String textB = ModUtils.formatNumber(inputB);
        graphics.drawString(this.font, textB, x + 77, y + 44, block.getInputElemenixB().getColor(), false);

        String textC = ModUtils.formatNumber(outputC);
        graphics.drawString(this.font, textC, x + 77, y + 68, block.getOutputElemenix().getColor(), false);
    }

    @NotNull
    private Component getModeSwitchTooltips() {
        TransformerSpecialPage page = menu.getSpecialPage();
        if (menu.getMode() == TransformerBlockEntity.MODE_SPECIAL) {
            return Component.translatable("mode.elemenix.transformer.transform");
        }
        if (page != null) {
            return page.getDisplayName();
        }
        return Component.translatable("mode.elemenix.transformer.transform");
    }

    private void updateCheckboxVisibility() {
        boolean showToggles = menu.getMode() == TransformerBlockEntity.MODE_TRANSFORMING;
        if (transformCheckbox != null) transformCheckbox.visible = showToggles;
        if (enrichCheckbox != null) enrichCheckbox.visible = showToggles;
        boolean showSoulToggles = menu.getMode() == TransformerBlockEntity.MODE_SPECIAL
                && menu.getSpecialPage() instanceof SoultractingPage;
        if (soulAssemblyCheckbox != null) soulAssemblyCheckbox.visible = showSoulToggles;
        if (prioritizeExuviaCheckbox != null) prioritizeExuviaCheckbox.visible = showSoulToggles;
    }

    private static class ModeSwitchButton extends Button {
        private static final ResourceLocation BUTTON_TEXTURE =
                ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/menu_transferring_button.png");

        private ModeSwitchButton(int x, int y, OnPress onPress) {
            super(x, y, 16, 16, Component.empty(), onPress, Button.DEFAULT_NARRATION);
        }

        @Override
        public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.blit(BUTTON_TEXTURE, getX(), getY(), 0, 0.0f, 0.0f, 16, 16, 16, 16);
            if (isHovered()) {
                graphics.fill(getX(), getY(), getX() + 16, getY() + 16, Palette.HIGHLIGHT);
            }
        }
    }
}
