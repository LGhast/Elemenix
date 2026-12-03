package net.lghast.elemenix.common.content.blockentity;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.content.block.EnricherBlock;
import net.lghast.elemenix.common.content.block.ThreeStateDeviceBlock;
import net.lghast.elemenix.common.system.menu.EnricherMenu;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.common.system.misc.BlockEntitySync;
import net.lghast.elemenix.register.content.ModBlockEntities;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.common.system.transfer.ElemenixHolder;
import net.lghast.elemenix.common.system.transfer.SidedInvHandler;
import net.lghast.elemenix.core.Elemenix;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Arrays;

@ParametersAreNonnullByDefault
public class EnricherBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, ElemenixHolder {
    private static final int SLOT_COUNT = 6;

    private final static String TAG_STORAGE = "ElemenixStorage";
    private final String TAG_ENRICHING_TIMER = "EnrichingTimer";

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final int[] elemenixStorage = new int[6];

    private int enrichingTimer = 0;
    private int workGrace = 0;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return elemenixStorage[index];
        }

        @Override
        public void set(int index, int value) {
            elemenixStorage[index] = Math.max(0, value);
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public EnricherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENRICHER.get(), pos, state);
        Arrays.fill(elemenixStorage, 0);
    }

    @Override
    protected @NotNull Component getDefaultName() {
        return Component.translatable("container.elemenix.elemenic_enricher");
    }

    @Override
    protected @NotNull NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected @NotNull AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new EnricherMenu(containerId, playerInventory, this);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        ContainerHelper.loadAllItems(tag, items, provider);

        if (tag.contains(TAG_STORAGE, CompoundTag.TAG_INT_ARRAY)) {
            int[] stored = tag.getIntArray(TAG_STORAGE);
            System.arraycopy(stored, 0, elemenixStorage, 0, Math.min(stored.length, 6));
        }

        enrichingTimer = tag.getInt(TAG_ENRICHING_TIMER);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putIntArray(TAG_STORAGE, elemenixStorage);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        BlockEntitySync.syncToClient(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        ContainerHelper.saveAllItems(tag, items, provider);

        tag.putIntArray(TAG_STORAGE, elemenixStorage);

        tag.putInt(TAG_ENRICHING_TIMER, enrichingTimer);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) return;
        if(!Elemenics.started) return;

        boolean wasWorking = state.getValue(EnricherBlock.WORKING);
        boolean wasDisabled = state.getValue(EnricherBlock.DISABLED);
        boolean disabled = level.hasNeighborSignal(pos);
        boolean isWorking = false;

        if (!disabled) {
            boolean anyCanEnrich = false;
            for(int i = 0; i < elemenixStorage.length; i++) {
                if (canEnrich(i)) {
                    anyCanEnrich = true;
                    break;
                }
            }

            if (anyCanEnrich) {
                enrichingTimer++;
                isWorking = true;

                EnricherBlock block = getEnricherBlock();
                if (enrichingTimer >= block.getEnrichingInterval()) {
                    for(int i = 0; i < elemenixStorage.length; i++) {
                        if (canEnrich(i)) {
                            enrichElemenix(i);
                        }
                    }
                    enrichingTimer = 0;
                }
            } else {
                enrichingTimer = 0;
            }
        } else {
            enrichingTimer = 0;
        }

        if (isWorking) {
            workGrace = 20;
        } else if (workGrace > 0) {
            workGrace--;
            isWorking = true;
        }

        if (wasWorking != isWorking || wasDisabled != disabled) {
            level.setBlock(pos, ThreeStateDeviceBlock.setDeviceState(state, isWorking, disabled), Block.UPDATE_ALL);
        }
    }

    private boolean canEnrich(int index) {
        if(index >= 0 && index < elemenixStorage.length){
            return elemenixStorage[index] >= BaseResolver.ESSENCE_VALUE && isSlotAvailable(index);
        }
        return false;
    }

    private boolean isSlotAvailable(int index){
        return items.get(index).isEmpty() || items.get(index).getCount() < items.get(index).getMaxStackSize();
    }

    private void enrichElemenix(int index) {
        ItemStack essenceStack = getItem(index);

        int consumption = BaseResolver.ESSENCE_VALUE;
        Elemenix type = Elemenix.values()[index];

        consumeElemenix(type, consumption);
        if(essenceStack.isEmpty()){
            ItemStack newStack = switch (index){
                case 0 -> new ItemStack(ModItems.ORGANIX_ESSENCE.asItem());
                case 1 -> new ItemStack(ModItems.TERRIX_ESSENCE.asItem());
                case 2 -> new ItemStack(ModItems.FLUMIX_ESSENCE.asItem());
                case 3 -> new ItemStack(ModItems.METALLIX_ESSENCE.asItem());
                case 4 -> new ItemStack(ModItems.ENERGIX_ESSENCE.asItem());
                default -> new ItemStack(ModItems.ARCANIX_ESSENCE.asItem());
            };
            setItem(index, newStack);
        }else {
            essenceStack.setCount(essenceStack.getCount() + 1);
        }
        setChanged();
    }

    public long addElemenix(Elemenix elemenix, long amount) {
        if (amount <= 0) return 0L;
        int index = elemenix.getIndex();
        if (index < 0 || index >= 6) return 0L;
        long accepted = Math.min(amount, Integer.MAX_VALUE - (long) elemenixStorage[index]);
        if (accepted <= 0) return 0L;
        elemenixStorage[index] = (int) (elemenixStorage[index] + accepted);
        setChanged();
        return accepted;
    }

    public void consumeElemenix(Elemenix elemenix, int amount) {
        if (amount <= 0) return;
        int index = elemenix.getIndex();
        if (index >= 0 && index < 6) {
            elemenixStorage[index] = Math.max(elemenixStorage[index] - amount, 0);
            setChanged();
        }
    }

    public EnricherBlock getEnricherBlock() {
        return getBlockState().getBlock() instanceof EnricherBlock block ? block : null;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    public int[] getElemenixStorage() {
        return elemenixStorage.clone();
    }

    @Override
    public boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return slot >= 0 && slot < SLOT_COUNT;
    }

    private static final int[] NO_SLOTS = new int[0];
    private static final int[] OUTPUT_SLOTS = createOutputSlots();

    private static int[] createOutputSlots() {
        int[] slots = new int[SLOT_COUNT];
        for (int i = 0; i < SLOT_COUNT; i++) {
            slots[i] = i;
        }
        return slots;
    }

    @Override
    public int @NotNull [] getSlotsForFace(Direction side) {
        if (side == Direction.DOWN) {
            return OUTPUT_SLOTS;
        }
        return NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @org.jetbrains.annotations.Nullable Direction direction) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return direction == Direction.DOWN && index >= 0 && index < SLOT_COUNT;
    }

    @Override
    public long getStored(Elemenix type) {
        return elemenixStorage[type.getIndex()];
    }

    @Override
    public boolean canExtract(Elemenix type) {
        return false;
    }

    @Override
    public boolean canReceive(Elemenix type) {
        return true;
    }

    @Override
    public boolean hasRoom(Elemenix type) {
        return elemenixStorage[type.getIndex()] < Integer.MAX_VALUE;
    }

    @Override
    public void extract(Elemenix type, long amount) {}

    @Override
    public long receive(Elemenix type, long amount) {
        return addElemenix(type, amount);
    }

    public IItemHandler getItemHandler(@org.jetbrains.annotations.Nullable Direction side) {
        return new SidedInvHandler(this, side);
    }
}
