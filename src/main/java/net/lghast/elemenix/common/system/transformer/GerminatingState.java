package net.lghast.elemenix.common.system.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.recipe.GerminatingRecipe;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;

public class GerminatingState extends TransformerSpecialPageState {
    private final GerminatingPage page;
    private int progress = 0;
    private ItemStack cacheTemplate = ItemStack.EMPTY;
    private long cacheGeneration = Long.MIN_VALUE;
    private GerminatingRecipe recipe = null;
    private int[] cost = null;

    public GerminatingState(GerminatingPage page) {
        this.page = page;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    @Nullable
    public GerminatingRecipe getRecipe(TransformerBlockEntity blockEntity) {
        Level level = blockEntity.getLevel();
        if (level == null || !BaseResolver.isReady()) {
            return null;
        }

        ItemStack template = blockEntity.getItem(GerminatingPage.TEMPLATE_SLOT);
        long generation = BaseResolver.getGeneration();
        if (generation == cacheGeneration && ItemStack.matches(template, cacheTemplate)) {
            return recipe;
        }

        cacheGeneration = generation;
        cacheTemplate = template.copy();
        recipe = GerminatingRecipe.findRecipe(level, template);
        cost = recipe == null ? null : recipe.getCost();
        return recipe;
    }

    @Nullable
    public int[] getCost(TransformerBlockEntity blockEntity) {
        if (getRecipe(blockEntity) == null) {
            return null;
        }
        return cost;
    }

    public boolean canGenerateProducts(GerminatingRecipe recipe, TransformerBlockEntity blockEntity) {
        List<ItemStack> products = recipe.products();
        for (int i = 0; i < products.size(); i++) {
            ItemStack product = products.get(i);
            ItemStack slotStack = blockEntity.getItem(GerminatingPage.PRODUCT_SLOT_FIRST + i);
            if (slotStack.isEmpty()) continue;
            if (!ItemStack.isSameItemSameComponents(slotStack, product)) return false;
            if (slotStack.getCount() + product.getCount() > slotStack.getMaxStackSize()) return false;
        }
        return true;
    }

    public void generateProducts(GerminatingRecipe recipe, TransformerBlockEntity blockEntity) {
        List<ItemStack> products = recipe.products();
        for (int i = 0; i < Math.min(products.size(), GerminatingPage.PRODUCT_SLOT_COUNT); i++) {
            ItemStack product = products.get(i).copy();
            ItemStack slotStack = blockEntity.getItem(GerminatingPage.PRODUCT_SLOT_FIRST + i);
            if (slotStack.isEmpty()) {
                blockEntity.setItemWithoutSync(GerminatingPage.PRODUCT_SLOT_FIRST + i, product);
            } else {
                slotStack.grow(product.getCount());
            }
        }
        blockEntity.setChanged();
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state, TransformerBlockEntity blockEntity) {
        if (BaseResolver.isWarmingUp()) return;

        GerminatingRecipe recipe = getRecipe(blockEntity);

        if (recipe == null) {
            if (progress != 0) {
                setProgress(0);
                blockEntity.setChangedWithoutSync();
            }
            return;
        }

        int[] cost = getCost(blockEntity);
        if (cost == null) return;
        if (blockEntity.getInputA() < cost[0] || blockEntity.getInputB() < cost[1]
                || !canGenerateProducts(recipe, blockEntity)) {
            if (progress != 0) {
                setProgress(0);
                blockEntity.setChangedWithoutSync();
            }
            return;
        }

        int next = progress + 1;
        if (next >= page.getGerminationInterval()) {
            blockEntity.setInputA(blockEntity.getInputA() - cost[0]);
            blockEntity.setInputB(blockEntity.getInputB() - cost[1]);
            generateProducts(recipe, blockEntity);
            setProgress(0);
        } else {
            setProgress(next);
        }
        blockEntity.setChangedWithoutSync();
    }

    @Override
    public void onInactive(TransformerBlockEntity blockEntity) {
        if (progress != 0) {
            setProgress(0);
        }
    }

    @Override
    public boolean shouldSuppressTransformingConsumption(TransformerBlockEntity blockEntity) {
        return progress > 0;
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putInt("GerminatingProgress", progress);
    }

    @Override
    public void load(CompoundTag tag) {
        progress = tag.getInt("GerminatingProgress");
    }

    @Override
    public void writeUpdateTag(CompoundTag tag) {
        tag.putInt("GerminatingProgress", progress);
    }
}
