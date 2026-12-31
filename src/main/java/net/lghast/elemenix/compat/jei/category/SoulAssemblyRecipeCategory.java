package net.lghast.elemenix.compat.jei.category;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.lghast.elemenix.compat.jei.recipe.SoulAssemblyRecipe;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.register.content.ModBlocks;
import net.lghast.elemenix.register.content.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@OnlyIn(Dist.CLIENT)
@ParametersAreNonnullByDefault
public class SoulAssemblyRecipeCategory implements IRecipeCategory<SoulAssemblyRecipe> {
    public static final RecipeType<SoulAssemblyRecipe> TYPE =
            RecipeType.create("elemenix", "soul_assembly", SoulAssemblyRecipe.class);

    private static final ResourceLocation BACKGROUND_LOCATION =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/jei/soul_assembly_jei.png");

    private static final int WIDTH = 120;
    private static final int HEIGHT = 74;
    private static final int OUTPUT_X = 52;
    private static final int OUTPUT_Y = 50;
    private static final int SOUL_TEXT_X = 34;
    private static final int SOUL_TEXT_Y = 13;

    private final IDrawable background;
    private final IDrawable icon;
    private final Component localizedName;

    public SoulAssemblyRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.drawableBuilder(BACKGROUND_LOCATION, 0, 0, WIDTH, HEIGHT)
                .setTextureSize(WIDTH, HEIGHT)
                .build();
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.TRANSPIRING_INCINERATOR.get()));
        this.localizedName = Component.translatable("jei.category.elemenix.soul_assembly");
    }

    @Override
    public @NotNull RecipeType<SoulAssemblyRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return localizedName;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    @Nullable
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SoulAssemblyRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y)
                .addItemStack(new ItemStack(ModItems.SOUL_WISP.get()))
                .setSlotName("output");
    }

    @Override
    public void draw(SoulAssemblyRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        if (background != null) {
            background.draw(guiGraphics, 0, 0);
        }

        Font font = Minecraft.getInstance().font;
        guiGraphics.drawString(font, ModUtils.formatNumber(recipe.soul()), SOUL_TEXT_X, SOUL_TEXT_Y,
                Palette.SOUL, false);
    }
}
