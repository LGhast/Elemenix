package net.lghast.elemenix.common.system.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SoultractingRecipeSerializer implements RecipeSerializer<SoultractingRecipe> {
    @Override
    public @NotNull MapCodec<SoultractingRecipe> codec() {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC.fieldOf("input").forGetter(SoultractingRecipe::input),
                Codec.INT.optionalFieldOf("input_count", 1).forGetter(SoultractingRecipe::inputCount),
                ItemStack.OPTIONAL_CODEC.optionalFieldOf("exuvia", ItemStack.EMPTY)
                        .forGetter(SoultractingRecipe::exuvia),
                Codec.INT.fieldOf("soul").forGetter(SoultractingRecipe::soul)
        ).apply(instance, SoultractingRecipe::new));
    }

    @Override
    public @NotNull StreamCodec<RegistryFriendlyByteBuf, SoultractingRecipe> streamCodec() {
        return new StreamCodec<>() {
            @Override
            public @NotNull SoultractingRecipe decode(RegistryFriendlyByteBuf buffer) {
                Ingredient input = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
                int inputCount = buffer.readVarInt();
                ItemStack exuvia = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
                int soul = buffer.readVarInt();
                return new SoultractingRecipe(input, inputCount, exuvia, soul);
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buffer, SoultractingRecipe recipe) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.input());
                buffer.writeVarInt(recipe.inputCount());
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, recipe.exuvia());
                buffer.writeVarInt(recipe.soul());
            }
        };
    }
}
