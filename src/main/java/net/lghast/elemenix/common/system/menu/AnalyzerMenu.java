package net.lghast.elemenix.common.system.menu;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.content.item.AnalyzerItem;
import net.lghast.elemenix.common.content.item.MemorizerItem;
import net.lghast.elemenix.common.content.item.PredecessorsBequestItem;
import net.lghast.elemenix.common.content.item.RemoteStorageItem;
import net.lghast.elemenix.common.content.item.WitchcraftMemorizerItem;
import net.lghast.elemenix.common.system.datacomponent.ElemenicStorage;
import net.lghast.elemenix.common.system.datacomponent.ItemMemories;
import net.lghast.elemenix.common.system.datacomponent.PotionMemories;
import net.lghast.elemenix.common.system.datacomponent.UuidData;
import net.lghast.elemenix.core.data.LongContainerData;
import net.lghast.elemenix.core.operation.DeconstructionHelper;
import net.lghast.elemenix.core.operation.MemorizationHelper;
import net.lghast.elemenix.core.operation.ReconstructionHelper;
import net.lghast.elemenix.compat.ftbquests.util.TaskHelper;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.core.operation.PotionStackHelper;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.system.ModDataComponents;
import net.lghast.elemenix.register.system.ModMenus;
import net.lghast.elemenix.register.system.ModStats;
import net.lghast.elemenix.common.system.advancement.EnrichTrigger;
import net.lghast.elemenix.register.system.ModTags;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.core.Elemenix;
import net.lghast.elemenix.common.system.transfer.ReceptacleHelper;
import net.lghast.elemenix.core.operation.StorageTransferHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@ParametersAreNonnullByDefault
public class AnalyzerMenu extends AbstractContainerMenu {
    private static final int INPUT_SLOT = 0;
    private static final int MEMORIZER_SLOT = 1;
    private static final int SLOT_COUNT = 2;

    private static final int INPUT_SLOT_X = 22;
    private static final int MEMORIZER_SLOT_X = 52;
    private static final int SLOT_Y = 130;

    public static final List<Supplier<Item>> ENRICHMENT_LIST = List.of(
            ModItems.ORGANIX_ESSENCE,
            ModItems.TERRIX_ESSENCE,
            ModItems.FLUMIX_ESSENCE,
            ModItems.METALLIX_ESSENCE,
            ModItems.ENERGIX_ESSENCE,
            ModItems.ARCANIX_ESSENCE,
            ModItems.ELEMENIC_EQUILIBRIUM,
            ModItems.ORGANIX_ESSENPLEX,
            ModItems.TERRIX_ESSENPLEX,
            ModItems.FLUMIX_ESSENPLEX,
            ModItems.METALLIX_ESSENPLEX,
            ModItems.ENERGIX_ESSENPLEX,
            ModItems.ARCANIX_ESSENPLEX,
            ModItems.ELEMENIC_EQUILIPLEX
    );

    private final Container analyzerContainer;
    private final UUID analyzerUuid;
    private final LongContainerData data;
    private final Player player;
    private final ItemStack originalAnalyzerStack;
    private final int lockedPlayerInventorySlot;

    public AnalyzerMenu(int containerId, Inventory playerInventory, ItemStack menuStack) {
        this(containerId, playerInventory, new SimpleContainer(SLOT_COUNT), new LongContainerData(12), menuStack);
    }

