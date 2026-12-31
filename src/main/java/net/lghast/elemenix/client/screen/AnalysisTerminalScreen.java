package net.lghast.elemenix.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.lghast.elemenix.client.misc.ModKeyBindings;
import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.client.render.ItemIconRenderer;
import net.lghast.elemenix.client.render.ScaledText;
import net.lghast.elemenix.client.search.SearchQuery;
import net.lghast.elemenix.client.screen.widget.SmallCheckbox;
import net.lghast.elemenix.common.content.item.MemorizerItem;
import net.lghast.elemenix.common.content.item.WitchcraftMemorizerItem;
import net.lghast.elemenix.common.system.datacomponent.ItemMemories;
import net.lghast.elemenix.common.system.datacomponent.PotionMemories;
import net.lghast.elemenix.common.system.menu.AnalysisTerminalMenu;
import net.lghast.elemenix.compat.jech.JechCompat;
import net.lghast.elemenix.core.operation.PotionStackHelper;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.network.terminal.TerminalCarriedDeconstructPayload;
import net.lghast.elemenix.network.terminal.TerminalMemorizerSelectPayload;
import net.lghast.elemenix.network.terminal.TerminalFlagsPayload;
import net.lghast.elemenix.network.terminal.TerminalPotionReconstructPayload;
import net.lghast.elemenix.network.terminal.TerminalReconstructPayload;
import net.lghast.elemenix.register.system.ModDataComponents;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.core.data.LongContainerData;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.Elemenix;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.util.*;

