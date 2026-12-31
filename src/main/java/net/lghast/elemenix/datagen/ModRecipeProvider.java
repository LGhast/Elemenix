package net.lghast.elemenix.datagen;

import net.lghast.elemenix.register.content.ModBlocks;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.system.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Items;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.concurrent.CompletableFuture;

@ParametersAreNonnullByDefault
public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pRegistries) {
        super(pOutput, pRegistries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ANALYZING_CHIP.get(), 1)
                .pattern(" R ")
                .pattern("IDI")
                .pattern(" R ")
                .define('D', Items.DIAMOND)
                .define('I', Items.IRON_INGOT)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_diamond", has(Items.DIAMOND))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TRANSFORMING_CHIP.get(), 1)
                .pattern("AR ")
                .pattern("RN ")
                .pattern("   ")
                .define('A', ModItems.ANALYZING_CHIP)
                .define('N', Items.NETHERITE_SCRAP)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_analyzing_chip", has(ModItems.ANALYZING_CHIP))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELEMENIC_ANALYZER.get(), 1)
                .pattern("ABC")
                .pattern(" D ")
                .pattern("EFG")
                .define('D', ModItems.ANALYZING_CHIP)
                .define('A', ModTags.TERRIX_MATERIALS)
                .define('B', ModTags.ORGANIX_MATERIALS)
                .define('C', ModTags.ENERGIX_MATERIALS)
                .define('E', ModTags.METALLIX_MATERIALS)
                .define('F', ModTags.ARCANIX_MATERIALS)
                .define('G', ModTags.FLUMIX_MATERIALS)
                .unlockedBy("has_analyzing_chip", has(ModItems.ANALYZING_CHIP))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELEMENIC_STORAGE.get(), 1)
                .pattern(" B ")
                .pattern("NDN")
                .pattern(" N ")
                .define('D', ModItems.ANALYZING_CHIP)
                .define('N', Items.QUARTZ)
                .define('B', Items.BLAZE_POWDER)
                .unlockedBy("has_analyzing_chip", has(ModItems.ANALYZING_CHIP))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.REMOTE_ELEMENIC_STORAGE.get(), 1)
                .pattern(" B ")
                .pattern("NDN")
                .pattern("ENE")
                .define('D', ModItems.ANALYZING_CHIP)
                .define('N', Items.QUARTZ)
                .define('B', Items.BLAZE_POWDER)
                .define('E', Items.ENDER_EYE)
                .unlockedBy("has_storage", has(ModItems.ELEMENIC_STORAGE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ANALYSIS_TERMINAL.get(), 1)
                .pattern(" N ")
                .pattern("DCD")
                .pattern(" N ")
                .define('D', ModItems.ANALYZING_CHIP)
                .define('N', Items.NETHERITE_INGOT)
                .define('C', ModItems.ELEMENIC_CHAOS)
                .unlockedBy("has_elemenic_chaos", has(ModItems.ELEMENIC_CHAOS))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELEMENIC_ANALYZER.get(), 1)
                .pattern("ABC")
                .pattern(" D ")
                .pattern("EFG")
                .define('D', ModItems.ANALYZING_CHIP)
                .define('A', ModItems.TERRIX_ESSENCE)
                .define('B', ModItems.ORGANIX_ESSENCE)
                .define('C', ModItems.ENERGIX_ESSENCE)
                .define('E', ModItems.METALLIX_ESSENCE)
                .define('F', ModItems.ARCANIX_ESSENCE)
                .define('G', ModItems.FLUMIX_ESSENCE)
                .unlockedBy("has_analyzing_chip", has(ModItems.ANALYZING_CHIP))
                .save(recipeOutput, "elemenic_analyzer_from_essences");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELEMENIC_MEMORIZER.get(), 1)
                .pattern("A A")
                .pattern("CRC")
                .pattern("CCC")
                .define('A', Items.AMETHYST_SHARD)
                .define('R', Items.COMPARATOR)
                .define('C', Items.COPPER_INGOT)
                .unlockedBy("has_redstone_comparator", has(Items.COMPARATOR))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WITCHCRAFT_MEMORIZER.get(), 1)
                .pattern("A A")
                .pattern("CRC")
                .pattern("CCC")
                .define('A', ModItems.WITCHCRAFT_TROVE)
                .define('R', Items.COMPARATOR)
                .define('C', Items.COPPER_INGOT)
                .unlockedBy("has_witchcraft_trove", has(ModItems.WITCHCRAFT_TROVE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MEMORIZER_BOX.get(), 1)
                .pattern("ISI")
                .pattern("CIC")
                .pattern("   ")
                .define('I', Items.IRON_INGOT)
                .define('S', ModTags.C_SLIMEBALLS)
                .define('C', Items.COPPER_INGOT)
                .unlockedBy("has_elemenic_memorizer", has(ModItems.ELEMENIC_MEMORIZER))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MEMORIZER_BOX.get(), 1)
                .pattern("ISI")
                .pattern("CIC")
                .pattern("   ")
                .define('I', Items.IRON_INGOT)
                .define('S', ModTags.C_SLIME_BALLS)
                .define('C', Items.COPPER_INGOT)
                .unlockedBy("has_elemenic_memorizer", has(ModItems.ELEMENIC_MEMORIZER))
                .save(recipeOutput, "memorizer_box_from_slime_balls");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MEMORY_BURNER.get(), 1)
                .pattern("A A")
                .pattern("RDR")
                .pattern(" I ")
                .define('A', Items.AMETHYST_SHARD)
                .define('R', Items.REDSTONE)
                .define('D', Items.DIAMOND)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_elemenic_memorizer", has(ModItems.ELEMENIC_MEMORIZER))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ORGANIX_ESSENPLEX.get(), 1)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.ORGANIX_ESSENCE)
                .unlockedBy("has_organix_essence", has(ModItems.ORGANIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TERRIX_ESSENPLEX.get(), 1)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.TERRIX_ESSENCE)
                .unlockedBy("has_terrix_essence", has(ModItems.TERRIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUMIX_ESSENPLEX.get(), 1)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.FLUMIX_ESSENCE)
                .unlockedBy("has_flumix_essence", has(ModItems.FLUMIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.METALLIX_ESSENPLEX.get(), 1)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.METALLIX_ESSENCE)
                .unlockedBy("has_metallix_essence", has(ModItems.METALLIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ENERGIX_ESSENPLEX.get(), 1)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.ENERGIX_ESSENCE)
                .unlockedBy("has_energix_essence", has(ModItems.ENERGIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ARCANIX_ESSENPLEX.get(), 1)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.ARCANIX_ESSENCE)
                .unlockedBy("has_arcanix_essence", has(ModItems.ARCANIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELEMENIC_EQUILIPLEX.get(), 1)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.ELEMENIC_EQUILIBRIUM)
                .unlockedBy("has_elemenic_equilibrium", has(ModItems.ELEMENIC_EQUILIBRIUM))
                .save(recipeOutput, "elemenic_equiliplex_from_equilibrium");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELEMENIC_CHAOS.get(), 1)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.ELEMENIC_EQUILIPLEX)
                .unlockedBy("has_elemenic_equiliplex", has(ModItems.ELEMENIC_EQUILIPLEX))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ELEMENIC_EQUILIBRIUM.get(), 1)
                .requires(ModItems.ORGANIX_ESSENCE)
                .requires(ModItems.TERRIX_ESSENCE)
                .requires(ModItems.FLUMIX_ESSENCE)
                .requires(ModItems.METALLIX_ESSENCE)
                .requires(ModItems.ENERGIX_ESSENCE)
                .requires(ModItems.ARCANIX_ESSENCE)
                .unlockedBy("has_elemenic_analyzer", has(ModItems.ELEMENIC_ANALYZER))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ELEMENIC_EQUILIPLEX.get(), 1)
                .requires(ModItems.ORGANIX_ESSENPLEX)
                .requires(ModItems.TERRIX_ESSENPLEX)
                .requires(ModItems.FLUMIX_ESSENPLEX)
                .requires(ModItems.METALLIX_ESSENPLEX)
                .requires(ModItems.ENERGIX_ESSENPLEX)
                .requires(ModItems.ARCANIX_ESSENPLEX)
                .unlockedBy("has_elemenic_analyzer", has(ModItems.ELEMENIC_ANALYZER))
                .save(recipeOutput, "elemenic_equiliplex");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ELEMENIC_ANALYZER.get(), 1)
                .requires(ModItems.ANALYZING_CHIP, 1)
                .requires(ModItems.ELEMENIC_EQUILIBRIUM)
                .unlockedBy("has_elemenic_equilibrium", has(ModItems.ELEMENIC_EQUILIBRIUM))
                .save(recipeOutput, "elemenic_analyzer_from_equilibrium");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.GEOLOGICAL_SIMULATOR.get(), 1)
                .pattern(" G ")
                .pattern("ABC")
                .pattern("ITI")
                .define('I', Items.IRON_INGOT)
                .define('G', Items.GLASS)
                .define('T', ModItems.TRANSFORMING_CHIP)
                .define('A', ModItems.METALLIX_ESSENCE)
                .define('B', ModItems.TERRIX_ESSENCE)
                .define('C', ModItems.FLUMIX_ESSENCE)
                .unlockedBy("has_terrix_essence", has(ModItems.TERRIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.METALLURGICAL_ACTIVATOR.get(), 1)
                .pattern(" G ")
                .pattern("ABC")
                .pattern("ITI")
                .define('I', Items.IRON_INGOT)
                .define('G', Items.GLASS)
                .define('T', ModItems.TRANSFORMING_CHIP)
                .define('A', ModItems.TERRIX_ESSENCE)
                .define('B', ModItems.METALLIX_ESSENCE)
                .define('C', ModItems.ENERGIX_ESSENCE)
                .unlockedBy("has_energix_essence", has(ModItems.ENERGIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.GERMINAL_ACCELERATOR.get(), 1)
                .pattern(" G ")
                .pattern("ABC")
                .pattern("ITI")
                .define('I', Items.IRON_INGOT)
                .define('G', Items.GLASS)
                .define('T', ModItems.TRANSFORMING_CHIP)
                .define('A', ModItems.TERRIX_ESSENCE)
                .define('B', ModItems.ORGANIX_ESSENCE)
                .define('C', ModItems.FLUMIX_ESSENCE)
                .unlockedBy("has_organix_essence", has(ModItems.ORGANIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.TRANSPIRING_INCINERATOR.get(), 1)
                .pattern(" G ")
                .pattern("ABC")
                .pattern("ITI")
                .define('I', Items.IRON_INGOT)
                .define('G', Items.GLASS)
                .define('T', ModItems.TRANSFORMING_CHIP)
                .define('A', ModItems.ORGANIX_ESSENCE)
                .define('B', ModItems.FLUMIX_ESSENCE)
                .define('C', ModItems.ENERGIX_ESSENCE)
                .unlockedBy("has_flumix_essence", has(ModItems.FLUMIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.OPTICAL_CAPTURER.get(), 1)
                .pattern(" D ")
                .pattern("ABC")
                .pattern("ITI")
                .define('I', Items.IRON_INGOT)
                .define('D', Items.DAYLIGHT_DETECTOR)
                .define('T', ModItems.TRANSFORMING_CHIP)
                .define('A', ModItems.ORGANIX_ESSENCE)
                .define('B', ModItems.ENERGIX_ESSENCE)
                .define('C', ModItems.FLUMIX_ESSENCE)
                .unlockedBy("has_energix_essence", has(ModItems.ENERGIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELEMENIC_INFUSER.get(), 1)
                .pattern(" H ")
                .pattern(" R ")
                .pattern("   ")
                .define('H', Items.HOPPER)
                .define('R', ModBlocks.ELEMENIC_DECONSTRUCTOR)
                .unlockedBy("has_elemenic_deconstructor", has(ModBlocks.ELEMENIC_DECONSTRUCTOR))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELEMENIC_ENRICHER.get(), 1)
                .pattern(" E ")
                .pattern(" I ")
                .pattern(" C ")
                .define('I', ModBlocks.ELEMENIC_DECONSTRUCTOR)
                .define('E', ModItems.ELEMENIC_EQUILIBRIUM)
                .define('C', Items.CHEST)
                .unlockedBy("has_elemenic_infuser", has(ModBlocks.ELEMENIC_INFUSER))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELEMENIC_EJECTOR.get(), 1)
                .pattern("IPI")
                .pattern("LTS")
                .pattern("IDI")
                .define('T', ModBlocks.ELEMENIC_TANK)
                .define('D', Items.DISPENSER)
                .define('I', Items.IRON_INGOT)
                .define('L', Items.REDSTONE_LAMP)
                .define('P', ModItems.PISTON_PUMP)
                .define('S', ModItems.FLOW_STRAIGHTENER)
                .unlockedBy("has_piston_pump", has(ModItems.PISTON_PUMP))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.FONDANT_CAKE.get(), 1)
                .pattern("SPS")
                .pattern("EOE")
                .pattern("WBW")
                .define('S', Items.SUGAR)
                .define('P', Items.PURPLE_DYE)
                .define('E', Items.EGG)
                .define('O', Items.ORANGE_DYE)
                .define('W', Items.WHEAT)
                .define('B', Items.SWEET_BERRIES)
                .unlockedBy("has_energix_essence", has(ModItems.ENERGIX_ESSENCE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLOW_STRAIGHTENER.get(), 1)
                .pattern("   ")
                .pattern("IBI")
                .pattern("   ")
                .define('I', Items.IRON_INGOT)
                .define('B', Items.IRON_BARS)
                .unlockedBy("has_iron_bars", has(Items.IRON_BARS))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.THROTTLE_VALVE.get(), 1)
                .pattern(" I ")
                .pattern("IRI")
                .pattern(" B ")
                .define('I', Items.IRON_INGOT)
                .define('B', Items.BUCKET)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_bucket", has(Items.BUCKET))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PISTON_PUMP.get(), 1)
                .pattern("III")
                .pattern("PAP")
                .pattern("I I")
                .define('I', Items.IRON_INGOT)
                .define('P', Items.PISTON)
                .define('A', Items.REDSTONE_BLOCK)
                .unlockedBy("has_piston", has(Items.PISTON))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELEMENIC_SCANNER.get(), 1)
                .pattern(" G ")
                .pattern("GCG")
                .pattern(" G ")
                .define('G', Items.GOLD_NUGGET)
                .define('C', ModItems.ANALYZING_CHIP)
                .unlockedBy("has_analyzing_chip", has(ModItems.ANALYZING_CHIP))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SCANNING_STORAGE.get(), 1)
                .pattern(" B ")
                .pattern("GSG")
                .pattern(" G ")
                .define('G', Items.GOLD_INGOT)
                .define('B', Items.BLAZE_POWDER)
                .define('S', ModItems.ELEMENIC_SCANNER)
                .unlockedBy("has_scanning_storage", has(ModItems.ELEMENIC_SCANNER))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELEMENIC_CHANNEL.get(), 6)
                .pattern(" I ")
                .pattern(" I ")
                .pattern(" I ")
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELEMENIC_OUTLET.get(), 1)
                .pattern("RVR")
                .pattern(" S ")
                .pattern(" C ")
                .define('R', Items.REDSTONE)
                .define('S', ModItems.FLOW_STRAIGHTENER)
                .define('V', ModItems.THROTTLE_VALVE)
                .define('C', ModBlocks.ELEMENIC_CHANNEL)
                .unlockedBy("has_throttle_valve", has(ModItems.THROTTLE_VALVE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELEMENIC_DECONSTRUCTOR.get(), 1)
                .pattern("III")
                .pattern("RCR")
                .pattern("ITI")
                .define('T', ModBlocks.ELEMENIC_TANK)
                .define('I', Items.IRON_INGOT)
                .define('R', Items.REDSTONE_LAMP)
                .define('C', ModItems.ANALYZING_CHIP)
                .unlockedBy("has_elemenic_tank", has(ModBlocks.ELEMENIC_TANK))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELEMENIC_TANK.get(), 1)
                .pattern("RCR")
                .pattern("CDC")
                .pattern("ICI")
                .define('R', Items.REDSTONE)
                .define('C', Items.COPPER_INGOT)
                .define('I', Items.IRON_INGOT)
                .define('D', Items.DIAMOND)
                .unlockedBy("has_glass", has(Items.REDSTONE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WRENCH.get(), 1)
                .pattern("N N")
                .pattern(" I ")
                .pattern(" I ")
                .define('N', Items.IRON_NUGGET)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_elemenic_channel", has(ModBlocks.ELEMENIC_CHANNEL))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELEMENIC_COMPARATOR.get(), 5)
                .pattern(" Q ")
                .pattern("TET")
                .pattern("SSS")
                .define('Q', Items.QUARTZ)
                .define('T', Items.REDSTONE_TORCH)
                .define('S', Items.STONE)
                .define('E', ModItems.ANALYZING_CHIP)
                .unlockedBy("has_analyzing_chip", has(ModItems.ANALYZING_CHIP))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELEMENIC_PRESSURIZED_OUTLET.get(), 1)
                .pattern(" C ")
                .pattern("ROR")
                .pattern("IPI")
                .define('C', ModBlocks.ELEMENIC_CHANNEL)
                .define('O', ModBlocks.ELEMENIC_OUTLET)
                .define('R', Items.REDSTONE_TORCH)
                .define('I', Items.IRON_INGOT)
                .define('P', ModItems.PISTON_PUMP)
                .unlockedBy("has_elemenic_outlet", has(ModBlocks.ELEMENIC_OUTLET))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ELEMENIC_SHUNT.get(), 6)
                .pattern("ESE")
                .pattern("EQE")
                .pattern("ESE")
                .define('Q', ModItems.ELEMENIC_EQUILIBRIUM)
                .define('E', ModBlocks.ELEMENIC_EJECTOR)
                .define('S', ModItems.FLOW_STRAIGHTENER)
                .unlockedBy("has_ejector", has(ModBlocks.ELEMENIC_EJECTOR))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ANALYTICAL_WRENCH.get(), 1)
                .pattern(" W ")
                .pattern(" S ")
                .pattern(" I ")
                .define('W', ModItems.WRENCH)
                .define('S', ModItems.ELEMENIC_SCANNER)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_wrench", has(ModItems.WRENCH))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PRINTER_NOZZLE.get(), 1)
                .pattern(" C ")
                .pattern(" P ")
                .pattern("III")
                .define('P', Items.PISTON)
                .define('C', ModBlocks.ELEMENIC_CHANNEL)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_channel", has(ModBlocks.ELEMENIC_CHANNEL))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SUBSTANCE_PRINTER.get(), 1)
                .pattern("INI")
                .pattern("GEG")
                .pattern("ITI")
                .define('G', Items.GLASS)
                .define('T', ModBlocks.ELEMENIC_TANK)
                .define('I', Items.IRON_INGOT)
                .define('N', ModItems.PRINTER_NOZZLE)
                .define('E', ModItems.ANALYZING_CHIP)
                .unlockedBy("has_printer_nozzle", has(ModItems.PRINTER_NOZZLE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WITCHCRAFT_PRINTER.get(), 1)
                .pattern("WNW")
                .pattern("GEG")
                .pattern("ITI")
                .define('G', Items.GLASS)
                .define('T', ModBlocks.ELEMENIC_TANK)
                .define('I', Items.IRON_INGOT)
                .define('N', ModItems.PRINTER_NOZZLE)
                .define('E', ModItems.ANALYZING_CHIP)
                .define('W', ModItems.WITCHCRAFT_TROVE)
                .unlockedBy("has_printer_nozzle", has(ModItems.PRINTER_NOZZLE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MEMORIZER_REPLICATOR.get(), 1)
                .pattern("III")
                .pattern("GBG")
                .pattern("ITI")
                .define('G', Items.GLASS)
                .define('T', ModItems.ENERGIX_ESSENCE)
                .define('I', Items.IRON_INGOT)
                .define('B', ModItems.MEMORY_BURNER)
                .unlockedBy("has_memory_burner", has(ModItems.MEMORY_BURNER))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MEMORY_REGISTRAR.get(), 1)
                .pattern("IGI")
                .pattern("ISI")
                .pattern("IGI")
                .define('G', Items.GLASS)
                .define('S', ModItems.ELEMENIC_SCANNER)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_scanner", has(ModItems.ELEMENIC_SCANNER))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SOUL_RESHAPER.get(), 1)
                .pattern("GWG")
                .pattern("SSS")
                .pattern("INI")
                .define('G', Items.GOLD_INGOT)
                .define('I', Items.IRON_INGOT)
                .define('N', Items.NETHERITE_INGOT)
                .define('W', ModItems.WITCHCRAFT_TROVE)
                .define('S', ModItems.SOUL_WISP)
                .unlockedBy("has_soul_wisp", has(ModItems.SOUL_WISP))
                .save(recipeOutput);
    }
}
