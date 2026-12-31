package net.lghast.elemenix.common.system.recipe;

import net.lghast.elemenix.register.system.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public record SoultractingRecipe(Ingredient input, int inputCount, ItemStack exuvia, int soul) implements Recipe<RecipeInput> {
    public SoultractingRecipe {
        if (inputCount < 1) inputCount = 1;
        if (soul < 0) soul = 0;
    }

    @Nullable
    public static SoultractingRecipe findRecipe(Level level, ItemStack inputStack) {
        if (inputStack.isEmpty()) return null;
        for (RecipeHolder<SoultractingRecipe> holder :
                level.getRecipeManager().getAllRecipesFor(ModRecipes.SOULTRACTING.get())) {
            SoultractingRecipe recipe = holder.value();
            if (recipe.input().test(inputStack) && inputStack.getCount() >= recipe.inputCount()) {
                return recipe;
            }
        }
        return null;
    }

    public static boolean isInput(Level level, ItemStack inputStack) {
        if (inputStack.isEmpty()) return false;
        for (RecipeHolder<SoultractingRecipe> holder :
                level.getRecipeManager().getAllRecipesFor(ModRecipes.SOULTRACTING.get())) {
            if (holder.value().input().test(inputStack)) return true;
        }
        return false;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipes.SOULTRACTING_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return ModRecipes.SOULTRACTING.get();
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        if (input.isEmpty()) return false;
        ItemStack stack = input.getItem(0);
        return !stack.isEmpty() && this.input().test(stack) && stack.getCount() >= inputCount();
    }

    @Override
    public @NotNull ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return exuvia.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, input);
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.Provider registries) {
        return exuvia.copy();
    }
}
