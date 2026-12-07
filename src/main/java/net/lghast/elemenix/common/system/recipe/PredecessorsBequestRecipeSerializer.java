package net.lghast.elemenix.common.system.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.jetbrains.annotations.NotNull;

public class PredecessorsBequestRecipeSerializer implements RecipeSerializer<PredecessorsBequestRecipe> {
    private static final MapCodec<PredecessorsBequestRecipe> CODEC =
            new ShapelessRecipe.Serializer().codec().xmap(PredecessorsBequestRecipe::new, recipe -> recipe);

    private static final StreamCodec<RegistryFriendlyByteBuf, PredecessorsBequestRecipe> STREAM_CODEC =
            new ShapelessRecipe.Serializer().streamCodec().map(PredecessorsBequestRecipe::new, recipe -> recipe);

    @Override
    public @NotNull MapCodec<PredecessorsBequestRecipe> codec() {
        return CODEC;
    }

    @Override
    public @NotNull StreamCodec<RegistryFriendlyByteBuf, PredecessorsBequestRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
