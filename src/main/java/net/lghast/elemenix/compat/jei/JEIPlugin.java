package net.lghast.elemenix.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.lghast.elemenix.common.system.recipe.GerminatingRecipe;
import net.lghast.elemenix.common.system.recipe.MineralizingRecipe;
import net.lghast.elemenix.common.system.recipe.SoultractingRecipe;
import net.lghast.elemenix.compat.jei.category.*;
import net.lghast.elemenix.compat.jei.recipe.*;
import net.lghast.elemenix.config.CommonConfig;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.register.content.ModBlocks;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.system.ModRecipes;
import net.lghast.elemenix.core.Elemenix;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
@SuppressWarnings("unused")
public class JEIPlugin implements IModPlugin {

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("elemenix", "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new EnrichingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new TransformingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new MineralizingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new GerminatingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new SoultractingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new SoulAssemblyRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(EnrichingRecipeCategory.TYPE, getEnrichingRecipes());
        registration.addRecipes(TransformingRecipeCategory.TYPE, getTransformingRecipes());
        registration.addRecipes(MineralizingRecipeCategory.TYPE, getMineralizingRecipes());
        registration.addRecipes(GerminatingRecipeCategory.TYPE, getGerminatingRecipes());
        registration.addRecipes(SoultractingRecipeCategory.TYPE, getSoultractingRecipes());
        registration.addRecipes(SoulAssemblyRecipeCategory.TYPE, getSoulAssemblyRecipes());

        registration.addItemStackInfo(new ItemStack(ModBlocks.ELEMENIC_CHANNEL.get()),
                Component.translatable("description.elemenix.elemenic_channel"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.ELEMENIC_COMPARATOR.get()),
                Component.translatable("description.elemenix.elemenic_comparator"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.ELEMENIC_DECONSTRUCTOR.get()),
                Component.translatable("description.elemenix.elemenic_deconstructor"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.ELEMENIC_EJECTOR.get()),
                Component.translatable("description.elemenix.elemenic_ejector"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.ELEMENIC_ENRICHER.get()),
                Component.translatable("description.elemenix.elemenic_enricher"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.ELEMENIC_INFUSER.get()),
                Component.translatable("description.elemenix.elemenic_infuser"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.ELEMENIC_OUTLET.get()),
                Component.translatable("description.elemenix.elemenic_outlet"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.ELEMENIC_PRESSURIZED_OUTLET.get()),
                Component.translatable("description.elemenix.elemenic_pressurized_outlet"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.ELEMENIC_SHUNT.get()),
                Component.translatable("description.elemenix.elemenic_shunt"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.ELEMENIC_TANK.get()),
                Component.translatable("description.elemenix.elemenic_tank"));

        registration.addItemStackInfo(new ItemStack(ModBlocks.GEOLOGICAL_SIMULATOR.get()),
                Component.translatable("description.elemenix.geological_simulator"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.METALLURGICAL_ACTIVATOR.get()),
                Component.translatable("description.elemenix.metallurgical_activator"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.GERMINAL_ACCELERATOR.get()),
                Component.translatable("description.elemenix.germinal_accelerator"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.TRANSPIRING_INCINERATOR.get()),
                Component.translatable("description.elemenix.transpiring_incinerator"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.OPTICAL_CAPTURER.get()),
                Component.translatable("description.elemenix.optical_capturer"));

        registration.addItemStackInfo(new ItemStack(ModBlocks.SUBSTANCE_PRINTER.get()),
                Component.translatable("description.elemenix.substance_printer"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.WITCHCRAFT_PRINTER.get()),
                Component.translatable("description.elemenix.witchcraft_printer"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.MEMORIZER_REPLICATOR.get()),
                Component.translatable("description.elemenix.memorizer_replicator"));

        registration.addItemStackInfo(new ItemStack(ModItems.ELEMENIC_MEMORIZER.get()),
                Component.translatable("description.elemenix.elemenic_memorizer"));
        registration.addItemStackInfo(new ItemStack(ModItems.WITCHCRAFT_MEMORIZER.get()),
                Component.translatable("description.elemenix.witchcraft_memorizer"));
        registration.addItemStackInfo(new ItemStack(ModItems.WITCHCRAFT_TROVE.get()),
                Component.translatable("description.elemenix.witchcraft_trove"));
        registration.addItemStackInfo(new ItemStack(ModItems.MEMORY_BURNER.get()),
                Component.translatable("description.elemenix.memory_burner"));
        registration.addItemStackInfo(new ItemStack(ModItems.MEMORY_REGISTRAR.get()),
                Component.translatable("description.elemenix.memory_registrar"));
        registration.addItemStackInfo(new ItemStack(ModItems.ELEMENIC_STORAGE.get()),
                Component.translatable("description.elemenix.elemenic_storage"));
        registration.addItemStackInfo(new ItemStack(ModItems.REMOTE_ELEMENIC_STORAGE.get()),
                Component.translatable("description.elemenix.remote_elemenic_storage"));
        registration.addItemStackInfo(new ItemStack(ModItems.ELEMENIC_SCANNER.get()),
                Component.translatable("description.elemenix.elemenic_scanner"));
        registration.addItemStackInfo(new ItemStack(ModItems.SCANNING_STORAGE.get()),
                Component.translatable("description.elemenix.scanning_storage"));
        registration.addItemStackInfo(new ItemStack(ModItems.ANALYSIS_TERMINAL.get()),
                Component.translatable("description.elemenix.analysis_terminal"));
        registration.addItemStackInfo(new ItemStack(ModItems.ANALYZING_CHIP.get()),
                Component.translatable("description.elemenix.analyzing_chip"));
        registration.addItemStackInfo(new ItemStack(ModItems.TRANSFORMING_CHIP.get()),
                Component.translatable("description.elemenix.transforming_chip"));
        registration.addItemStackInfo(new ItemStack(ModItems.THROTTLE_VALVE.get()),
                Component.translatable("description.elemenix.throttle_valve"));
        registration.addItemStackInfo(new ItemStack(ModItems.FLOW_STRAIGHTENER.get()),
                Component.translatable("description.elemenix.flow_straightener"));
        registration.addItemStackInfo(new ItemStack(ModItems.FONDANT_CAKE.get()),
                Component.translatable("description.elemenix.fondant_cake"));
        registration.addItemStackInfo(new ItemStack(ModItems.MEMORIZER_BOX.get()),
                Component.translatable("description.elemenix.memorizer_box"));
        registration.addItemStackInfo(new ItemStack(ModItems.PISTON_PUMP.get()),
                Component.translatable("description.elemenix.piston_pump"));
        registration.addItemStackInfo(new ItemStack(ModItems.PRINTER_NOZZLE.get()),
                Component.translatable("description.elemenix.printer_nozzle"));
        registration.addItemStackInfo(new ItemStack(ModItems.WRENCH.get()),
                Component.translatable("description.elemenix.wrench"));
        registration.addItemStackInfo(new ItemStack(ModItems.ANALYTICAL_WRENCH.get()),
                Component.translatable("description.elemenix.analytical_wrench"));

        registration.addItemStackInfo(new ItemStack(ModItems.ELEMENIC_ANALYZER.get()),
                Component.translatable("description.elemenix.elemenic_analyzer"));
        registration.addItemStackInfo(new ItemStack(ModItems.PREDECESSORS_BEQUEST.get()),
                Component.translatable("description.elemenix.predecessors_bequest"));
        registration.addItemStackInfo(new ItemStack(ModItems.ORGANIX_ESSENCE.get()),
                Component.translatable("description.elemenix.organix_essence"));
        registration.addItemStackInfo(new ItemStack(ModItems.TERRIX_ESSENCE.get()),
                Component.translatable("description.elemenix.terrix_essence"));
        registration.addItemStackInfo(new ItemStack(ModItems.FLUMIX_ESSENCE.get()),
                Component.translatable("description.elemenix.flumix_essence"));
        registration.addItemStackInfo(new ItemStack(ModItems.METALLIX_ESSENCE.get()),
                Component.translatable("description.elemenix.metallix_essence"));
        registration.addItemStackInfo(new ItemStack(ModItems.ENERGIX_ESSENCE.get()),
                Component.translatable("description.elemenix.energix_essence"));
        registration.addItemStackInfo(new ItemStack(ModItems.ARCANIX_ESSENCE.get()),
                Component.translatable("description.elemenix.arcanix_essence"));
        registration.addItemStackInfo(new ItemStack(ModItems.ORGANIX_ESSENPLEX.get()),
                Component.translatable("description.elemenix.organix_essenplex"));
        registration.addItemStackInfo(new ItemStack(ModItems.TERRIX_ESSENPLEX.get()),
                Component.translatable("description.elemenix.terrix_essenplex"));
        registration.addItemStackInfo(new ItemStack(ModItems.FLUMIX_ESSENPLEX.get()),
                Component.translatable("description.elemenix.flumix_essenplex"));
        registration.addItemStackInfo(new ItemStack(ModItems.METALLIX_ESSENPLEX.get()),
                Component.translatable("description.elemenix.metallix_essenplex"));
        registration.addItemStackInfo(new ItemStack(ModItems.ENERGIX_ESSENPLEX.get()),
                Component.translatable("description.elemenix.energix_essenplex"));
        registration.addItemStackInfo(new ItemStack(ModItems.ARCANIX_ESSENPLEX.get()),
                Component.translatable("description.elemenix.arcanix_essenplex"));
        registration.addItemStackInfo(new ItemStack(ModItems.ELEMENIC_EQUILIBRIUM.get()),
                Component.translatable("description.elemenix.elemenic_equilibrium"));
        registration.addItemStackInfo(new ItemStack(ModItems.ELEMENIC_EQUILIPLEX.get()),
                Component.translatable("description.elemenix.elemenic_equiliplex"));
        registration.addItemStackInfo(new ItemStack(ModItems.ELEMENIC_CHAOS.get()),
                Component.translatable("description.elemenix.elemenic_chaos"));
        registration.addItemStackInfo(new ItemStack(ModItems.NULLVOID.get()),
                Component.translatable("description.elemenix.nullvoid"));
        registration.addItemStackInfo(new ItemStack(ModItems.SOUL_WISP.get()),
                Component.translatable("description.elemenix.soul_wisp"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.TRANSPIRING_INCINERATOR.get()),
                SoultractingRecipeCategory.TYPE, SoulAssemblyRecipeCategory.TYPE);
    }