    public AnalyzerMenu(int containerId, Inventory playerInventory, Container analyzerContainer, LongContainerData data, ItemStack menuStack) {
        super(ModMenus.ANALYZER_MENU.get(), containerId);

        checkContainerSize(analyzerContainer, SLOT_COUNT);
        checkContainerDataCount(data, 12);

        this.analyzerContainer = analyzerContainer;
        this.data = data;
        this.player = playerInventory.player;
        this.originalAnalyzerStack = menuStack;

        this.analyzerUuid = AnalyzerItem.ensureUuid(menuStack).uuid();
        this.lockedPlayerInventorySlot = findPlayerInventorySlotByAnalyzerUuid(playerInventory, analyzerUuid);

        loadMemorizerItem(menuStack);
        loadAnalyzerStorage();

        this.addSlot(new HintSlot(analyzerContainer, INPUT_SLOT, INPUT_SLOT_X, SLOT_Y,
                Component.translatable("gui.elemenix.analyzer.input_hint")) {

            @Override
            public boolean mayPlace(ItemStack stack) {
                return isInputSlotPlaceable(stack);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                AnalyzerMenu.this.slotsChanged(analyzerContainer);
            }
        });

        this.addSlot(new HintSlot(analyzerContainer, MEMORIZER_SLOT, MEMORIZER_SLOT_X, SLOT_Y,
                Component.translatable("gui.elemenix.analyzer.memorizer_hint")) {

            @Override
            public boolean mayPlace(ItemStack stack) {
                return isMemorizerSlotPlaceable(stack);
            }

            @Override
            public void setChanged() {
                super.setChanged();

                AnalyzerMenu.this.slotsChanged(analyzerContainer);
                AnalyzerMenu.this.saveMemorySlotChangedOnly();
            }
        });

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                int slotIndex = j + i * 9 + 9;

                this.addSlot(createPlayerInventorySlot(
                        playerInventory,
                        slotIndex,
                        89 + j * 18,
                        117 + i * 18
                ));
            }
        }

        for (int i = 0; i < 9; i++) {
            this.addSlot(createPlayerInventorySlot(
                    playerInventory,
                    i,
                    89 + i * 18,
                    175
            ));
        }
        this.addDataSlots(data);
    }

    private static boolean isMemorizerSlotPlaceable(ItemStack stack) {
        return stack.is(ModTags.MEMORIZER_SLOT_PLACEABLE);
    }

    private void loadMemorizerItem(ItemStack analyzerStack) {
        analyzerContainer.setItem(MEMORIZER_SLOT, ItemStack.EMPTY);
        ItemContainerContents containerContents = analyzerStack.get(DataComponents.CONTAINER);

        if (containerContents == null || containerContents.getSlots() <= 0) {
            return;
        }

        ItemStack memorizerStack = containerContents.getStackInSlot(0);
        if (!memorizerStack.isEmpty()) {
            analyzerContainer.setItem(MEMORIZER_SLOT, memorizerStack.copy());
        }
    }

    private void saveMemorizerItem(ItemStack analyzerStack) {
        if (analyzerStack.isEmpty()) {
            return;
        }
        if (!(analyzerStack.getItem() instanceof AnalyzerItem)) {
            return;
        }

        ItemStack memorizerStack = getMemorizerItem();
        List<ItemStack> items = new ArrayList<>();
        items.add(memorizerStack.copy());

        ItemContainerContents containerContents = ItemContainerContents.fromItems(items);
        analyzerStack.set(DataComponents.CONTAINER, containerContents);
    }

    public LongContainerData getLongContainerData() {
        return data;
    }

    private static boolean isInputSlotPlaceable(ItemStack stack) {
        if (stack.is(ModItems.ELEMENIC_MEMORIZER)) {
            return MemorizerItem.getOrCreateMemories(stack).memories().isEmpty();
        }
        return !BaseResolver.isUndeconstructable(stack)
                && !(stack.getItem() instanceof AnalyzerItem)
                && !(stack.getItem() instanceof PredecessorsBequestItem);
    }

    private void loadAnalyzerStorage() {
        ItemStack analyzerStack = getAnalyzerStack();
        if (analyzerStack.isEmpty()) return;

        ElemenicStorage elemenicStorage = AnalyzerItem.getOrCreateData(analyzerStack);

        data.setLong(0, elemenicStorage.organix());
        data.setLong(1, elemenicStorage.terrix());
        data.setLong(2, elemenicStorage.flumix());
        data.setLong(3, elemenicStorage.metallix());
        data.setLong(4, elemenicStorage.energix());
        data.setLong(5, elemenicStorage.arcanix());
    }

    private void saveAnalyzerStorageOnly() {
        ItemStack analyzerStack = getAnalyzerStackForSave();

        if (analyzerStack.isEmpty()) {
            return;
        }

        long[] elemenix = new long[] {
                data.getLong(0),
                data.getLong(1),
                data.getLong(2),
                data.getLong(3),
                data.getLong(4),
                data.getLong(5)
        };

        analyzerStack.set(
                ModDataComponents.ELEMENIC_STORAGE.get(),
                new ElemenicStorage(elemenix)
        );
    }

    private void saveAnalyzerMemorizerSlotOnly() {
        ItemStack analyzerStack = getAnalyzerStackForSave();

        if (analyzerStack.isEmpty()) {
            return;
        }

        saveMemorizerItem(analyzerStack);
    }

    private void syncInputSlotToClient() {
        if (player.level().isClientSide) {
            return;
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        serverPlayer.connection.send(
                new ClientboundContainerSetSlotPacket(
                        containerId,
                        serverPlayer.containerMenu.incrementStateId(),
                        INPUT_SLOT,
                        analyzerContainer.getItem(INPUT_SLOT)
                )
        );
    }

    public void saveStorageAndMemoryData() {
        saveAnalyzerStorageOnly();
        saveAnalyzerMemorizerSlotOnly();
        syncInputSlotToClient();
    }

    private void saveMemorySlotChangedOnly() {
        saveAnalyzerMemorizerSlotOnly();
        broadcastChanges();
    }

    public ItemStack getInputItem() {
        return analyzerContainer.getItem(INPUT_SLOT);
    }

    public ItemStack getMemorizerItem() {
        return analyzerContainer.getItem(MEMORIZER_SLOT);
    }

    private ItemStack getAnalyzerStack() {
        return AnalyzerItem.findAnalyzerByUuid(player, analyzerUuid);
    }

    private ItemStack getAnalyzerStackForSave() {
        ItemStack current = AnalyzerItem.findAnalyzerByUuid(player, analyzerUuid);

        if (!current.isEmpty()) {
            return current;
        }

        if (isSameAnalyzer(originalAnalyzerStack, analyzerUuid)) {
            return originalAnalyzerStack;
        }

        return ItemStack.EMPTY;
    }

    public LongContainerData getData() {
        return data;
    }

    public void deconstructItem() {
        ItemStack inputStack = getInputItem();
        if (inputStack.isEmpty()) return;

        if (inputStack.is(ModTags.ELEMENIX_TRANSFERABLE)) {
            if (inputStack.getItem() instanceof RemoteStorageItem) {
                if (RemoteStorageItem.isBound(inputStack)) {
                    if (player.level() instanceof ServerLevel serverLevel) {
                        ElemenicStorage remoteStorage = RemoteStorageItem.getRemoteStorage(inputStack, serverLevel);
                        if (!remoteStorage.isEmpty()) {
                            transferFromRemoteStorage(remoteStorage);
                        }
                    }
                } else {
                    regularlyDeconstruct(inputStack);
                }
            } else {
                ElemenicStorage storageData = new ElemenicStorage(ReceptacleHelper.getStored(inputStack));
                if (storageData.isEmpty()) {
                    regularlyDeconstruct(inputStack);
                } else {
                    transferStorage(inputStack, storageData);
                }
            }
            return;
        }

        regularlyDeconstruct(inputStack);
    }

    private void regularlyDeconstruct(ItemStack inputStack) {
        Constituents constituents = BaseResolver.getDiscountAppliedConstituents(inputStack);
        if (constituents.isUnanalysable()) return;
        if (failToAddConstituents(constituents, inputStack.getCount())) return;

        DeconstructionHelper.addConstituents(constituents, inputStack.getCount(), data);
        memorize(inputStack);
        DeconstructionHelper.awardDeconstruction(player, inputStack, inputStack.getCount());

        analyzerContainer.setItem(INPUT_SLOT, ItemStack.EMPTY);

        saveStorageAndMemoryData();
        broadcastChanges();
    }

    private void transferStorage(ItemStack storageStack, ElemenicStorage storageData) {
        if (StorageTransferHelper.transferFromReceptacle(storageStack, storageData, data)) {
            player.awardStat(ModStats.STORAGE_TRANSFERS.get());
            getSlot(INPUT_SLOT).setChanged();
            saveStorageAndMemoryData();
            broadcastChanges();
        }
    }

    private void transferFromRemoteStorage(ElemenicStorage remoteStorage) {
        long[] remoteElemenix = remoteStorage.elemenix();
        boolean anyTransferred = false;

        for (int i = 0; i < 6; i++) {
            long remoteAmount = remoteElemenix[i];
            if (remoteAmount <= 0) continue;

            long analyzerAmount = data.getLong(i);
            long maxTransfer = Long.MAX_VALUE - analyzerAmount;
            if (maxTransfer <= 0) continue;

            long deducted = StorageTransferHelper.deductFromRemote(getInputItem(), i, Math.min(remoteAmount, maxTransfer), player);
            if (deducted <= 0) continue;

            data.setLong(i, analyzerAmount + deducted);
            anyTransferred = true;
        }

        if (anyTransferred) {
            player.awardStat(ModStats.REMOTE_STORAGE_TRANSFERS.get());
            saveStorageAndMemoryData();
            broadcastChanges();
            if (player instanceof ServerPlayer serverPlayer) {
                RemoteStorageItem.sendStorageUpdate(serverPlayer, getInputItem());
            }
        }
    }

    private void memorize(ItemStack inputStack) {
        ItemStack memorizerStack = getMemorizerItem();

        if (inputStack.is(ModTags.POTIONLIKE)) {
            memorizePotionToWitchcraftMemorizer(inputStack, memorizerStack);
        } else {
            memorizeItemToMemorizer(inputStack, memorizerStack);
        }
    }

    private void memorizeItemToMemorizer(ItemStack inputStack, ItemStack memorizerStack) {
        if (MemorizationHelper.memorize(inputStack, memorizerStack, false, player)) {
            slots.get(MEMORIZER_SLOT).setChanged();
        }
    }

    private void memorizePotionToWitchcraftMemorizer(ItemStack inputStack, ItemStack memorizerStack) {
        if (MemorizationHelper.memorize(inputStack, memorizerStack, true, player)) {
            slots.get(MEMORIZER_SLOT).setChanged();
        }
    }

    public boolean canMemorizeInputItem(ItemStack inputStack, ItemStack memorizerStack) {
        return MemorizationHelper.canMemorizeItem(inputStack, memorizerStack, player);
    }

    public boolean canMemorizePotionItem(ItemStack inputStack, ItemStack memorizerStack) {
        return MemorizationHelper.canMemorizePotion(inputStack, memorizerStack, player);
    }

    private boolean failToAddConstituents(Constituents constituents, int count) {
        for (Elemenix type : Elemenix.values()) {
            long value = constituents.get(type);
            if (value <= 0) continue;
            if (count > 1 && value > Long.MAX_VALUE / count) return true;
            if (data.getLong(type.getIndex()) > Long.MAX_VALUE - value * count) return true;
        }
        return false;
    }

    public void reconstructItem(ResourceLocation itemId, boolean shiftClick) {
        if (!isReconstructableItem(itemId)) return;

        ItemStack resultStack = new ItemStack(BuiltInRegistries.ITEM.get(itemId));
        ReconstructionHelper.ReconstructionResult result = ReconstructionHelper.reconstruct(resultStack, data, getCarried(), shiftClick);
        if (result == null) return;
        if (result.setsCarried()) setCarried(result.stack());

        int maxAmount = result.amount();
        player.awardStat(ModStats.RECONSTRUCTED_ITEMS.get(), maxAmount);
        if(Elemenics.isFtbQuestsLoaded() && player instanceof ServerPlayer serverPlayer) {
            TaskHelper.handleReconstructProgress(serverPlayer, result.stack().copy(), maxAmount);
        }

        if (result.stack().is(ModTags.ESSENCES) && player instanceof ServerPlayer enrichPlayer) {
            EnrichTrigger.TRIGGER.get().trigger(enrichPlayer);
        }
        saveStorageAndMemoryData();
        broadcastChanges();
    }

    public void reconstructPotion(ResourceLocation itemId, ResourceLocation potionId, boolean shiftClick) {
        if (!isReconstructablePotion(itemId, potionId)) return;

        Item item = BuiltInRegistries.ITEM.get(itemId);

        Optional<Holder.Reference<Potion>> potionHolder = BuiltInRegistries.POTION.getHolder(ResourceKey.create(Registries.POTION, potionId));
        if (potionHolder.isEmpty()) return;

        ItemStack resultStack = PotionStackHelper.create(item, potionHolder.get());
        ReconstructionHelper.ReconstructionResult result = ReconstructionHelper.reconstruct(resultStack, data, getCarried(), shiftClick);
        if (result == null) return;
        if (result.setsCarried()) setCarried(result.stack());

        int maxAmount = result.amount();
        player.awardStat(ModStats.RECONSTRUCTED_ITEMS.get(), maxAmount);
        if(Elemenics.isFtbQuestsLoaded() && player instanceof ServerPlayer serverPlayer) {
            TaskHelper.handleReconstructProgress(serverPlayer, result.stack().copy(), maxAmount);
        }

        saveStorageAndMemoryData();
        broadcastChanges();
    }

    public List<ResourceLocation> getMemories() {
        ItemStack memorizer = getMemorizerItem();
        if (memorizer.is(ModItems.ELEMENIC_MEMORIZER)) {
            ItemMemories itemMemories = MemorizerItem.getOrCreateMemories(memorizer);
            return itemMemories.memories();
        }
        return null;
    }

    public List<PotionMemories.Entry> getPotionMemories() {
        ItemStack memorizer = getMemorizerItem();
        if (memorizer.is(ModItems.WITCHCRAFT_MEMORIZER)) {
            return WitchcraftMemorizerItem.getOrCreateMemories(memorizer).entries();
        }
        return null;
    }

    private boolean isReconstructableItem(ResourceLocation itemId) {
        ItemStack memorizer = getMemorizerItem();
        if (memorizer.isEmpty()) {
            Item item = BuiltInRegistries.ITEM.get(itemId);
            for (Supplier<Item> supplier : ENRICHMENT_LIST) {
                if (supplier.get() == item) return true;
            }
            return false;
        }
        if (!memorizer.is(ModItems.ELEMENIC_MEMORIZER)) {
            return false;
        }
        List<ResourceLocation> memories = getMemories();
        return memories != null && memories.contains(itemId);
    }

    private boolean isReconstructablePotion(ResourceLocation itemId, ResourceLocation potionId) {
        if (!getMemorizerItem().is(ModItems.WITCHCRAFT_MEMORIZER)) {
            return false;
        }
        List<PotionMemories.Entry> entries = getPotionMemories();
        return entries != null && entries.contains(new PotionMemories.Entry(itemId, potionId));
    }

    @Override
    public boolean stillValid(Player player) {
        if (player != this.player) {
            return false;
        }

        return !AnalyzerItem.findAnalyzerByUuid(player, analyzerUuid).isEmpty();
    }

    @Override
    public @NotNull ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= this.slots.size()) {
            return ItemStack.EMPTY;
        }

        if (isLockedPlayerInventoryMenuSlot(index)) {
            return ItemStack.EMPTY;
        }

        ItemStack result;
        Slot slot = this.slots.get(index);

        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stackInSlot = slot.getItem();
        result = stackInSlot.copy();

        if (index == INPUT_SLOT) {
            if (!this.moveItemStackTo(stackInSlot, SLOT_COUNT, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (index == MEMORIZER_SLOT) {
            if (!this.moveItemStackTo(stackInSlot, SLOT_COUNT, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (isMemorizerSlotPlaceable(stackInSlot)) {
            if (!this.moveItemStackTo(stackInSlot, MEMORIZER_SLOT, MEMORIZER_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (isInputSlotPlaceable(stackInSlot)) {
            if (!this.moveItemStackTo(stackInSlot, INPUT_SLOT, INPUT_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (stackInSlot.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        saveMemorySlotChangedOnly();
        return result;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);

        if (player.level().isClientSide) {
            return;
        }

        saveStorageAndMemoryData();

        ItemStack inputStack = analyzerContainer.getItem(INPUT_SLOT);

        if (!inputStack.isEmpty()) {
            if (player.isAlive()) {
                player.getInventory().placeItemBackInInventory(inputStack);
            } else {
                player.drop(inputStack, false);
            }

            analyzerContainer.setItem(INPUT_SLOT, ItemStack.EMPTY);
        }
    }

    private int findPlayerInventorySlotByAnalyzerUuid(Inventory inventory, UUID uuid) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);

            if (isSameAnalyzer(stack, uuid)) {
                return i;
            }
        }

        return -1;
    }

    private boolean isSameAnalyzer(ItemStack stack, UUID uuid) {
        if (stack.isEmpty()) {
            return false;
        }

        if (!(stack.getItem() instanceof AnalyzerItem)) {
            return false;
        }

        UuidData currentUuid = stack.get(ModDataComponents.ANALYZER_UUID.get());

        return currentUuid != null && uuid.equals(currentUuid.uuid());
    }

    private Slot createPlayerInventorySlot(Inventory inventory, int slotIndex, int x, int y) {
        if (slotIndex == lockedPlayerInventorySlot) {
            return new Slot(inventory, slotIndex, x, y) {

                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            };
        }

        return new Slot(inventory, slotIndex, x, y);
    }

    private boolean isLockedPlayerInventoryMenuSlot(int menuIndex) {
        if (lockedPlayerInventorySlot < 0) {
            return false;
        }

        if (menuIndex < SLOT_COUNT || menuIndex >= this.slots.size()) {
            return false;
        }

        Slot slot = this.slots.get(menuIndex);

        return slot.getSlotIndex() == lockedPlayerInventorySlot;
    }
}
