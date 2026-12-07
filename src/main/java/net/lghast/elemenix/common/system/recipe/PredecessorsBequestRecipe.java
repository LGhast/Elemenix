package net.lghast.elemenix.common.system.recipe;

import net.lghast.elemenix.common.content.item.AnalyzerItem;
import net.lghast.elemenix.common.content.item.PredecessorsBequestItem;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.system.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;

@ParametersAreNonnullByDefault
public class PredecessorsBequestRecipe extends ShapelessRecipe {
    public PredecessorsBequestRecipe(ShapelessRecipe recipe) {
        super(recipe.getGroup(), recipe.category(),
                new ItemStack(ModItems.PREDECESSORS_BEQUEST.get()), recipe.getIngredients());
    }

    @Override
    public @NotNull ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);

        ItemStack analyzer = ItemStack.EMPTY;
        List<ItemStack> memorizers = new ArrayList<>(2);
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof AnalyzerItem && analyzer.isEmpty()) {
                analyzer = stack;
            } else if (stack.is(ModItems.ELEMENIC_MEMORIZER) && memorizers.size() < 2) {
                memorizers.add(stack);
            } else {
                return result;
            }
        }

        if (analyzer.isEmpty() || memorizers.size() != 2) {
            return result;
        }
        return PredecessorsBequestItem.create(List.of(analyzer, memorizers.get(0), memorizers.get(1)));
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipes.PREDECESSORS_BEQUEST_SERIALIZER.get();
    }
}
