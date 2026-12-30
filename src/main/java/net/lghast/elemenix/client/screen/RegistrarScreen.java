package net.lghast.elemenix.client.screen;

import net.lghast.elemenix.client.cache.ClientRegistrarCache;
import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.client.render.ScaledText;
import net.lghast.elemenix.client.screen.registrar.*;
import net.lghast.elemenix.client.screen.widget.SmallCheckbox;
import net.lghast.elemenix.common.system.menu.RegistrarMenu;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.network.registrar.ToggleRegistrarDeveloperModePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

@OnlyIn(Dist.CLIENT)
public class RegistrarScreen extends AbstractContainerScreen<RegistrarMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/memory_registrar.png");
    private static final ResourceLocation SINGLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/memory_registrar_single.png");
    private static final ResourceLocation SINGLE_SIMPLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/memory_registrar_single_simple.png");

    private static final int GUI_WIDTH = 256;
    private static final int GUI_HEIGHT = 200;

    private static final int TITLE_LINE_X1 = 13;
    private static final int TITLE_LINE_X2 = 121;
    private static final int TITLE_LINE_Y = 27;
    private static final float TITLE_SCALE = 1.5f;
    private static final int TITLE_MAX_WIDTH = TITLE_LINE_X2 - TITLE_LINE_X1 - 8;
    private static final int TITLE_COLOR = Palette.BLACK;

    private static final int SEARCH_X = 154;
    private static final int SEARCH_Y = 20;
    private static final int SEARCH_W = 90;
    private static final int SEARCH_H = 12;

    private static final int BTN_W = 7;
    private static final int BTN_H = 9;
    private static final int PREV_BTN_X = 95;
    private static final int NEXT_BTN_X = 155;
    private static final int BTN_Y = 185;

    private static final int CHECK_Y = 6;
    private static final int CHECK_X1 = 198;
    private static final int CHECK_GAP = 12;

    private static final int BACK_BTN_X = 234;
    private static final int BACK_BTN_Y = 6;
    private static final int BACK_BTN_SIZE = 16;

    private EditBox searchBox;
    private SmallCheckbox showUnregisteredCheckbox;
    private SmallCheckbox putUnregisteredLastCheckbox;
    private SmallCheckbox sortByModCheckbox;
    private SmallCheckbox showPotionlikeCheckbox;
    private SmallCheckbox keepSearchCheckbox;
    private SmallCheckbox normalUnanalysableCheckbox;
    private SmallCheckbox strictlyUnanalysableCheckbox;
    private SmallCheckbox commandIgnoredCheckbox;
    private SmallCheckbox spawnEggsCheckbox;
    private int developerFilter = -1;
    private boolean developerMode = false;
    private String pendingEntityTagQuery = null;
    private int lastCacheVersion = -1;
    private boolean lastReady;
    private long lastSearchGeneration = Long.MIN_VALUE;
    private Button prevButton;
    private Button nextButton;
    private Button backButton;

    private final RegistrarEntryModel entryModel = new RegistrarEntryModel();
    private final RegistrarGridView gridView = new RegistrarGridView(entryModel);
    private final RegistrarDetailView detailView = new RegistrarDetailView();

    private static class PageButton extends Button {
        private static final ResourceLocation BUTTON_TEXTURE =
                ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/page_button.png");

        private final boolean left;

        private PageButton(int x, int y, boolean left, OnPress onPress) {
            super(x, y, BTN_W, BTN_H, Component.empty(), onPress, Button.DEFAULT_NARRATION);
            this.left = left;
        }

        @Override
        public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int u = left ? 0 : BTN_W;
            graphics.blit(BUTTON_TEXTURE, getX(), getY(), u, 0, BTN_W, BTN_H, BTN_W * 2, BTN_H);
            if (isHovered()) {
                graphics.fill(getX(), getY(), getX() + BTN_W, getY() + BTN_H, Palette.HIGHLIGHT);
            }
        }
    }

    private static class CrossButton extends Button {
        private static final ResourceLocation CROSS_TEXTURE =
                ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/cross_button.png");

        private CrossButton(int x, int y, OnPress onPress) {
            super(x, y, BACK_BTN_SIZE, BACK_BTN_SIZE, Component.empty(), onPress, Button.DEFAULT_NARRATION);
        }

        @Override
        public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.blit(CROSS_TEXTURE, getX(), getY(), 0, 0, BACK_BTN_SIZE, BACK_BTN_SIZE, BACK_BTN_SIZE, BACK_BTN_SIZE);
            if (isHovered()) {
                graphics.fill(getX(), getY(), getX() + BACK_BTN_SIZE, getY() + BACK_BTN_SIZE, Palette.HIGHLIGHT);
            }
        }
    }

    public RegistrarScreen(RegistrarMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
        this.titleLabelY = 10000;
        this.inventoryLabelY = 10000;
    }

    @Override
    protected void init() {
        super.init();

        this.developerMode = ClientRegistrarCache.isDeveloperMode();

        this.searchBox = new EditBox(this.font, leftPos + SEARCH_X, topPos + SEARCH_Y,
                SEARCH_W, SEARCH_H, Component.translatable("gui.elemenix.registrar.search"));
        this.searchBox.setMaxLength(100);
        this.searchBox.setResponder(s -> {
            if (this.keepSearchCheckbox != null && this.keepSearchCheckbox.selected()) {
                ClientRegistrarCache.setRememberedSearch(s);
            }
            refilterEntries();
        });
        this.addRenderableWidget(this.searchBox);

        this.keepSearchCheckbox = new SmallCheckbox(
                leftPos + CHECK_X1 - CHECK_GAP, topPos + CHECK_Y,
                Component.empty(), this.font, ClientRegistrarCache.isKeepSearch(),
                (checkbox, selected) -> {
                    ClientRegistrarCache.setKeepSearch(selected);
                    ClientRegistrarCache.setRememberedSearch(selected ? searchBox.getValue() : "");
                });
        this.showUnregisteredCheckbox = new SmallCheckbox(
                leftPos + CHECK_X1, topPos + CHECK_Y,
                Component.empty(), this.font, ClientRegistrarCache.isShowUnregistered(),
                (checkbox, selected) -> {
                    ClientRegistrarCache.setShowUnregistered(selected);
                    rebuildEntries();
                });
        this.putUnregisteredLastCheckbox = new SmallCheckbox(
                leftPos + CHECK_X1 + CHECK_GAP, topPos + CHECK_Y,
                Component.empty(), this.font, ClientRegistrarCache.isPutUnregisteredLast(),
                (checkbox, selected) -> {
                    ClientRegistrarCache.setPutUnregisteredLast(selected);
                    rebuildEntries();
                });
        this.sortByModCheckbox = new SmallCheckbox(
                leftPos + CHECK_X1 + CHECK_GAP * 2, topPos + CHECK_Y,
                Component.empty(), this.font, ClientRegistrarCache.isSortedByMod(),
                (checkbox, selected) -> {
                    ClientRegistrarCache.setSortedByMod(selected);
                    rebuildEntries();
                });
        this.showPotionlikeCheckbox = new SmallCheckbox(
                leftPos + CHECK_X1 + CHECK_GAP * 3, topPos + CHECK_Y,
                Component.empty(), this.font, ClientRegistrarCache.isPotionlikeShown(),
                (checkbox, selected) -> {
                    ClientRegistrarCache.setPotionlikeShown(selected);
                    rebuildEntries();
                });

        this.normalUnanalysableCheckbox = new SmallCheckbox(
                leftPos + CHECK_X1, topPos + CHECK_Y,
                Component.empty(), this.font, false,
                (checkbox, selected) -> onDeveloperCheckboxClicked(0, selected));
        this.strictlyUnanalysableCheckbox = new SmallCheckbox(
                leftPos + CHECK_X1 + CHECK_GAP, topPos + CHECK_Y,
                Component.empty(), this.font, false,
                (checkbox, selected) -> onDeveloperCheckboxClicked(1, selected));
        this.commandIgnoredCheckbox = new SmallCheckbox(
                leftPos + CHECK_X1 + CHECK_GAP * 2, topPos + CHECK_Y,
                Component.empty(), this.font, false,
                (checkbox, selected) -> onDeveloperCheckboxClicked(2, selected));
        this.spawnEggsCheckbox = new SmallCheckbox(
                leftPos + CHECK_X1 + CHECK_GAP * 3, topPos + CHECK_Y,
                Component.empty(), this.font, false,
                (checkbox, selected) -> onDeveloperCheckboxClicked(3, selected));

        this.addRenderableWidget(this.keepSearchCheckbox);
        this.addRenderableWidget(this.showUnregisteredCheckbox);
        this.addRenderableWidget(this.putUnregisteredLastCheckbox);
        this.addRenderableWidget(this.sortByModCheckbox);
        this.addRenderableWidget(this.showPotionlikeCheckbox);
        this.addRenderableWidget(this.normalUnanalysableCheckbox);
        this.addRenderableWidget(this.strictlyUnanalysableCheckbox);
        this.addRenderableWidget(this.commandIgnoredCheckbox);
        this.addRenderableWidget(this.spawnEggsCheckbox);

        if (ClientRegistrarCache.isKeepSearch()) {
            String remembered = ClientRegistrarCache.getRememberedSearch();
            if (!remembered.isEmpty()) {
                this.searchBox.setValue(remembered);
            }
        }

        this.prevButton = new PageButton(leftPos + PREV_BTN_X, topPos + BTN_Y, true, b -> changePage(-1));
        this.nextButton = new PageButton(leftPos + NEXT_BTN_X, topPos + BTN_Y, false, b -> changePage(1));
        this.addRenderableWidget(this.prevButton);
        this.addRenderableWidget(this.nextButton);

        this.backButton = new CrossButton(leftPos + BACK_BTN_X, topPos + BACK_BTN_Y, b -> {
            detailView.close();
            rebuildEntries();
        });
        this.backButton.visible = false;
        this.addRenderableWidget(this.backButton);

        rebuildEntries();
        this.lastCacheVersion = ClientRegistrarCache.getVersion();
        this.lastReady = BaseResolver.isReady();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        boolean cacheMode = ClientRegistrarCache.isDeveloperMode();
        if (developerMode != cacheMode) {
            developerMode = cacheMode;
            developerFilter = -1;
            syncDeveloperCheckboxes();
            entryModel.resetPage();
            detailView.reset();
            if (searchBox != null && !ClientRegistrarCache.isKeepSearch()) searchBox.setValue("");
            rebuildEntries();
            lastCacheVersion = ClientRegistrarCache.getVersion();
            lastReady = BaseResolver.isReady();
            if (!cacheMode) {
                pendingEntityTagQuery = null;
            } else if (pendingEntityTagQuery != null) {
                String query = pendingEntityTagQuery;
                pendingEntityTagQuery = null;
                developerFilter = 3;
                syncDeveloperCheckboxes();
                if (searchBox != null) searchBox.setValue(query);
                rebuildEntries();
            }
            return;
        }

        int cacheVersion = ClientRegistrarCache.getVersion();
        boolean ready = BaseResolver.isReady();
        if (lastCacheVersion != cacheVersion || lastReady != ready) {
            lastCacheVersion = cacheVersion;
            lastReady = ready;
            rebuildEntries();
        }

        long generation = BaseResolver.getGeneration();
        if (generation != lastSearchGeneration) {
            lastSearchGeneration = generation;
            if (searchBox != null && !searchBox.getValue().isBlank()) {
                refilterEntries();
            }
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && !detailView.isEmpty()) {
            detailView.close();
            rebuildEntries();
            return true;
        }
        if (this.searchBox != null && this.searchBox.isFocused()) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                if ("*lg".equals(this.searchBox.getValue().trim())) {
                    toggleDeveloperMode();
                    return true;
                }
            }
            this.searchBox.keyPressed(keyCode, scanCode, modifiers);
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_TAB) {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void toggleDeveloperMode() {
        if (!ClientRegistrarCache.isKeepSearch() || "*lg".equals(this.searchBox.getValue().trim())) {
            this.searchBox.setValue("");
        }
        PacketDistributor.sendToServer(new ToggleRegistrarDeveloperModePayload());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (detailView.isEmpty()) {
            int index = gridView.getHoveredIndex(leftPos, topPos, (int) mouseX, (int) mouseY);
            if (index >= 0 && index < entryModel.getEntries().size()) {
                RegistrarEntry entry = entryModel.getEntries().get(index);
                if (entry.registered()) {
                    detailView.open(entry.stack());
                    return true;
                }
            }
        } else if (button == 0) {
            int mx = (int) mouseX;
            int my = (int) mouseY;
            if (detailView.isSourceHovered(leftPos, topPos, mx, my)) {
                String namespace = BuiltInRegistries.ITEM.getKey(detailView.getStack().getItem()).getNamespace();
                jumpToFilter("@" + namespace);
                return true;
            }
            RegistrarTagInfo tag = detailView.getHoveredTag(leftPos, topPos, mx, my);
            if (tag != null) {
                if (tag.entity()) {
                    searchEntityTag(tag.tag());
                } else {
                    jumpToFilter("##" + tag.tag());
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void searchEntityTag(ResourceLocation tag) {
        if (Minecraft.getInstance().player == null || !ModUtils.isDeveloper(Minecraft.getInstance().player)) {
            return;
        }
        String query = "##" + tag;
        if (!developerMode) {
            pendingEntityTagQuery = query;
            PacketDistributor.sendToServer(new ToggleRegistrarDeveloperModePayload());
            return;
        }
        developerFilter = 3;
        syncDeveloperCheckboxes();
        jumpToFilter(query);
    }

    private void jumpToFilter(String query) {
        detailView.reset();
        entryModel.resetPage();
        searchBox.setValue(query);
        rebuildEntries();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int mx = (int) mouseX;
        int my = (int) mouseY;

        if (detailView.isEmpty()) {
            if (gridView.isOverGrid(leftPos, topPos, mx, my) && entryModel.getTotalPages() > 1) {
                if (scrollY > 0) {
                    changePage(-1);
                } else if (scrollY < 0) {
                    changePage(1);
                }
                return true;
            }
        } else if (detailView.mouseScrolled(leftPos, topPos, mouseX, mouseY, scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void rebuildEntries() {
        entryModel.rebuild(currentEntryOptions(), searchBox == null ? "" : searchBox.getValue());
        lastSearchGeneration = BaseResolver.getGeneration();
        updateButtonStates();
    }

    private void refilterEntries() {
        entryModel.refilter(searchBox == null ? "" : searchBox.getValue(), developerMode);
        lastSearchGeneration = BaseResolver.getGeneration();
        updateButtonStates();
    }

    private RegistrarEntryOptions currentEntryOptions() {
        return new RegistrarEntryOptions(
                developerMode,
                developerFilter,
                showUnregisteredCheckbox != null && showUnregisteredCheckbox.selected(),
                showPotionlikeCheckbox != null && showPotionlikeCheckbox.selected(),
                sortByModCheckbox != null && sortByModCheckbox.selected(),
                putUnregisteredLastCheckbox != null && putUnregisteredLastCheckbox.selected()
        );
    }

    private void onDeveloperCheckboxClicked(int filter, boolean selected) {
        developerFilter = selected ? filter : -1;
        syncDeveloperCheckboxes();
        rebuildEntries();
    }

    private void syncDeveloperCheckboxes() {
        if (normalUnanalysableCheckbox == null) return;
        normalUnanalysableCheckbox.setSelected(developerFilter == 0);
        strictlyUnanalysableCheckbox.setSelected(developerFilter == 1);
        commandIgnoredCheckbox.setSelected(developerFilter == 2);
        spawnEggsCheckbox.setSelected(developerFilter == 3);
    }

    private void changePage(int delta) {
        entryModel.changePage(delta);
        updateButtonStates();
    }

    private void updateButtonStates() {
        if (prevButton != null && nextButton != null) {
            boolean multiplePages = entryModel.getTotalPages() > 1;
            prevButton.active = multiplePages;
            nextButton.active = multiplePages;
        }
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        if (detailView.isEmpty()) {
            graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
            gridView.renderGrid(graphics, leftPos, topPos, mouseX, mouseY);
        } else {
            ResourceLocation texture = detailView.hasIcons() ? SINGLE_TEXTURE : SINGLE_SIMPLE_TEXTURE;
            graphics.blit(texture, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        updateWidgetsVisibility();
        super.render(graphics, mouseX, mouseY, partialTick);
        if (detailView.isEmpty()) {
            renderTitle(graphics);
            gridView.renderPageNumber(graphics, leftPos, topPos, mouseX, mouseY, searchBox.getValue(), developerMode);
            renderSearchHint(graphics);
            renderCheckboxTooltips(graphics, mouseX, mouseY);
            this.renderTooltip(graphics, mouseX, mouseY);
            gridView.renderGridTooltip(graphics, leftPos, topPos, mouseX, mouseY);
        } else {
            renderTitle(graphics);
            detailView.render(graphics, leftPos, topPos, mouseX, mouseY);
            if (backButton.isHovered()) {
                graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.registrar.back"), mouseX, mouseY);
            }
        }
    }

    private void renderTitle(GuiGraphics graphics) {
        String title = this.title.getString();
        float scale = Math.min(TITLE_SCALE, (float) TITLE_MAX_WIDTH / this.font.width(title));
        int centerX = leftPos + (TITLE_LINE_X1 + TITLE_LINE_X2) / 2;
        int top = topPos + TITLE_LINE_Y - Math.round(this.font.lineHeight * scale);
        ScaledText.renderCentered(graphics, this.font, title, scale, centerX, top, TITLE_COLOR, false);
    }

    private void renderSearchHint(GuiGraphics graphics) {
        if (searchBox.getValue().isEmpty() && !searchBox.isFocused()) {
            graphics.drawString(this.font,
                    Component.translatable("gui.elemenix.registrar.search"),
                    leftPos + SEARCH_X + 4, topPos + SEARCH_Y + 2, Palette.TEXT_SEARCH, false);
        }
    }

    private void renderCheckboxTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (keepSearchCheckbox.isHovered()) {
            graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.registrar.keep_search"), mouseX, mouseY);
            return;
        }
        if (developerMode) {
            if (normalUnanalysableCheckbox.isHovered()) {
                graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.registrar.dev_normal_unanalysable"), mouseX, mouseY);
            } else if (strictlyUnanalysableCheckbox.isHovered()) {
                graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.registrar.dev_strictly_unanalysable"), mouseX, mouseY);
            } else if (commandIgnoredCheckbox.isHovered()) {
                graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.registrar.dev_command_ignored"), mouseX, mouseY);
            } else if (spawnEggsCheckbox.isHovered()) {
                graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.registrar.dev_spawn_eggs"), mouseX, mouseY);
            }
            return;
        }
        if (showUnregisteredCheckbox.isHovered()) {
            graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.registrar.show_unregistered"), mouseX, mouseY);
        } else if (putUnregisteredLastCheckbox.isHovered()) {
            graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.registrar.put_unregistered_last"), mouseX, mouseY);
        } else if (sortByModCheckbox.isHovered()) {
            graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.registrar.sort_by_mod"), mouseX, mouseY);
        } else if (showPotionlikeCheckbox.isHovered()) {
            graphics.renderTooltip(this.font, Component.translatable("gui.elemenix.registrar.show_potions"), mouseX, mouseY);
        }
    }

    private void updateWidgetsVisibility() {
        boolean list = detailView.isEmpty();
        searchBox.visible = list;
        keepSearchCheckbox.visible = list;
        showUnregisteredCheckbox.visible = list && !developerMode;
        putUnregisteredLastCheckbox.visible = list && !developerMode;
        sortByModCheckbox.visible = list && !developerMode;
        showPotionlikeCheckbox.visible = list && !developerMode;
        normalUnanalysableCheckbox.visible = list && developerMode;
        strictlyUnanalysableCheckbox.visible = list && developerMode;
        commandIgnoredCheckbox.visible = list && developerMode;
        spawnEggsCheckbox.visible = list && developerMode;
        prevButton.visible = list;
        nextButton.visible = list;
        backButton.visible = !list;
    }
}
