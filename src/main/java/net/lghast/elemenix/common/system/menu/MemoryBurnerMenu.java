package net.lghast.elemenix.common.system.menu;

import net.lghast.elemenix.client.screen.MemoryBurnerMode;
import net.lghast.elemenix.common.content.item.MemorizerItem;
import net.lghast.elemenix.common.content.item.WitchcraftMemorizerItem;
import net.lghast.elemenix.common.system.datacomponent.ItemMemories;
import net.lghast.elemenix.common.system.datacomponent.PotionMemories;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.system.ModDataComponents;
import net.lghast.elemenix.register.system.ModMenus;
import net.lghast.elemenix.register.system.ModStats;
import net.lghast.elemenix.register.system.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ParametersAreNonnullByDefault
public class MemoryBurnerMenu extends AbstractContainerMenu {
    private static final int PRIMARY_SLOT = 0;
    private static final int SECONDARY_SLOT = 1;
    private static final int SLOT_COUNT = 2;

    private static final int PRIMARY_SLOT_X = 22;
    private static final int SECONDARY_SLOT_X = 58;
    private static final int SLOT_Y = 33;

    private final Container memoryBurnerContainer;
    private final ContainerData data;
    private MemoryBurnerMode currentMode = MemoryBurnerMode.MOVE_UP;
    private boolean primaryChanged = false;
    private ItemStack lastPrimaryStack = ItemStack.EMPTY;
    private boolean isInternalOperation = false;
    private final Player player;

