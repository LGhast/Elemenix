package net.lghast.elemenix.common.system.menu.transformer;

import net.lghast.elemenix.common.content.block.AbstractTransformerBlock;
import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.transformer.TransformerSpecialPage;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.register.system.ModMenus;
import net.lghast.elemenix.register.system.ModTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class TransformerMenu extends AbstractContainerMenu {
    public static final int TRANSFORM_IN_A = 0;
    public static final int TRANSFORM_IN_B = 1;
    public static final int TRANSFORM_OUT = 2;

    private static final int[] SLOT_X_TRANSFORMING = {42, 42, 42};
    private static final int[] SLOT_Y_TRANSFORMING = {21, 40, 63};

    private final TransformerBlockEntity blockEntity;
    private final Player player;
    private final ContainerData data;
    private final ResourceLocation guiTexture;
    private final int playerInvStart;

    @Nullable
    private final TransformerPageMenu specialPageMenu;

    public TransformerMenu(int containerId, Inventory playerInventory, TransformerBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity,
                blockEntity.getTransformerBlock() != null ?
                        blockEntity.getTransformerBlock().getGuiTexture() :
                        getDefaultTexture());
    }

    public TransformerMenu(int containerId, Inventory playerInventory, TransformerBlockEntity blockEntity, ResourceLocation guiTexture) {
        super(ModMenus.TRANSFORMER_MENU.get(), containerId);
        this.blockEntity = blockEntity;
        this.player = playerInventory.player;
        this.guiTexture = guiTexture;
        TransformerSpecialPage specialPage = blockEntity.getSpecialPage();
        this.specialPageMenu = specialPage != null ? specialPage.createMenuHandler(this, blockEntity) : null;

        checkContainerSize(blockEntity, 10);

        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> (int) Math.min(blockEntity.getInputA(), Integer.MAX_VALUE);
                    case 1 -> (int) Math.min(blockEntity.getInputB(), Integer.MAX_VALUE);
                    case 2 -> (int) Math.min(blockEntity.getOutputC(), Integer.MAX_VALUE);
                    case 3 -> blockEntity.getMode();
                    case 4 -> specialPageMenu != null ? specialPageMenu.getProgress() : 0;
                    case 5 -> blockEntity.isTransformEnabled() ? 1 : 0;
                    case 6 -> blockEntity.isEnrichEnabled() ? 1 : 0;
                    case 7 -> blockEntity.getSoul();
                    case 8 -> blockEntity.isSoulAssemblyEnabled() ? 1 : 0;
                    case 9 -> blockEntity.isPrioritizeExuvia() ? 1 : 0;
                    default -> 0;
                };
            }
            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> blockEntity.setInputA(value);
                    case 1 -> blockEntity.setInputB(value);
                    case 2 -> blockEntity.setOutputC(value);
                    case 3 -> blockEntity.setMode(value);
                    case 4 -> {
                        if (specialPageMenu != null) specialPageMenu.setProgress(value);
                    }
                    case 5 -> blockEntity.setTransformEnabled(value != 0);
                    case 6 -> blockEntity.setEnrichEnabled(value != 0);
                    case 7 -> blockEntity.setSoul(value);
                    case 8 -> blockEntity.setSoulAssemblyEnabled(value != 0);
                    case 9 -> blockEntity.setPrioritizeExuvia(value != 0);
                }
            }
            @Override
            public int getCount() {
                return 10;
            }
        };
        checkContainerDataCount(data, 10);

        checkContainerDataCount(data, 5);
        addSlots(playerInventory);
        addDataSlots(data);

        this.playerInvStart = this.slots.size() - 36;
        refreshPreview();
    }

    public TransformerBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Nullable
    public TransformerSpecialPage getSpecialPage() {
        return blockEntity.getSpecialPage();
    }

    @Nullable
    public TransformerPageMenu getSpecialPageMenu() {
        return specialPageMenu;
    }

    public ResourceLocation getGuiTexture() {
        return guiTexture;
    }

    public long getInputA() {
        return blockEntity.getInputA();
    }

    public long getInputB() {
        return blockEntity.getInputB();
    }

    public long getOutputC() {
        return blockEntity.getOutputC();
    }

    public int getSoul() {
        return blockEntity.getSoul();
    }

    public ContainerData getData() {
        return data;
    }

    @Override
    public boolean stillValid(Player player) {
        return blockEntity.stillValid(player);
    }

    private static ResourceLocation getDefaultTexture() {
        return ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/transformer.png");
    }

    public int getPageCount() {
        AbstractTransformerBlock block = blockEntity.getTransformerBlock();
        return block != null ? block.getPageCount() : 1;
    }

    public int getMode() {
        int mode = blockEntity.getMode();
        int pageCount = getPageCount();
        return mode >= 0 && mode < pageCount ? mode : TransformerBlockEntity.MODE_TRANSFORMING;
    }

    public boolean isTransformEnabled() {
        return blockEntity.isTransformEnabled();
    }

    public boolean isEnrichEnabled() {
        return blockEntity.isEnrichEnabled();
    }

    public void toggleTransform() {
        blockEntity.toggleTransform();
    }

    public void toggleEnrich() {
        blockEntity.toggleEnrich();
    }

    public boolean isSoulAssemblyEnabled() {
        return blockEntity.isSoulAssemblyEnabled();
    }

    public boolean isPrioritizeExuvia() {
        return blockEntity.isPrioritizeExuvia();
    }

    public void toggleSoulAssembly() {
        blockEntity.toggleSoulAssembly();
    }

    public void togglePrioritizeExuvia() {
        blockEntity.togglePrioritizeExuvia();
    }

    public void switchPage(int page) {
        if (page < 0 || page >= getPageCount()) return;
        if (blockEntity.getMode() == page) return;
        blockEntity.setMode(page);
        if (page == TransformerBlockEntity.MODE_SPECIAL) {
            TransformerSpecialPage specialPage = blockEntity.getSpecialPage();
            if (specialPage != null) {
                specialPage.onActivated(blockEntity);
            }
        }
        refreshPreview();
        broadcastChanges();
    }

    private void refreshPreview() {
        if (specialPageMenu != null) {
            specialPageMenu.refreshPreview();
        }
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == blockEntity && player != null && !player.level().isClientSide) {
            refreshPreview();
        }
    }

    @Override
    public void broadcastChanges() {
        if (player != null && !player.level().isClientSide && specialPageMenu != null
                && specialPageMenu.previewInputsChanged()) {
            specialPageMenu.refreshPreview();
        }
        super.broadcastChanges();
    }

    private void addSlots(Inventory playerInventory) {
        this.addSlot(new Slot(blockEntity, TRANSFORM_IN_A, SLOT_X_TRANSFORMING[0], SLOT_Y_TRANSFORMING[0]) {
            @Override
            public boolean isActive() {
                return getMode() == TransformerBlockEntity.MODE_TRANSFORMING;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                AbstractTransformerBlock block = blockEntity.getTransformerBlock();
                if (block == null) return false;
                if (BaseResolver.isUndeconstructable(stack) || stack.is(ModTags.IGNORED_BY_DECONSTRUCTOR_INPUT)) return false;

                Constituents constituents = BaseResolver.getConstituents(stack);
                return constituents.isPure(block.getInputElemenixA());
            }

            @Override
            public void setChanged() {
                super.setChanged();
                TransformerMenu.this.slotsChanged(blockEntity);
            }
        });

        this.addSlot(new Slot(blockEntity, TRANSFORM_IN_B, SLOT_X_TRANSFORMING[1], SLOT_Y_TRANSFORMING[1]) {
            @Override
            public boolean isActive() {
                return getMode() == TransformerBlockEntity.MODE_TRANSFORMING;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                AbstractTransformerBlock block = blockEntity.getTransformerBlock();
                if (block == null) return false;
                if (BaseResolver.isUndeconstructable(stack) || stack.is(ModTags.IGNORED_BY_DECONSTRUCTOR_INPUT)) return false;

                Constituents constituents = BaseResolver.getConstituents(stack);
                return constituents.isPure(block.getInputElemenixB());
            }

            @Override
            public void setChanged() {
                super.setChanged();
                TransformerMenu.this.slotsChanged(blockEntity);
            }
        });

        this.addSlot(new Slot(blockEntity, TRANSFORM_OUT, SLOT_X_TRANSFORMING[2], SLOT_Y_TRANSFORMING[2]) {
            @Override
            public boolean isActive() {
                return getMode() == TransformerBlockEntity.MODE_TRANSFORMING;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        if (specialPageMenu != null) {
            specialPageMenu.addSlots();
        }

        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 88 + i * 18));
            }
        }

        for (int k = 0; k < 9; ++k) {
            this.addSlot(new Slot(playerInventory, k, 8 + k * 18, 146));
        }
    }

    @Override
    public @NotNull ItemStack quickMoveStack(Player player, int index) {
        if (getMode() == TransformerBlockEntity.MODE_SPECIAL && specialPageMenu != null) {
            return specialPageMenu.quickMoveStack(player, index);
        }

        ItemStack originalStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            originalStack = slotStack.copy();

            boolean moved = false;

            if (index < 3) {
                moved = this.moveItemStackTo(slotStack, playerInvStart, playerInvStart + 36, true);
            } else {
                Slot slotA = this.slots.getFirst();
                if (slotA.mayPlace(slotStack) && !slotA.hasItem()) {
                    moved = this.moveItemStackTo(slotStack, TRANSFORM_IN_A, TRANSFORM_IN_A + 1, false);
                }
                if (!moved) {
                    Slot slotB = this.slots.get(TRANSFORM_IN_B);
                    if (slotB.mayPlace(slotStack) && !slotB.hasItem()) {
                        moved = this.moveItemStackTo(slotStack, TRANSFORM_IN_B, TRANSFORM_IN_B + 1, false);
                    }
                }
                if (!moved) {
                    if (index < playerInvStart + 27) {
                        moved = this.moveItemStackTo(slotStack, playerInvStart + 27, playerInvStart + 36, false);
                    } else {
                        moved = this.moveItemStackTo(slotStack, playerInvStart, playerInvStart + 27, false);
                    }
                }
            }

            if (!moved) {
                return ItemStack.EMPTY;
            }

            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotStack.getCount() == originalStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotStack);
        }

        return originalStack;
    }

    void addPageSlot(Slot slot) {
        this.addSlot(slot);
    }

    boolean movePageStack(ItemStack stack, int start, int end, boolean reverse) {
        return this.moveItemStackTo(stack, start, end, reverse);
    }

    int getPlayerInvStart() {
        return playerInvStart;
    }
}
