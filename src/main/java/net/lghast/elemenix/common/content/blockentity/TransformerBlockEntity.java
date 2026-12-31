package net.lghast.elemenix.common.content.blockentity;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.content.block.AbstractTransformerBlock;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.system.recipe.SoultractingRecipe;
import net.lghast.elemenix.common.system.transformer.SoultractingPage;
import net.lghast.elemenix.common.system.transformer.TransformerSpecialPage;
import net.lghast.elemenix.common.system.transformer.TransformerSpecialPageState;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.common.system.misc.BlockEntitySync;
import net.lghast.elemenix.register.content.ModBlockEntities;
import net.lghast.elemenix.register.system.ModTags;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.common.system.transfer.ElemenixHolder;
import net.lghast.elemenix.common.util.ModUtils;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class TransformerBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, ElemenixHolder {
    public static final int TRANSFORM_IN_A = 0;
    public static final int TRANSFORM_IN_B = 1;
    public static final int TRANSFORM_OUT = 2;
    public static final int MODE_TRANSFORMING = 0;
    public static final int MODE_SPECIAL = 1;
    private static final int SPECIAL_SLOT_A = 3;
    private static final int SPECIAL_SLOT_B = 4;

    private long inputA = 0;
    private long inputB = 0;
    private long outputC = 0;
    private int soul = 0;
    private int dcTimer = 0;
    private int rcTimer = 0;
    private int mode = MODE_TRANSFORMING;
    private int workGrace = 0;

    private boolean transformEnabled = false;
    private boolean enrichEnabled = false;
    private boolean soulAssemblyEnabled = true;
    private boolean prioritizeExuvia = false;
    private TransformerSpecialPageState pageState;

    private NonNullList<ItemStack> items = NonNullList.withSize(10, ItemStack.EMPTY);

    public TransformerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRANSFORMER.get(), pos, state);
    }

    public void setInputA(long inputA) {
        this.inputA = inputA;
    }

    public void setInputB(long inputB) {
        this.inputB = inputB;
    }

    public void setOutputC(long outputC) {
        this.outputC = outputC;
    }

    public int getMode() {
        return mode;
    }

    public void setMode(int mode) {
        if (this.mode == mode) {
            return;
        }
        this.mode = mode;
        setChanged();
    }

    public boolean isTransformEnabled() {
        return transformEnabled;
    }

    public boolean isEnrichEnabled() {
        return enrichEnabled;
    }

    public void setTransformEnabled(boolean transformEnabled) {
        if (this.transformEnabled == transformEnabled) {
            return;
        }
        this.transformEnabled = transformEnabled;
        setChanged();
    }

    public void setEnrichEnabled(boolean enrichEnabled) {
        if (this.enrichEnabled == enrichEnabled) {
            return;
        }
        this.enrichEnabled = enrichEnabled;
        setChanged();
    }

    public void toggleTransform() {
        transformEnabled = !transformEnabled;
        setChanged();
    }

    public void toggleEnrich() {
        enrichEnabled = !enrichEnabled;
        setChanged();
    }

    public boolean isSoulAssemblyEnabled() {
        return soulAssemblyEnabled;
    }

    public boolean isPrioritizeExuvia() {
        return prioritizeExuvia;
    }

    public void setSoulAssemblyEnabled(boolean soulAssemblyEnabled) {
        if (this.soulAssemblyEnabled == soulAssemblyEnabled) {
            return;
        }
        this.soulAssemblyEnabled = soulAssemblyEnabled;
        setChanged();
    }

    public void setPrioritizeExuvia(boolean prioritizeExuvia) {
        if (this.prioritizeExuvia == prioritizeExuvia) {
            return;
        }
        this.prioritizeExuvia = prioritizeExuvia;
        setChanged();
    }

    public void toggleSoulAssembly() {
        setSoulAssemblyEnabled(!soulAssemblyEnabled);
    }

    public void togglePrioritizeExuvia() {
        setPrioritizeExuvia(!prioritizeExuvia);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TransformerBlockEntity blockEntity) {
        if (level.isClientSide) return;
        if (!Elemenics.started) return;
        AbstractTransformerBlock block = (AbstractTransformerBlock) state.getBlock();
        TransformerSpecialPageState pageState = blockEntity.getPageState();
        TransformerSpecialPage page = block.getSpecialPage();
        boolean alwaysActive = page != null && page.isAlwaysActive();
        if (alwaysActive || (blockEntity.mode != MODE_TRANSFORMING && block.getPageCount() > 1)) {
            pageState.tick(level, pos, state, blockEntity);
        } else {
            pageState.onInactive(blockEntity);
        }
        boolean suppressConsumption = pageState.shouldSuppressTransformingConsumption(blockEntity);
        boolean isWorking = blockEntity.tickTransforming(block, suppressConsumption);
        if (isWorking) {
            blockEntity.workGrace = 20;
        } else if (blockEntity.workGrace > 0) {
            blockEntity.workGrace--;
            isWorking = true;
        }

        if (state.getValue(AbstractTransformerBlock.WORKING) != isWorking) {
            level.setBlock(pos, state.setValue(AbstractTransformerBlock.WORKING, isWorking), 3);
        }
    }

    private boolean tickTransforming(AbstractTransformerBlock block, boolean suppressConsumption) {
        dcTimer++;
        if (dcTimer >= block.getDcInterval()) {
            dcTimer = 0;
            deconstructInput(block);
        }
        if (!suppressConsumption) {
            rcTimer++;
            if (rcTimer >= block.getRcInterval()) {
                rcTimer = 0;
                if (transformEnabled) {
                    convertInput(block);
                }
                if (enrichEnabled) {
                    enrichOutput(block);
                }
            }
        }
        return (transformEnabled && inputA >= block.getConsumptionA() && inputB >= block.getConsumptionB())
                || (enrichEnabled && outputC >= block.getRcRequirement());
    }

    private void deconstructInput(AbstractTransformerBlock block) {
        ItemStack inputStackA = items.get(0);
        ItemStack inputStackB = items.get(1);
        if (!inputStackA.isEmpty() && !BaseResolver.isUndeconstructable(inputStackA)) {
            Constituents constituents = BaseResolver.getDiscountAppliedConstituents(inputStackA);
            if (constituents.isPure(block.getInputElemenixA())) {
                inputStackA.shrink(1);
                inputA = ModUtils.safeAdd(inputA, constituents.get(block.getInputElemenixA()));
                setChanged();
            }
        }
        if (!inputStackB.isEmpty() && !BaseResolver.isUndeconstructable(inputStackB)) {
            Constituents constituents = BaseResolver.getDiscountAppliedConstituents(inputStackB);
            if (constituents.isPure(block.getInputElemenixB())) {
                inputStackB.shrink(1);
                inputB = ModUtils.safeAdd(inputB, constituents.get(block.getInputElemenixB()));
                setChanged();
            }
        }
    }

    private void convertInput(AbstractTransformerBlock block) {
        if (inputA >= block.getConsumptionA() && inputB >= block.getConsumptionB()) {
            inputA -= block.getConsumptionA();
            inputB -= block.getConsumptionB();
            outputC = ModUtils.safeAdd(outputC, block.getProduction());
            setChanged();
        }
    }

    private void enrichOutput(AbstractTransformerBlock block) {
        if (outputC >= block.getRcRequirement() && canOutput(block)) {
            outputC -= block.getRcRequirement();
            ItemStack outputStack = new ItemStack(block.getOutputItem());
            if (items.get(2).isEmpty()) {
                items.set(2, outputStack);
            } else {
                items.get(2).grow(1);
            }
            setChanged();
        }
    }

    private boolean canOutput(AbstractTransformerBlock block) {
        ItemStack outputSlot = items.get(2);
        return outputSlot.isEmpty() || (outputSlot.getCount() < outputSlot.getMaxStackSize() && outputSlot.getItem() == block.getOutputItem());
    }

    public long getInputA() { return inputA; }

    public long getInputB() { return inputB; }

    public long getOutputC() { return outputC; }

    public int getSoul() { return soul; }

    public void setSoul(int soul) {
        this.soul = Math.max(0, soul);
    }

    public static TransformerBlockEntity getBlockEntity(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof TransformerBlockEntity blockEntity) {
            return blockEntity;
        }
        return null;
    }

    public AbstractTransformerBlock getTransformerBlock() {
        if (getBlockState().getBlock() instanceof AbstractTransformerBlock block) {
            return block;
        }
        return null;
    }

    @Nullable
    public TransformerSpecialPage getSpecialPage() {
        AbstractTransformerBlock block = getTransformerBlock();
        return block != null ? block.getSpecialPage() : null;
    }

    public TransformerSpecialPageState getPageState() {
        if (pageState == null) {
            AbstractTransformerBlock block = getTransformerBlock();
            if (block == null) {
                return TransformerSpecialPageState.NONE;
            }
            TransformerSpecialPage page = block.getSpecialPage();
            pageState = page != null ? page.createState() : TransformerSpecialPageState.NONE;
        }
        return pageState;
    }

    @Override
    protected @NotNull Component getDefaultName() {
        AbstractTransformerBlock block = getTransformerBlock();
        return block != null ? block.getGuiTitle() : Component.translatable("container.elemenix.transformer");
    }

    @Override
    protected @NotNull NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(@NotNull NonNullList<ItemStack> nonNullList) {
        items = nonNullList;
    }

    @Override
    protected @NotNull AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory) {
        return new TransformerMenu(containerId, playerInventory, this);
    }

    @Override
    public int getContainerSize() {
        return 10;
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ContainerHelper.removeItem(items, slot, amount);
        if (!stack.isEmpty()) {
            setChanged();
        }
        return stack;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
    }

    public void setItemWithoutSync(int slot, ItemStack stack) {
        items.set(slot, stack);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        if (level == null || level.getBlockEntity(worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr(
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5
        ) <= 64.0;
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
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

    public void setChangedWithoutSync() {
        super.setChanged();
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putLong("InputA", inputA);
        tag.putLong("InputB", inputB);
        tag.putLong("OutputC", outputC);
        tag.putInt("Soul", soul);
        tag.putInt("InputTimer", dcTimer);
        tag.putInt("OutputTimer", rcTimer);
        tag.putInt("Mode", mode);
        getPageState().writeUpdateTag(tag);
        tag.putBoolean("TransformEnabled", transformEnabled);
        tag.putBoolean("EnrichEnabled", enrichEnabled);
        tag.putBoolean("SoulAssemblyEnabled", soulAssemblyEnabled);
        tag.putBoolean("PrioritizeExuvia", prioritizeExuvia);
        return tag;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putLong("InputA", inputA);
        tag.putLong("InputB", inputB);
        tag.putLong("OutputC", outputC);
        tag.putInt("Soul", soul);
        tag.putInt("InputTimer", dcTimer);
        tag.putInt("OutputTimer", rcTimer);
        tag.putInt("Mode", mode);
        getPageState().save(tag);
        tag.putBoolean("TransformEnabled", transformEnabled);
        tag.putBoolean("EnrichEnabled", enrichEnabled);
        tag.putBoolean("SoulAssemblyEnabled", soulAssemblyEnabled);
        tag.putBoolean("PrioritizeExuvia", prioritizeExuvia);
        ContainerHelper.saveAllItems(tag, items, provider);
    }

    @Override
    public void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider provider) {
        super.loadAdditional(tag, provider);
        inputA = tag.getLong("InputA");
        inputB = tag.getLong("InputB");
        outputC = tag.getLong("OutputC");
        setSoul(tag.getInt("Soul"));
        dcTimer = tag.getInt("InputTimer");
        rcTimer = tag.getInt("OutputTimer");
        mode = tag.getInt("Mode");
        getPageState().load(tag);
        transformEnabled = tag.getBoolean("TransformEnabled");
        enrichEnabled = tag.getBoolean("EnrichEnabled");
        soulAssemblyEnabled = !tag.contains("SoulAssemblyEnabled") || tag.getBoolean("SoulAssemblyEnabled");
        prioritizeExuvia = tag.getBoolean("PrioritizeExuvia");
        ContainerHelper.loadAllItems(tag, items, provider);
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        if (slot < 2) {
            AbstractTransformerBlock block = getTransformerBlock();
            if (block == null) return false;
            if (BaseResolver.isUndeconstructable(stack) || stack.is(ModTags.IGNORED_BY_DECONSTRUCTOR_INPUT)) return false;
            Elemenix requiredType = (slot == 0) ? block.getInputElemenixA() : block.getInputElemenixB();
            Constituents constituents = BaseResolver.getConstituents(stack);
            return constituents.isPure(requiredType);
        }
        if (getSpecialPage() instanceof SoultractingPage) {
            return slot == SoultractingPage.INPUT_SLOT && isSoultractingInput(stack);
        }
        if (slot == SPECIAL_SLOT_A) {
            return !BaseResolver.isUndeconstructable(stack) && !stack.is(ModTags.IGNORED_BY_DECONSTRUCTOR_INPUT);
        }
        return slot == SPECIAL_SLOT_B && !BaseResolver.isUndeconstructable(stack) && !stack.is(ModTags.IGNORED_BY_DECONSTRUCTOR_INPUT);
    }

    @Override
    public boolean canTakeItem(@NotNull Container target, int slot, @NotNull ItemStack stack) {
        if (hasSoultractingPage()) {
            return canTakeSoultractingOutput(slot);
        }
        if (slot == TRANSFORM_OUT) return true;
        TransformerSpecialPage page = getSpecialPage();
        return page != null && page.canTakeFromSpecialSlot(slot);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
    }

    private static final int[] OUTPUT_SLOTS = new int[]{TRANSFORM_OUT};
    private static final int[] INPUT_SLOTS = new int[]{TRANSFORM_IN_A, TRANSFORM_IN_B};
    private static final int[] SOULTRACTING_INPUT_SLOTS = new int[]{
            SoultractingPage.INPUT_SLOT, TRANSFORM_IN_A, TRANSFORM_IN_B
    };
    private static final int[] SOULTRACTING_OUTPUT_SLOTS = new int[]{
            TRANSFORM_OUT,
            SoultractingPage.OUTPUT_SLOT,
            SoultractingPage.EXUVIA_SLOT_FIRST,
            SoultractingPage.EXUVIA_SLOT_FIRST + 1,
            SoultractingPage.EXUVIA_SLOT_FIRST + 2
    };
    private static final int[] SOULTRACTING_PRIORITIZED_OUTPUT_SLOTS = new int[]{
            SoultractingPage.EXUVIA_SLOT_FIRST,
            SoultractingPage.EXUVIA_SLOT_FIRST + 1,
            SoultractingPage.EXUVIA_SLOT_FIRST + 2,
            TRANSFORM_OUT,
            SoultractingPage.OUTPUT_SLOT
    };

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        if (side == Direction.DOWN) {
            if (hasSoultractingPage()) {
                return prioritizeExuvia ? SOULTRACTING_PRIORITIZED_OUTPUT_SLOTS : SOULTRACTING_OUTPUT_SLOTS;
            }
            if (getMode() != MODE_TRANSFORMING) {
                TransformerSpecialPage page = getSpecialPage();
                int[] specialSlots = page != null ? page.getSpecialOutputSlots() : null;
                if (specialSlots != null) {
                    return specialSlots;
                }
            }
            return OUTPUT_SLOTS;
        }
        if (hasSoultractingPage()) {
            return SOULTRACTING_INPUT_SLOTS;
        }
        return INPUT_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, @NotNull ItemStack stack, Direction direction) {
        if (direction == null || direction == Direction.DOWN) return false;
        if (hasSoultractingPage()) {
            if (index == SoultractingPage.INPUT_SLOT) {
                return canPlaceItem(index, stack);
            }
            if ((index == TRANSFORM_IN_A || index == TRANSFORM_IN_B) && canInsertIntoSoultractingInput(stack)) {
                return false;
            }
        }
        if (index != TRANSFORM_IN_A && index != TRANSFORM_IN_B) return false;
        return canPlaceItem(index, stack);
    }

    private boolean hasSoultractingPage() {
        return getSpecialPage() instanceof SoultractingPage;
    }

    private boolean isSoultractingInput(ItemStack stack) {
        Level level = getLevel();
        return level != null && SoultractingRecipe.isInput(level, stack);
    }

    private boolean canInsertIntoSoultractingInput(ItemStack stack) {
        int slot = SoultractingPage.INPUT_SLOT;
        if (!canPlaceItem(slot, stack)) {
            return false;
        }
        ItemStack existing = getItem(slot);
        if (existing.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(existing, stack)
                && existing.getCount() < existing.getMaxStackSize();
    }

    @Override
    public boolean canTakeItemThroughFace(int index, @NotNull ItemStack stack, @NotNull Direction direction) {
        if (direction != Direction.DOWN) return false;
        if (hasSoultractingPage()) {
            return canTakeSoultractingOutput(index);
        }

        if (getMode() != MODE_TRANSFORMING) {
            TransformerSpecialPage page = getSpecialPage();
            if (page != null && page.getSpecialOutputSlots() != null) {
                return page.canTakeFromSpecialSlot(index);
            }
        }

        return index == TRANSFORM_OUT;
    }

    private boolean canTakeSoultractingOutput(int slot) {
        if (!isSoultractingOutputSlot(slot)) return false;
        return !prioritizeExuvia || !hasExuviaOutput() || SoultractingPage.isExuviaSlot(slot);
    }

    private boolean isSoultractingOutputSlot(int slot) {
        return slot == TRANSFORM_OUT || SoultractingPage.isOutputSlot(slot);
    }

    private boolean hasExuviaOutput() {
        for (int i = 0; i < SoultractingPage.EXUVIA_SLOT_COUNT; i++) {
            if (!getItem(SoultractingPage.EXUVIA_SLOT_FIRST + i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public long getStored(Elemenix type) {
        AbstractTransformerBlock block = getTransformerBlock();
        if (block == null) return 0;
        if (type == block.getOutputElemenix()) return outputC;
        if (type == block.getInputElemenixA()) return inputA;
        if (type == block.getInputElemenixB()) return inputB;
        return 0;
    }

    @Override
    public boolean canExtract(Elemenix type) {
        AbstractTransformerBlock block = getTransformerBlock();
        return block != null && type == block.getOutputElemenix();
    }

    @Override
    public boolean canReceive(Elemenix type) {
        AbstractTransformerBlock block = getTransformerBlock();
        return block != null && (type == block.getInputElemenixA() || type == block.getInputElemenixB());
    }

    @Override
    public void extract(Elemenix type, long amount) {
        AbstractTransformerBlock block = getTransformerBlock();
        if (block == null) return;
        if (type == block.getOutputElemenix()) {
            outputC = Math.max(0L, outputC - amount);
            setChanged();
        }
    }

    @Override
    public long receive(Elemenix type, long amount) {
        AbstractTransformerBlock block = getTransformerBlock();
        if (block == null || amount <= 0) return 0L;
        if (type == block.getInputElemenixA()) {
            long accepted = ModUtils.safeAdd(inputA, amount) - inputA;
            if (accepted <= 0) return 0L;
            inputA += accepted;
            setChanged();
            return accepted;
        }
        if (type == block.getInputElemenixB()) {
            long accepted = ModUtils.safeAdd(inputB, amount) - inputB;
            if (accepted <= 0) return 0L;
            inputB += accepted;
            setChanged();
            return accepted;
        }
        return 0L;
    }

    public IItemHandler getItemHandler(@org.jetbrains.annotations.Nullable Direction side) {
        return new SidedInvHandler(this, side);
    }
}
