package net.lghast.elemenix.compat.jei.category;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.lghast.elemenix.client.render.ScaledText;
import net.lghast.elemenix.common.system.recipe.SoultractingRecipe;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.core.Elemenix;
import net.lghast.elemenix.register.content.ModBlocks;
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
public class SoultractingRecipeCategory implements IRecipeCategory<SoultractingRecipe> {
    public static final RecipeType<SoultractingRecipe> TYPE =
            RecipeType.create("elemenix", "soultracting", SoultractingRecipe.class);

    private static final ResourceLocation BACKGROUND_LOCATION =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/jei/soultracting_jei.png");
    private static final ResourceLocation NONE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/none.png");

    private static final int WIDTH = 176;
    private static final int HEIGHT = 74;
    private static final int INPUT_X = 26;
    private static final int INPUT_Y = 37;
    private static final int EXUVIA_X = 136;
    private static final int EXUVIA_Y = 37;
    private static final int SOUL_TEXT_X = 88;
    private static final int SOUL_TEXT_Y = 41;
    private static final int SOUL_TEXT_MAX_WIDTH = 25;
    private static final int ENERGIX_TEXT_Y = 17;
    private static final int ENERGIX_TEXT_MAX_WIDTH = 94;

    private final IDrawable background;
    private final IDrawable icon;
    private final Component localizedName;

    public SoultractingRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.drawableBuilder(BACKGROUND_LOCATION, 0, 0, WIDTH, HEIGHT)
                .setTextureSize(WIDTH, HEIGHT)
                .build();
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.TRANSPIRING_INCINERATOR.get()));
        this.localizedName = Component.translatable("jei.category.elemenix.soultracting");
    }

    @Override
    public @NotNull RecipeType<SoultractingRecipe> getRecipeType() {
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
    public void setRecipe(IRecipeLayoutBuilder builder, SoultractingRecipe recipe, IFocusGroup focuses) {
        ItemStack[] inputs = recipe.input().getItems();
        if (inputs.length > 0) {
            ItemStack inputStack = inputs[0].copy();
            inputStack.setCount(Math.max(1, recipe.inputCount()));
            builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X, INPUT_Y)
                    .addItemStack(inputStack)
                    .setSlotName("input");
        } else {
            builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X, INPUT_Y)
                    .addIngredients(recipe.input())
                    .setSlotName("input");
        }

        if (!recipe.exuvia().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, EXUVIA_X, EXUVIA_Y)
                    .addItemStack(recipe.exuvia())
                    .setSlotName("exuvia");
        }
    }

    @Override
    public void draw(SoultractingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        if (background != null) {
            background.draw(guiGraphics, 0, 0);
        }
        if (recipe.exuvia().isEmpty()) {
            guiGraphics.blit(NONE_TEXTURE, EXUVIA_X, EXUVIA_Y, 0, 0, 16, 16, 16, 16);
        }

        Font font = Minecraft.getInstance().font;
        String soulText = ModUtils.formatNumber(recipe.soul());
        ScaledText.Fit soulFit = ScaledText.Fit.of(font, soulText, SOUL_TEXT_MAX_WIDTH, 0.0f);
        ScaledText.render(guiGraphics, font, soulFit, SOUL_TEXT_X, SOUL_TEXT_Y, Palette.SOUL, false);

        String costText = Component.translatable("jei.elemenix.soultracting.energix_cost",
                ModUtils.formatNumber(2L * recipe.soul())).getString();
        ScaledText.Fit costFit = ScaledText.Fit.of(font, costText, ENERGIX_TEXT_MAX_WIDTH, 0.0f);
        ScaledText.renderCentered(guiGraphics, font, costFit, WIDTH / 2, ENERGIX_TEXT_Y,
                Elemenix.ENERGIX.getColor(), false);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, SoultractingRecipe recipe, IRecipeSlotsView recipeSlotsView,
                           double mouseX, double mouseY) {
        if (recipe.exuvia().isEmpty()
                && mouseX >= EXUVIA_X && mouseX < EXUVIA_X + 16
                && mouseY >= EXUVIA_Y && mouseY < EXUVIA_Y + 16) {
            tooltip.add(Component.translatable("jei.elemenix.soultracting.no_exuvia"));
        }
    }
}