    public MemoryBurnerMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(SLOT_COUNT), new SimpleContainerData(2));
    }

    public MemoryBurnerMenu(int containerId, Inventory playerInventory, Container memoryBurnerContainer, ContainerData data) {
        super(ModMenus.MEMORY_BURNER_MENU.get(), containerId);
        this.memoryBurnerContainer = memoryBurnerContainer;
        this.data = data;
        this.player = playerInventory.player;

        checkContainerSize(memoryBurnerContainer, SLOT_COUNT);
        checkContainerDataCount(data, 2);

        this.addSlot(new Slot(memoryBurnerContainer, PRIMARY_SLOT, PRIMARY_SLOT_X, SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                if (!stack.is(ModTags.MEMORIZER_SLOT_PLACEABLE)) return false;
                if (stack.getItem() instanceof MemorizerItem) return !MemorizerItem.isReadonly(stack);
                if (stack.getItem() instanceof WitchcraftMemorizerItem) return !WitchcraftMemorizerItem.isReadonly(stack);
                return true;
            }

            @Override
            public void setChanged() {
                super.setChanged();
                ItemStack current = getItem();

                if (!isInternalOperation && !ItemStack.matches(lastPrimaryStack, current)) {
                    primaryChanged = true;
                    lastPrimaryStack = current.copy();
                }
            }
        });

        this.addSlot(new Slot(memoryBurnerContainer, SECONDARY_SLOT, SECONDARY_SLOT_X, SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModTags.MEMORIZER_SLOT_PLACEABLE);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 89 + j * 18, 117 + i * 18));
            }
        }

        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(playerInventory, i, 89 + i * 18, 175));
        }

        this.addDataSlots(data);
        data.set(0, currentMode.ordinal());
    }

    public void cycleMode() {
        MemoryBurnerMode[] modes = MemoryBurnerMode.values();
        currentMode = modes[(currentMode.ordinal() + 1) % modes.length];
        data.set(0, currentMode.ordinal());
        broadcastChanges();
    }

    public MemoryBurnerMode getMode() {
        return MemoryBurnerMode.values()[data.get(0)];
    }

    public ItemStack getPrimaryMemorizer() {
        return memoryBurnerContainer.getItem(PRIMARY_SLOT);
    }

    public ItemStack getSecondaryMemorizer() {
        return memoryBurnerContainer.getItem(SECONDARY_SLOT);
    }

    public List<ResourceLocation> getPrimaryMemories() {
        ItemStack memorizer = getPrimaryMemorizer();
        if (memorizer.is(ModItems.ELEMENIC_MEMORIZER)) {
            return MemorizerItem.getOrCreateMemories(memorizer).memories();
        }
        return new ArrayList<>();
    }

    public boolean isPrimaryPotionMemorizer() {
        return getPrimaryMemorizer().is(ModItems.WITCHCRAFT_MEMORIZER);
    }

    private boolean isInvalidMemorizer(ItemStack stack) {
        return !stack.is(ModItems.ELEMENIC_MEMORIZER) && !stack.is(ModItems.WITCHCRAFT_MEMORIZER);
    }

    public List<PotionMemories.Entry> getPrimaryPotionMemories() {
        ItemStack memorizer = getPrimaryMemorizer();
        if (memorizer.is(ModItems.WITCHCRAFT_MEMORIZER)) {
            return WitchcraftMemorizerItem.getOrCreateMemories(memorizer).entries();
        }
        return new ArrayList<>();
    }

    public ItemStack getMemoryItemStack(int index) {
        if (isPrimaryPotionMemorizer()) {
            List<PotionMemories.Entry> entries = getPrimaryPotionMemories();
            if (index >= 0 && index < entries.size()) {
                return createPotionStack(entries.get(index));
            }
            return ItemStack.EMPTY;
        }
        List<ResourceLocation> memories = getPrimaryMemories();
        if (index >= 0 && index < memories.size()) {
            return new ItemStack(BuiltInRegistries.ITEM.get(memories.get(index)));
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack createPotionStack(PotionMemories.Entry entry) {
        Item item = BuiltInRegistries.ITEM.get(entry.itemId());
        var holder = BuiltInRegistries.POTION.getHolder(ResourceKey.create(Registries.POTION, entry.potionId()));
        return holder.map(p -> PotionContents.createItemStack(item, p)).orElseGet(() -> new ItemStack(item));
    }

    public boolean isMemorizerMismatched() {
        ItemStack primary = getPrimaryMemorizer();
        ItemStack secondary = getSecondaryMemorizer();
        if (primary.isEmpty() || secondary.isEmpty()) {
            return false;
        }
        return primary.is(ModItems.WITCHCRAFT_MEMORIZER) != secondary.is(ModItems.WITCHCRAFT_MEMORIZER);
    }

    public void moveItem(int index, int direction) {
        isInternalOperation = true;
        try {
            ItemStack primary = getPrimaryMemorizer();
            if (primary.isEmpty() || isInvalidMemorizer(primary)) return;

            if (isPrimaryPotionMemorizer()) {
                moveEntry(primary, index, direction, POTION_EDITOR);
            } else {
                moveEntry(primary, index, direction, ITEM_EDITOR);
            }
        } finally {
            isInternalOperation = false;
        }
    }

    private interface MemoryEditor<E> {
        List<E> read(ItemStack stack);

        void write(ItemStack stack, List<E> entries);

        int maxSize(ItemStack stack);
    }

    private static final MemoryEditor<ResourceLocation> ITEM_EDITOR = new MemoryEditor<>() {
        @Override
        public List<ResourceLocation> read(ItemStack stack) {
            return MemorizerItem.getOrCreateMemories(stack).memories();
        }

        @Override
        public void write(ItemStack stack, List<ResourceLocation> entries) {
            stack.set(ModDataComponents.ITEM_MEMORIES.get(),
                    MemorizerItem.getOrCreateMemories(stack).withMemories(entries));
        }

        @Override
        public int maxSize(ItemStack stack) {
            return ItemMemories.MAX;
        }
    };

    private static final MemoryEditor<PotionMemories.Entry> POTION_EDITOR = new MemoryEditor<>() {
        @Override
        public List<PotionMemories.Entry> read(ItemStack stack) {
            return WitchcraftMemorizerItem.getOrCreateMemories(stack).entries();
        }

        @Override
        public void write(ItemStack stack, List<PotionMemories.Entry> entries) {
            stack.set(ModDataComponents.POTION_MEMORIES.get(),
                    WitchcraftMemorizerItem.getOrCreateMemories(stack).withEntries(entries));
        }

        @Override
        public int maxSize(ItemStack stack) {
            return PotionMemories.MAX;
        }
    };

    private <E> void moveEntry(ItemStack primary, int index, int direction, MemoryEditor<E> editor) {
        List<E> entries = new ArrayList<>(editor.read(primary));
        if (direction == -1) {
            if (index > 0) {
                Collections.swap(entries, index, index - 1);
                player.awardStat(ModStats.MEMORY_BURNER_MOVE_UP_ACTIONS.get());
            }
        } else if (direction == 1) {
            if (index < entries.size() - 1) {
                Collections.swap(entries, index, index + 1);
                player.awardStat(ModStats.MEMORY_BURNER_MOVE_DOWN_ACTIONS.get());
            }
        }
        editor.write(primary, entries);
        slots.getFirst().setChanged();
        broadcastChanges();
    }

    private <E> void copyEntry(ItemStack primary, ItemStack secondary, MemoryEditor<E> editor) {
        editor.write(primary, new ArrayList<>(editor.read(secondary)));
        slots.getFirst().setChanged();
        broadcastChanges();
        player.awardStat(ModStats.MEMORY_BURNER_COPY_ACTIONS.get());
    }

    public void deleteItem(int index) {
        isInternalOperation = true;
        try {
            ItemStack primary = getPrimaryMemorizer();
            if (primary.isEmpty() || isInvalidMemorizer(primary)) return;

            if (isPrimaryPotionMemorizer()) {
                deleteEntry(primary, index, POTION_EDITOR);
            } else {
                deleteEntry(primary, index, ITEM_EDITOR);
            }
        } finally {
            isInternalOperation = false;
        }
    }

    private <E> void deleteEntry(ItemStack primary, int index, MemoryEditor<E> editor) {
        List<E> entries = new ArrayList<>(editor.read(primary));
        if (index >= 0 && index < entries.size()) {
            entries.remove(index);
            editor.write(primary, entries);
            slots.getFirst().setChanged();
            broadcastChanges();
            player.awardStat(ModStats.MEMORY_BURNER_DELETE_ACTIONS.get());
        }
    }

    public void swapItems(int selectedIndex, int targetIndex) {
        isInternalOperation = true;
        try {
            ItemStack primary = getPrimaryMemorizer();
            if (primary.isEmpty() || isInvalidMemorizer(primary)) return;

            if (isPrimaryPotionMemorizer()) {
                swapEntries(primary, selectedIndex, targetIndex, POTION_EDITOR);
            } else {
                swapEntries(primary, selectedIndex, targetIndex, ITEM_EDITOR);
            }
        } finally {
            isInternalOperation = false;
        }
    }

    private <E> void swapEntries(ItemStack primary, int selectedIndex, int targetIndex, MemoryEditor<E> editor) {
        List<E> entries = new ArrayList<>(editor.read(primary));
        if (selectedIndex >= 0 && selectedIndex < entries.size()
                && targetIndex >= 0 && targetIndex < entries.size() && selectedIndex != targetIndex) {
            Collections.swap(entries, selectedIndex, targetIndex);
            editor.write(primary, entries);
            slots.getFirst().setChanged();
            broadcastChanges();
            player.awardStat(ModStats.MEMORY_BURNER_SWAP_ACTIONS.get());
        }
    }

    public void insertBefore(int selectedIndex, int targetIndex) {
        isInternalOperation = true;
        try {
            ItemStack primary = getPrimaryMemorizer();
            if (primary.isEmpty() || isInvalidMemorizer(primary)) return;

            if (isPrimaryPotionMemorizer()) {
                insertEntry(primary, selectedIndex, targetIndex, POTION_EDITOR);
            } else {
                insertEntry(primary, selectedIndex, targetIndex, ITEM_EDITOR);
            }
        } finally {
            isInternalOperation = false;
        }
    }

    private <E> void insertEntry(ItemStack primary, int selectedIndex, int targetIndex, MemoryEditor<E> editor) {
        List<E> entries = new ArrayList<>(editor.read(primary));
        if (selectedIndex >= 0 && selectedIndex < entries.size()
                && targetIndex >= 0 && targetIndex < entries.size() && selectedIndex != targetIndex) {
            E selected = entries.remove(selectedIndex);
            if (targetIndex > selectedIndex) {
                targetIndex--;
            }
            entries.add(targetIndex, selected);
            editor.write(primary, entries);
            slots.getFirst().setChanged();
            broadcastChanges();
            player.awardStat(ModStats.MEMORY_BURNER_INSERT_BEFORE_ACTIONS.get());
        }
    }

    public void copyMemories() {
        isInternalOperation = true;
        try {
            ItemStack primary = getPrimaryMemorizer();
            ItemStack secondary = getSecondaryMemorizer();
            if (primary.isEmpty() || secondary.isEmpty()) return;

            if (primary.is(ModItems.WITCHCRAFT_MEMORIZER) && secondary.is(ModItems.WITCHCRAFT_MEMORIZER)) {
                copyEntry(primary, secondary, POTION_EDITOR);
            } else if (primary.is(ModItems.ELEMENIC_MEMORIZER) && secondary.is(ModItems.ELEMENIC_MEMORIZER)) {
                copyEntry(primary, secondary, ITEM_EDITOR);
            }
        } finally {
            isInternalOperation = false;
        }
    }

    public void concatenateMemories() {
        isInternalOperation = true;
        try {
            ItemStack primary = getPrimaryMemorizer();
            ItemStack secondary = getSecondaryMemorizer();
            if (primary.isEmpty() || secondary.isEmpty()) return;

            if (primary.is(ModItems.WITCHCRAFT_MEMORIZER) && secondary.is(ModItems.WITCHCRAFT_MEMORIZER)) {
                concatenateEntry(primary, secondary, POTION_EDITOR);
            } else if (primary.is(ModItems.ELEMENIC_MEMORIZER) && secondary.is(ModItems.ELEMENIC_MEMORIZER)) {
                concatenateEntry(primary, secondary, ITEM_EDITOR);
            }
        } finally {
            isInternalOperation = false;
        }
    }

    private <E> void concatenateEntry(ItemStack primary, ItemStack secondary, MemoryEditor<E> editor) {
        int max = editor.maxSize(primary);
        List<E> combined = new ArrayList<>(editor.read(primary));
        if (combined.size() >= max) {
            return;
        }
        for (E entry : editor.read(secondary)) {
            if (!combined.contains(entry)) {
                combined.add(entry);
                if (combined.size() >= max) {
                    break;
                }
            }
        }
        if (combined.size() > max) {
            combined = combined.subList(0, max);
        }
        editor.write(primary, combined);
        slots.getFirst().setChanged();
        broadcastChanges();
        player.awardStat(ModStats.MEMORY_BURNER_CONCATENATE_ACTIONS.get());
    }

    public boolean isPrimaryMemorizerChanged() {
        return primaryChanged;
    }

    public void resetPrimaryChangedFlag() {
        primaryChanged = false;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (!slot.hasItem()) {
            return stack;
        }

        ItemStack stackInSlot = slot.getItem();
        stack = stackInSlot.copy();

        if (index < SLOT_COUNT) {
            if (!this.moveItemStackTo(stackInSlot, SLOT_COUNT, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (stackInSlot.is(ModTags.MEMORIZER_SLOT_PLACEABLE)) {
                Slot primarySlot = this.slots.getFirst();
                Slot secondarySlot = this.slots.get(SECONDARY_SLOT);

                if (primarySlot.getItem().isEmpty() &&
                        (MemorizerItem.isChangeable(stackInSlot) || WitchcraftMemorizerItem.isChangeable(stackInSlot))) {
                    if (!this.moveItemStackTo(stackInSlot, PRIMARY_SLOT, PRIMARY_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (secondarySlot.getItem().isEmpty()) {
                    if (!this.moveItemStackTo(stackInSlot, SECONDARY_SLOT, SECONDARY_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    return ItemStack.EMPTY;
                }
            } else {
                if (index < SLOT_COUNT + 27) {
                    if (!this.moveItemStackTo(stackInSlot, SLOT_COUNT + 27, this.slots.size(), false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (index < this.slots.size()) {
                    if (!this.moveItemStackTo(stackInSlot, SLOT_COUNT, SLOT_COUNT + 27, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        if (stackInSlot.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return stack;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);

        if (!player.level().isClientSide) {
            ItemStack primary = memoryBurnerContainer.getItem(PRIMARY_SLOT);
            ItemStack secondary = memoryBurnerContainer.getItem(SECONDARY_SLOT);

            if (!primary.isEmpty()) {
                if (player.isAlive()) {
                    player.getInventory().placeItemBackInInventory(primary);
                } else {
                    player.drop(primary, false);
                }
            }

            if (!secondary.isEmpty()) {
                if (player.isAlive()) {
                    player.getInventory().placeItemBackInInventory(secondary);
                } else {
                    player.drop(secondary, false);
                }
            }
        }
    }
}