    private List<MineralizingRecipe> getMineralizingRecipes() {
        List<MineralizingRecipe> recipes = new ArrayList<>();
        Level level = Minecraft.getInstance().level;
        if (level != null) {
            for (RecipeHolder<MineralizingRecipe> holder :
                    level.getRecipeManager().getAllRecipesFor(ModRecipes.MINERALIZING.get())) {
                recipes.add(holder.value());
            }
        }
        return recipes;
    }

    private List<GerminatingRecipe> getGerminatingRecipes() {
        List<GerminatingRecipe> recipes = new ArrayList<>();
        Level level = Minecraft.getInstance().level;
        if (level != null) {
            for (RecipeHolder<GerminatingRecipe> holder :
                    level.getRecipeManager().getAllRecipesFor(ModRecipes.GERMINATING.get())) {
                recipes.add(holder.value());
            }
        }
        return recipes;
    }

    private List<SoultractingRecipe> getSoultractingRecipes() {
        List<SoultractingRecipe> recipes = new ArrayList<>();
        Level level = Minecraft.getInstance().level;
        if (level != null) {
            for (RecipeHolder<SoultractingRecipe> holder :
                    level.getRecipeManager().getAllRecipesFor(ModRecipes.SOULTRACTING.get())) {
                recipes.add(holder.value());
            }
        }
        return recipes;
    }