@OnlyIn(Dist.CLIENT)
public class AnalysisTerminalScreen extends AbstractContainerScreen<AnalysisTerminalMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/analysis_terminal.png");

    private static final ResourceLocation MEMORIZER_ICON_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/memorizer_icon.png");

    private static final int GUI_WIDTH = 256;
    private static final int GUI_HEIGHT = 227;
    private static final int TITLE_X = 9;
    private static final int TITLE_Y = 7;

    private static final int MEM_NAME_MAX_WIDTH = 60;
    private static final int MEM_AREA_CX = 43;
    private static final int MEM_NAME_Y = 26;
    private static final int MEM_ICON_X = 35;
    private static final int MEM_ICON_Y = 39;
    private static final int MEM_ICON_SIZE = 16;
    private static final int MEM_BTN_Y = 62;
    private static final int MEM_BTN_SIZE = 14;
    private static final int PREV_X = 28;
    private static final int NEXT_X = 44;
    private static final int ALL_BTN_X = 23;
    private static final int ALL_BTN_Y = 85;
    private static final int ALL_BTN_W = 40;
    private static final int ALL_BTN_H = 16;

    private static final int SEARCH_X = 141;
    private static final int SEARCH_Y = 4;
    private static final int SEARCH_W = 107;
    private static final int SEARCH_H = 14;
    private static final int GRID_X = 87;
    private static final int GRID_Y = 19;
    private static final int COLS = 8;
    private static final int ROWS = 5;
    private static final int SLOT_SIZE = 18;
    private static final int SCROLL_X = 236;
    private static final int SCROLL_Y = 20;
    private static final int SCROLL_W = 12;
    private static final int SCROLL_H = 88;
    private static final int MIN_THUMB_HEIGHT = 12;

    private static final float COUNT_SCALE = 0.5f;
    private static final int COUNT_MARGIN_RIGHT = 2;
    private static final int COUNT_MARGIN_BOTTOM = 1;

    private static final int ELEMENIX_ROW1_Y = 118;
    private static final int ELEMENIX_ROW2_Y = 128;
    private static final int ELEMENIX_X0 = 22;
    private static final int ELEMENIX_SPAN = 80;
    private static final int PREVIEW_OFFSET = 4;

    private static final int CHECK_X = 12;
    private static final int CHECK_Y0 = 154;
    private static final int CHECK_GAP = 22;

    private static final Elemenix[][] ESSENCE_ROWS = {
            {Elemenix.ORGANIX, Elemenix.FLUMIX, Elemenix.ENERGIX},
            {Elemenix.TERRIX, Elemenix.METALLIX, Elemenix.ARCANIX}
    };

    private EditBox searchBox;
    private SmallCheckbox deconstructCheckbox;
    private SmallCheckbox memoryCheckbox;
    private SmallCheckbox transferCheckbox;
    private Button prevButton;
    private Button nextButton;
    private Button allButton;

    private int selectedMemorizer = -1;
    private final List<ItemStack> memorizers = new ArrayList<>();
    private final List<ResourceLocation> visibleItems = new ArrayList<>();
    private final List<ResourceLocation> visiblePotions = new ArrayList<>();
    private final List<ItemStack> visibleStacks = new ArrayList<>();
    private Object pinyinSearcher = null;
    private List<ItemStack> pinyinIndexedStacks = null;
    private boolean visibleCacheValid = false;
    private int cachedSelectedMemorizer = Integer.MIN_VALUE;
    private String cachedQuery = null;
    private Object[] cachedMemoryComponents = new Object[0];
    private long cachedGeneration = Long.MIN_VALUE;
    private int scrollOffset = 0;
    private boolean scrollbarDragging = false;
    private String[] countTexts = new String[0];
    private final long[] countTextsStorage = new long[6];
    private int countTextsVersion = -1;
    private int countTextsScroll = -1;
    private long countTextsGeneration = Long.MIN_VALUE;
    private int visibleVersion = 0;

    public AnalysisTerminalScreen(AnalysisTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
        this.titleLabelX = TITLE_X;
        this.titleLabelY = TITLE_Y;
        this.inventoryLabelY = 10000;
    }

    @Override
    protected void init() {
        super.init();

        this.searchBox = new EditBox(this.font, leftPos + SEARCH_X, topPos + SEARCH_Y,
                SEARCH_W, SEARCH_H, Component.translatable("gui.elemenix.analysis_terminal.search"));
        this.searchBox.setMaxLength(100);
        this.searchBox.setResponder(s -> {
            updateVisibleItems();
            clampScroll();
        });
        this.addRenderableWidget(this.searchBox);

        this.deconstructCheckbox = new SmallCheckbox(
                leftPos + CHECK_X, topPos + CHECK_Y0,
                Component.translatable("gui.elemenix.analysis_terminal.enable_deconstruct"),
                this.font, true,
                (checkbox, selected) -> {
                    updateCheckboxLockStates();
                    sendFlags();
                });
        this.memoryCheckbox = new SmallCheckbox(
                leftPos + CHECK_X, topPos + CHECK_Y0 + CHECK_GAP,
                Component.translatable("gui.elemenix.analysis_terminal.allow_memory"),
                this.font, false,
                (checkbox, selected) -> sendFlags());
        this.transferCheckbox = new SmallCheckbox(
                leftPos + CHECK_X, topPos + CHECK_Y0 + CHECK_GAP * 2,
                Component.translatable("gui.elemenix.analysis_terminal.allow_transfer"),
                this.font, false,
                (checkbox, selected) -> sendFlags());
        this.addRenderableWidget(this.deconstructCheckbox);
        this.addRenderableWidget(this.memoryCheckbox);
        this.addRenderableWidget(this.transferCheckbox);
        updateCheckboxLockStates();
        sendFlags();

        this.prevButton = Button.builder(Component.literal("←"), b -> pressPrev())
                .bounds(leftPos + PREV_X, topPos + MEM_BTN_Y, MEM_BTN_SIZE, MEM_BTN_SIZE).build();
        this.nextButton = Button.builder(Component.literal("→"), b -> pressNext())
                .bounds(leftPos + NEXT_X, topPos + MEM_BTN_Y, MEM_BTN_SIZE, MEM_BTN_SIZE).build();
        this.allButton = Button.builder(Component.translatable("gui.elemenix.all"),
                        b -> selectMemorizer(-1))
                .bounds(leftPos + ALL_BTN_X, topPos + ALL_BTN_Y, ALL_BTN_W, ALL_BTN_H).build();
        this.addRenderableWidget(this.prevButton);
        this.addRenderableWidget(this.nextButton);
        this.addRenderableWidget(this.allButton);

        updateLists();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.searchBox != null && this.searchBox.isFocused()) {
            this.searchBox.keyPressed(keyCode, scanCode, modifiers);

            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_TAB) {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
            return true;
        }
        if (ModKeyBindings.OPEN_INSTRUMENTS.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))) {
            if (InstrumentOptionsScreen.openFromScreen(this)) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void updateCheckboxLockStates() {
        boolean deconstructEnabled = deconstructCheckbox.selected();
        memoryCheckbox.active = deconstructEnabled;
        transferCheckbox.active = deconstructEnabled;
    }

    private void updateLists() {
        memorizers.clear();
        for (int i = 0; i < 18; i++) {
            ItemStack stack = menu.getBoxItem(i);
            if (stack.getItem() instanceof MemorizerItem || stack.getItem() instanceof WitchcraftMemorizerItem) {
                memorizers.add(stack);
            }
        }
        if (selectedMemorizer >= memorizers.size()) {
            selectedMemorizer = -1;
        }
        updateVisibleItems();
        updateButtonStates();
    }

    private void updateVisibleItems() {
        String rawQuery = searchBox.getValue().trim();
        String query = rawQuery.toLowerCase(Locale.ROOT);

        if (visibleCacheValid && selectedMemorizer == cachedSelectedMemorizer
                && query.equals(cachedQuery) && sameMemoryComponents()
                && BaseResolver.getGeneration() == cachedGeneration) {
            return;
        }

        List<ResourceLocation> fullItemIds = new ArrayList<>();
        List<ResourceLocation> fullPotionIds = new ArrayList<>();
        List<ItemStack> fullStacks = new ArrayList<>();

        collectVisible(fullItemIds, fullPotionIds, fullStacks);

        visibleItems.clear();
        visiblePotions.clear();
        SearchQuery search = SearchQuery.parse(rawQuery);
        if (search.isEmpty()) {
            visibleItems.addAll(fullItemIds);
            visiblePotions.addAll(fullPotionIds);
            pinyinSearcher = null;
            pinyinIndexedStacks = null;
            cacheVisibleState(query);
            clampScroll();
            return;
        }

        if (search.hasName() && JechCompat.isAvailable()) {
            ensurePinyinIndex(fullStacks);
            Set<Object> matched = JechCompat.searchValues(pinyinSearcher, search.name());
            if (matched != null && !matched.isEmpty()) {
                for (int i = 0; i < fullStacks.size(); i++) {
                    if (matched.contains(i) && search.matchesFilters(fullStacks.get(i))) {
                        visibleItems.add(fullItemIds.get(i));
                        visiblePotions.add(fullPotionIds.get(i));
                    }
                }
                cacheVisibleState(query);
                clampScroll();
                return;
            }
        }

        boolean nameSearch = search.hasName();
        for (int i = 0; i < fullStacks.size(); i++) {
            ItemStack stack = fullStacks.get(i);
            if (!search.matchesFilters(stack)) continue;
            if (nameSearch && search.mismatchesName(stack)) continue;
            visibleItems.add(fullItemIds.get(i));
            visiblePotions.add(fullPotionIds.get(i));
        }
        cacheVisibleState(query);
        clampScroll();
    }

    private void rebuildVisibleStacks() {
        visibleStacks.clear();
        for (int i = 0; i < visibleItems.size(); i++) {
            ResourceLocation potionId = visiblePotions.get(i);
                ItemStack stack = potionId != null
                        ? PotionStackHelper.createOrPlain(visibleItems.get(i), potionId)
                        : new ItemStack(BuiltInRegistries.ITEM.get(visibleItems.get(i)));
            visibleStacks.add(stack);
        }
    }

    private void cacheVisibleState(String query) {
        rebuildVisibleStacks();
        cachedSelectedMemorizer = selectedMemorizer;
        cachedQuery = query;
        cachedMemoryComponents = new Object[memorizers.size()];
        cachedGeneration = BaseResolver.getGeneration();
        for (int i = 0; i < memorizers.size(); i++) {
            cachedMemoryComponents[i] = memoryComponent(memorizers.get(i));
        }
        visibleCacheValid = true;
        visibleVersion++;
    }

    private boolean sameMemoryComponents() {
        if (cachedMemoryComponents.length != memorizers.size()) return false;
        for (int i = 0; i < memorizers.size(); i++) {
            if (cachedMemoryComponents[i] != memoryComponent(memorizers.get(i))) return false;
        }
        return true;
    }

    private static Object memoryComponent(ItemStack memorizer) {
        return memorizer.getItem() instanceof WitchcraftMemorizerItem
                ? memorizer.get(ModDataComponents.POTION_MEMORIES.get())
                : memorizer.get(ModDataComponents.ITEM_MEMORIES.get());
    }

    private void collectVisible(List<ResourceLocation> itemIds, List<ResourceLocation> potionIds, List<ItemStack> stacks) {
        if (selectedMemorizer >= 0 && selectedMemorizer < memorizers.size()) {
            ItemStack memorizer = memorizers.get(selectedMemorizer);
            if (memorizer.getItem() instanceof WitchcraftMemorizerItem) {
                for (PotionMemories.Entry entry : WitchcraftMemorizerItem.getOrCreateMemories(memorizer).entries()) {
                    itemIds.add(entry.itemId());
                    potionIds.add(entry.potionId());
                stacks.add(PotionStackHelper.createOrPlain(entry.itemId(), entry.potionId()));
                }
            } else {
                for (ResourceLocation id : MemorizerItem.getOrCreateMemories(memorizer).memories()) {
                    itemIds.add(id);
                    potionIds.add(null);
                    stacks.add(new ItemStack(BuiltInRegistries.ITEM.get(id)));
                }
            }
            return;
        }

        LinkedHashSet<ResourceLocation> mergedItems = new LinkedHashSet<>();
        LinkedHashSet<PotionMemories.Entry> mergedPotions = new LinkedHashSet<>();
        for (ItemStack memorizer : memorizers) {
            if (memorizer.getItem() instanceof WitchcraftMemorizerItem) {
                mergedPotions.addAll(WitchcraftMemorizerItem.getOrCreateMemories(memorizer).entries());
            } else {
                mergedItems.addAll(MemorizerItem.getOrCreateMemories(memorizer).memories());
            }
        }

        for (ResourceLocation id : mergedItems) {
            itemIds.add(id);
            potionIds.add(null);
            stacks.add(new ItemStack(BuiltInRegistries.ITEM.get(id)));
        }

        for (PotionMemories.Entry entry : mergedPotions) {
            itemIds.add(entry.itemId());
            potionIds.add(entry.potionId());
                stacks.add(PotionStackHelper.createOrPlain(entry.itemId(), entry.potionId()));
        }
    }

    private void ensurePinyinIndex(List<ItemStack> fullStacks) {
        if (pinyinSearcher != null && pinyinIndexedStacks != null && sameStacks(pinyinIndexedStacks, fullStacks)) {
            return;
        }

        pinyinSearcher = JechCompat.createSearcher();
        pinyinIndexedStacks = new ArrayList<>(fullStacks);
        if (pinyinSearcher == null) return;

        for (int i = 0; i < fullStacks.size(); i++) {
            ItemStack stack = fullStacks.get(i);
            if (!stack.isEmpty()) {
                JechCompat.putEntry(pinyinSearcher, stack.getHoverName().getString(), i);
            }
        }
    }

    private static boolean sameStacks(List<ItemStack> first, List<ItemStack> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int i = 0; i < first.size(); i++) {
            if (!ItemStack.matches(first.get(i), second.get(i))) {
                return false;
            }
        }
        return true;
    }

    private ItemStack getVisibleStack(int index) {
        if (index < 0 || index >= visibleStacks.size()) {
            return ItemStack.EMPTY;
        }
        return visibleStacks.get(index);
    }

    private void updateButtonStates() {
        if (prevButton == null) {
            return;
        }
        boolean hasMemorizers = !memorizers.isEmpty();
        prevButton.active = hasMemorizers;
        nextButton.active = hasMemorizers;
        allButton.active = selectedMemorizer != -1;
    }

    private void selectMemorizer(int index) {
        this.selectedMemorizer = index;
        PacketDistributor.sendToServer(new TerminalMemorizerSelectPayload(index));
        updateLists();
    }

    private void pressPrev() {
        int count = memorizers.size();
        if (count == 0) {
            return;
        }
        selectMemorizer(selectedMemorizer < 0 ? count - 1 : (selectedMemorizer - 1 + count) % count);
    }

    private void pressNext() {
        int count = memorizers.size();
        if (count == 0) {
            return;
        }
        selectMemorizer(selectedMemorizer < 0 ? 0 : (selectedMemorizer + 1) % count);
    }

    private void sendFlags() {
        PacketDistributor.sendToServer(new TerminalFlagsPayload(
                deconstructCheckbox.selected(),
                memoryCheckbox.selected(),
                transferCheckbox.selected()));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        renderGrid(graphics, mouseX, mouseY);
        renderScrollbar(graphics);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!visibleCacheValid) {
            updateLists();
        }
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderMemoryInfo(graphics);
        renderElemenixValues(graphics);
        renderPreviews(graphics, mouseX, mouseY);
        renderSearchHint(graphics);
        this.renderTooltip(graphics, mouseX, mouseY);
        renderGridTooltip(graphics, mouseX, mouseY);
        renderMemorizerTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateLists();
        refreshCountTexts();
    }

    private void renderMemoryInfo(GuiGraphics graphics) {
        String name;
        int nameColor = Palette.WHITE;
        if (selectedMemorizer >= 0 && selectedMemorizer < memorizers.size()) {
            ItemStack memorizer = memorizers.get(selectedMemorizer);
            name = memorizer.getHoverName().getString();
            boolean readonly = memorizer.getItem() instanceof WitchcraftMemorizerItem
                    ? WitchcraftMemorizerItem.isReadonly(memorizer)
                    : MemorizerItem.isReadonly(memorizer);
            if (readonly) {
                nameColor = Palette.AMBER;
            }
        } else {
            name = Component.translatable("gui.elemenix.analysis_terminal.all_memorizers").getString();
        }

        ScaledText.Fit fit = ScaledText.Fit.of(this.font, name, MEM_NAME_MAX_WIDTH, 0);
        ScaledText.renderCentered(graphics, this.font, fit, leftPos + MEM_AREA_CX, topPos + MEM_NAME_Y, nameColor, false);

        if (selectedMemorizer >= 0 && selectedMemorizer < memorizers.size()) {
            graphics.renderItem(memorizers.get(selectedMemorizer), leftPos + MEM_ICON_X, topPos + MEM_ICON_Y);
        } else {
            graphics.blit(MEMORIZER_ICON_TEXTURE,
                    leftPos + MEM_ICON_X, topPos + MEM_ICON_Y,
                    0, 0.0f, 0.0f, 16, 16, 16, 16);
        }
    }

    private void renderElemenixValues(GuiGraphics graphics) {
        LongContainerData containerData = menu.getLongContainerData();
        for (int row = 0; row < 2; row++) {
            int y = topPos + (row == 0 ? ELEMENIX_ROW1_Y : ELEMENIX_ROW2_Y);
            for (int col = 0; col < 3; col++) {
                Elemenix type = ESSENCE_ROWS[row][col];
                String text = ModUtils.formatNumber(containerData.getLong(type.getIndex()));
                graphics.drawString(this.font, text,
                        leftPos + ELEMENIX_X0 + col * ELEMENIX_SPAN, y, type.getColor(), false);
            }
        }
    }

    private void renderPreviews(GuiGraphics graphics, int mouseX, int mouseY) {
        if (BaseResolver.isWarmingUp()) return;

        int hovered = getHoveredCell(mouseX, mouseY);
        if (hovered < 0 || hovered >= visibleItems.size()) return;

        ItemStack stack = getVisibleStack(hovered);
        if (stack.isEmpty()) return;

        Constituents required = BaseResolver.getPremiumAppliedConstituents(stack);
        if (required.isUnanalysable()) return;

        LongContainerData containerData = menu.getLongContainerData();
        for (int row = 0; row < 2; row++) {
            int y = topPos + (row == 0 ? ELEMENIX_ROW1_Y : ELEMENIX_ROW2_Y);

            for (int col = 0; col < 3; col++) {
                Elemenix type = ESSENCE_ROWS[row][col];
                long amount = required.get(type);
                if (amount <= 0) continue;

                String valueText = ModUtils.formatNumber(containerData.getLong(type.getIndex()));
                int x = leftPos + ELEMENIX_X0 + col * ELEMENIX_SPAN
                        + this.font.width(valueText) + PREVIEW_OFFSET;
                graphics.drawString(this.font, "-" + ModUtils.formatNumber(amount), x, y, Palette.WARN, false);
            }
        }
    }

    private void renderGrid(GuiGraphics graphics, int mouseX, int mouseY) {
        int hoveredIndex = getHoveredCell(mouseX, mouseY);
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int x = leftPos + GRID_X + col * SLOT_SIZE;
                int y = topPos + GRID_Y + row * SLOT_SIZE;

                int index = (scrollOffset + row) * COLS + col;
                if (index >= visibleItems.size()) {
                    continue;
                }
                ItemStack stack = getVisibleStack(index);
                ItemStack renderStack = stack.isEmpty() ? new ItemStack(Items.BARRIER) : stack;

                if (index == hoveredIndex) {
                    graphics.fill(x + 1, y + 1, x + 1 + 16, y + 1 + 16, Palette.HIGHLIGHT);
                }

                ItemIconRenderer.renderShrunk(graphics, renderStack, x + 1, y + 1);

                if (!stack.isEmpty()) {
                    String countText = countTextFor(index);
                    int color = countText.equals("0") ? Palette.GRAY_LIGHT : Palette.WHITE;
                    int textWidth = (int) (this.font.width(countText) * COUNT_SCALE);
                    int textHeight = (int) (this.font.lineHeight * COUNT_SCALE);
                    int textX = x + SLOT_SIZE - COUNT_MARGIN_RIGHT - textWidth;
                    int textY = y + SLOT_SIZE - COUNT_MARGIN_BOTTOM - textHeight;

                    graphics.pose().pushPose();
                    graphics.pose().translate(0.0F, 0.0F, 200.0F);
                    graphics.pose().translate(textX, textY, 0.0F);
                    graphics.pose().scale(COUNT_SCALE, COUNT_SCALE, 1.0F);
                    graphics.drawString(this.font, countText, 0, 0, color, true);
                    graphics.pose().popPose();
                }
            }
        }
    }

    private String getMaxReconstructableText(ItemStack stack) {
        if (BaseResolver.isUnreconstructable(stack)) {
            return "0";
        }

        Constituents required = BaseResolver.getPremiumAppliedConstituents(stack);
        if (required.isUnanalysable()) {
            return "0";
        }

        LongContainerData containerData = menu.getLongContainerData();
        long max = Long.MAX_VALUE;
        for (Elemenix type : Elemenix.values()) {
            long req = required.get(type);
            if (req > 0) {
                long available = Math.max(0L, containerData.getLong(type.getIndex()));
                max = Math.min(max, available / req);
            }
        }

        if (max > 999) {
            return "999+";
        }
        return String.valueOf(max);
    }

    private void refreshCountTexts() {
        LongContainerData containerData = menu.getLongContainerData();
        long generation = BaseResolver.getGeneration();
        boolean changed = generation != countTextsGeneration
                || visibleVersion != countTextsVersion
                || scrollOffset != countTextsScroll
                || countTexts.length != ROWS * COLS;
        for (int i = 0; i < 6 && !changed; i++) {
            if (containerData.getLong(i) != countTextsStorage[i]) {
                changed = true;
            }
        }
        if (!changed) {
            return;
        }

        countTextsGeneration = generation;
        countTextsVersion = visibleVersion;
        countTextsScroll = scrollOffset;
        for (int i = 0; i < 6; i++) {
            countTextsStorage[i] = containerData.getLong(i);
        }
        countTexts = new String[ROWS * COLS];
        for (int i = 0; i < countTexts.length; i++) {
            int index = scrollOffset * COLS + i;
            ItemStack stack = index < visibleItems.size() ? getVisibleStack(index) : ItemStack.EMPTY;
            countTexts[i] = stack.isEmpty() ? "0" : getMaxReconstructableText(stack);
        }
    }

    private String countTextFor(int index) {
        int local = index - scrollOffset * COLS;
        if (countTextsScroll == scrollOffset && local >= 0 && local < countTexts.length) {
            return countTexts[local];
        }
        ItemStack stack = getVisibleStack(index);
        return stack.isEmpty() ? "0" : getMaxReconstructableText(stack);
    }

    private void renderScrollbar(GuiGraphics graphics) {
        int trackX = leftPos + SCROLL_X;
        int trackY = topPos + SCROLL_Y;
        graphics.fill(trackX, trackY, trackX + SCROLL_W, trackY + SCROLL_H, Palette.SCROLL_BASE_DARK);

        int maxOffset = getMaxOffset();
        int thumbHeight = Math.max(MIN_THUMB_HEIGHT, SCROLL_H * ROWS / getTotalRows());
        int thumbY = maxOffset <= 0
                ? trackY
                : trackY + (SCROLL_H - thumbHeight) * scrollOffset / maxOffset;
        graphics.fill(trackX, thumbY, trackX + SCROLL_W, thumbY + thumbHeight, Palette.SCROLL_BAR_PALE);
    }

    private void renderSearchHint(GuiGraphics graphics) {
        if (searchBox.getValue().isEmpty() && !searchBox.isFocused()) {
            graphics.drawString(this.font,
                    Component.translatable("gui.elemenix.analysis_terminal.search"),
                    leftPos + SEARCH_X + 4, topPos + SEARCH_Y + 3, Palette.TEXT_SEARCH, false);
        }
    }

    private void renderGridTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = getHoveredCell(mouseX, mouseY);
        if (hovered < 0 || hovered >= visibleItems.size()) {
            return;
        }

        ItemStack stack = getVisibleStack(hovered);
        if (stack.isEmpty()) {
            graphics.renderComponentTooltip(this.font, List.of(
                    Component.translatable("gui.elemenix.invalid_item").withColor(Palette.WARN),
                    Component.literal(visibleItems.get(hovered).toString()).withColor(Palette.GRAY_DARK)
            ), mouseX, mouseY);
            return;
        }

        List<Component> tooltip = new ArrayList<>(this.getTooltipFromContainerItem(stack));
        if (!BaseResolver.isWarmingUp() && BaseResolver.isUnreconstructable(stack)) {
            Component warning = Component.translatable("tooltip.elemenix.unreconstructable")
                    .withColor(Palette.WARN);
            String warningText = warning.getString();
            tooltip.removeIf(line -> line.getString().equals(warningText)
                    && line.getStyle().getColor() != null
                    && line.getStyle().getColor().getValue() == (Palette.GRAY_DARK & 0xFFFFFF));
            tooltip.add(warning);
        }
        graphics.renderTooltip(
                this.font,
                tooltip,
                stack.getTooltipImage(),
                stack,
                mouseX,
                mouseY);
    }

    private int getTotalRows() {
        return Math.max(ROWS, (visibleItems.size() + COLS - 1) / COLS);
    }

    private int getMaxOffset() {
        return Math.max(0, getTotalRows() - ROWS);
    }

    private void clampScroll() {
        int maxOffset = getMaxOffset();
        if (scrollOffset > maxOffset) {
            scrollOffset = maxOffset;
        }
        if (scrollOffset < 0) {
            scrollOffset = 0;
        }
    }

    private boolean isOverGrid(int mouseX, int mouseY) {
        return mouseX >= leftPos + GRID_X && mouseX < leftPos + GRID_X + COLS * SLOT_SIZE
                && mouseY >= topPos + GRID_Y && mouseY < topPos + GRID_Y + ROWS * SLOT_SIZE;
    }

    private boolean isOverScrollbar(int mouseX, int mouseY) {
        return mouseX >= leftPos + SCROLL_X && mouseX < leftPos + SCROLL_X + SCROLL_W
                && mouseY >= topPos + SCROLL_Y && mouseY < topPos + SCROLL_Y + SCROLL_H;
    }

    private int getHoveredCell(int mouseX, int mouseY) {
        if (!isOverGrid(mouseX, mouseY)) {
            return -1;
        }
        int col = (mouseX - (leftPos + GRID_X)) / SLOT_SIZE;
        int row = (mouseY - (topPos + GRID_Y)) / SLOT_SIZE;
        int index = (scrollOffset + row) * COLS + col;
        return (index >= 0 && index < visibleItems.size()) ? index : -1;
    }

    private void updateScrollFromMouse(int mouseY) {
        int maxOffset = getMaxOffset();
        if (maxOffset <= 0) {
            scrollOffset = 0;
            return;
        }

        int trackY = topPos + SCROLL_Y;
        int thumbHeight = Math.max(MIN_THUMB_HEIGHT, SCROLL_H * ROWS / getTotalRows());
        double usable = SCROLL_H - thumbHeight;
        double ratio = (mouseY - trackY - thumbHeight / 2.0) / usable;
        scrollOffset = (int) Math.round(Math.max(0.0, Math.min(1.0, ratio)) * maxOffset);
    }

    private boolean isOverMemorizerIcon(int mouseX, int mouseY) {
        return mouseX >= leftPos + MEM_ICON_X && mouseX < leftPos + MEM_ICON_X + MEM_ICON_SIZE
                && mouseY >= topPos + MEM_ICON_Y && mouseY < topPos + MEM_ICON_Y + MEM_ICON_SIZE;
    }

    private void renderMemorizerTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!isOverMemorizerIcon(mouseX, mouseY)) {
            return;
        }
        Component line;
        if (selectedMemorizer >= 0 && selectedMemorizer < memorizers.size()) {
            ItemStack memorizer = memorizers.get(selectedMemorizer);
            if (memorizer.getItem() instanceof WitchcraftMemorizerItem) {
                PotionMemories data = WitchcraftMemorizerItem.getOrCreateMemories(memorizer);
                line = Component.literal(data.entries().size() + "/" + PotionMemories.MAX)
                        .withStyle(data.isFull() ? ChatFormatting.RED : ChatFormatting.GRAY);
            } else {
                ItemMemories itemMemories = MemorizerItem.getOrCreateMemories(memorizer);
                line = Component.literal(itemMemories.memories().size() + "/" + ItemMemories.MAX)
                        .withStyle(itemMemories.isFull() ? ChatFormatting.RED : ChatFormatting.GRAY);
            }
        } else {
            line = Component.translatable("tooltip.elemenix.memorizers", memorizers.size());
        }
        graphics.renderTooltip(this.font, line, mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int mx = (int) mouseX;
        int my = (int) mouseY;
        if (isOverMemorizerIcon(mx, my)) {
            if (scrollY > 0) {
                pressPrev();
            } else if (scrollY < 0) {
                pressNext();
            }
            return true;
        }
        if (isOverGrid(mx, my) || isOverScrollbar(mx, my)) {
            int maxOffset = getMaxOffset();
            if (maxOffset > 0) {
                scrollOffset = Math.max(0, Math.min(maxOffset, scrollOffset - (int) scrollY));
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.searchBox != null && this.searchBox.isFocused() && !this.searchBox.isMouseOver(mouseX, mouseY)) {
            this.setFocused(null);
        }
        if (button == 0 || button == 1) {
            int cell = getHoveredCell((int) mouseX, (int) mouseY);
            if (cell >= 0) {
                if (button == 0) {
                    boolean shift = Screen.hasShiftDown();
                    ResourceLocation potionId = visiblePotions.get(cell);
                    if (potionId != null) {
                        PacketDistributor.sendToServer(
                                new TerminalPotionReconstructPayload(visibleItems.get(cell), potionId, shift));
                    } else {
                        PacketDistributor.sendToServer(
                                new TerminalReconstructPayload(visibleItems.get(cell), shift));
                    }
                    return true;
                }
                if (!menu.getCarried().isEmpty() && deconstructCheckbox.selected()) {
                    PacketDistributor.sendToServer(new TerminalCarriedDeconstructPayload());
                    return true;
                }
            }
        }
        if (button == 0 && isOverScrollbar((int) mouseX, (int) mouseY)) {
            scrollbarDragging = true;
            updateScrollFromMouse((int) mouseY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (scrollbarDragging) {
            updateScrollFromMouse((int) mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && scrollbarDragging) {
            scrollbarDragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
}