    private List<SoulAssemblyRecipe> getSoulAssemblyRecipes() {
        return List.of(new SoulAssemblyRecipe(CommonConfig.TI_SOUL_ASSEMBLY_COST.get()));
    }

    private List<TransformingRecipe> getTransformingRecipes() {
        List<TransformingRecipe> recipes = new ArrayList<>();
        int essenceValue = BaseResolver.ESSENCE_VALUE;

        recipes.add(new TransformingRecipe(
                Ingredient.of(ModBlocks.GEOLOGICAL_SIMULATOR.asItem()),
                Elemenix.METALLIX,
                Elemenix.FLUMIX,
                essenceValue,
                new ItemStack(ModItems.TERRIX_ESSENCE.asItem())
        ));

        recipes.add(new TransformingRecipe(
                Ingredient.of(ModBlocks.METALLURGICAL_ACTIVATOR.asItem()),
                Elemenix.TERRIX,
                Elemenix.ENERGIX,
                essenceValue,
                new ItemStack(ModItems.METALLIX_ESSENCE.asItem())
        ));

        recipes.add(new TransformingRecipe(
                Ingredient.of(ModBlocks.GERMINAL_ACCELERATOR.asItem()),
                Elemenix.FLUMIX,
                Elemenix.TERRIX,
                essenceValue,
                new ItemStack(ModItems.ORGANIX_ESSENCE.asItem())
        ));

        recipes.add(new TransformingRecipe(
                Ingredient.of(ModBlocks.TRANSPIRING_INCINERATOR.asItem()),
                Elemenix.ORGANIX,
                Elemenix.ENERGIX,
                essenceValue,
                new ItemStack(ModItems.FLUMIX_ESSENCE.asItem())
        ));

        recipes.add(new TransformingRecipe(
                Ingredient.of(ModBlocks.OPTICAL_CAPTURER.asItem()),
                Elemenix.FLUMIX,
                Elemenix.ORGANIX,
                essenceValue,
                new ItemStack(ModItems.ENERGIX_ESSENCE.asItem())
        ));

        return recipes;
    }

    private List<EnrichingRecipe> getEnrichingRecipes() {
        List<EnrichingRecipe> recipes = new ArrayList<>();
        int essenceValue = BaseResolver.ESSENCE_VALUE;
        int essenplexValue = essenceValue * 9;

        recipes.add(new EnrichingRecipe(
                Elemenix.ORGANIX,
                essenceValue,
                new ItemStack(ModItems.ORGANIX_ESSENCE.get()),
                false
        ));
        recipes.add(new EnrichingRecipe(
                Elemenix.TERRIX,
                essenceValue,
                new ItemStack(ModItems.TERRIX_ESSENCE.get()),
                false
        ));
        recipes.add(new EnrichingRecipe(
                Elemenix.FLUMIX,
                essenceValue,
                new ItemStack(ModItems.FLUMIX_ESSENCE.get()),
                false
        ));
        recipes.add(new EnrichingRecipe(
                Elemenix.METALLIX,
                essenceValue,
                new ItemStack(ModItems.METALLIX_ESSENCE.get()),
                false
        ));
        recipes.add(new EnrichingRecipe(
                Elemenix.ENERGIX,
                essenceValue,
                new ItemStack(ModItems.ENERGIX_ESSENCE.get()),
                false
        ));
        recipes.add(new EnrichingRecipe(
                Elemenix.ARCANIX,
                essenceValue,
                new ItemStack(ModItems.ARCANIX_ESSENCE.get()),
                false
        ));

        recipes.add(new EnrichingRecipe(
                Elemenix.ORGANIX,
                essenplexValue,
                new ItemStack(ModItems.ORGANIX_ESSENPLEX.get()),
                true
        ));
        recipes.add(new EnrichingRecipe(
                Elemenix.TERRIX,
                essenplexValue,
                new ItemStack(ModItems.TERRIX_ESSENPLEX.get()),
                true
        ));
        recipes.add(new EnrichingRecipe(
                Elemenix.FLUMIX,
                essenplexValue,
                new ItemStack(ModItems.FLUMIX_ESSENPLEX.get()),
                true
        ));
        recipes.add(new EnrichingRecipe(
                Elemenix.METALLIX,
                essenplexValue,
                new ItemStack(ModItems.METALLIX_ESSENPLEX.get()),
                true
        ));
        recipes.add(new EnrichingRecipe(
                Elemenix.ENERGIX,
                essenplexValue,
                new ItemStack(ModItems.ENERGIX_ESSENPLEX.get()),
                true
        ));
        recipes.add(new EnrichingRecipe(
                Elemenix.ARCANIX,
                essenplexValue,
                new ItemStack(ModItems.ARCANIX_ESSENPLEX.get()),
                true
        ));

        return recipes;
    }
}
