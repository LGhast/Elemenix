package net.lghast.elemenix.datagen;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.register.content.ModBlocks;
import net.lghast.elemenix.register.system.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.concurrent.CompletableFuture;

@ParametersAreNonnullByDefault
public class ModBlockTagProvider extends BlockTagsProvider {
    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper){
        super(output,lookupProvider, Elemenics.MOD_ID,existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        tag(ModTags.ELEMENIC_OUTLET_BLOCKS)
                .add(ModBlocks.ELEMENIC_OUTLET.get())
                .add(ModBlocks.ELEMENIC_PRESSURIZED_OUTLET.get())
        ;

        tag(ModTags.ELEMENIC_TRANSFORMER_BLOCKS)
                .add(ModBlocks.GEOLOGICAL_SIMULATOR.get())
                .add(ModBlocks.METALLURGICAL_ACTIVATOR.get())
                .add(ModBlocks.GERMINAL_ACCELERATOR.get())
                .add(ModBlocks.TRANSPIRING_INCINERATOR.get())
                .add(ModBlocks.OPTICAL_CAPTURER.get())
        ;

        tag(ModTags.ELEMENIX_OUTPUT_BLOCKS)
                .add(ModBlocks.ELEMENIC_DECONSTRUCTOR.get())
                .add(ModBlocks.ELEMENIC_TANK.get())
                .add(ModBlocks.ELEMENIC_EJECTOR.get())
                .add(ModBlocks.ELEMENIC_SHUNT.get())
                .addTag(ModTags.ELEMENIC_TRANSFORMER_BLOCKS)
        ;

        tag(ModTags.PRINTER_BLOCKS)
                .add(ModBlocks.SUBSTANCE_PRINTER.get())
                .add(ModBlocks.WITCHCRAFT_PRINTER.get())
        ;

        tag(ModTags.ELEMENIX_INPUT_BLOCKS)
                .add(ModBlocks.ELEMENIC_TANK.get())
                .add(ModBlocks.ELEMENIC_INFUSER.get())
                .add(ModBlocks.ELEMENIC_ENRICHER.get())
                .add(ModBlocks.ELEMENIC_EJECTOR.get())
                .add(ModBlocks.ELEMENIC_SHUNT.get())
                .add(ModBlocks.MEMORIZER_REPLICATOR.get())
                .addTag(ModTags.PRINTER_BLOCKS)
                .addTag(ModTags.ELEMENIC_TRANSFORMER_BLOCKS)
        ;

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .addTag(ModTags.ELEMENIX_OUTPUT_BLOCKS)
                .addTag(ModTags.ELEMENIX_INPUT_BLOCKS)
                .addTag(ModTags.ELEMENIC_OUTLET_BLOCKS)
                .add(ModBlocks.ELEMENIC_CHANNEL.get())
                .add(ModBlocks.MEMORY_REGISTRAR.get())
                .add(ModBlocks.SOUL_RESHAPER.get())
        ;

        tag(BlockTags.NEEDS_IRON_TOOL)
                .addTag(ModTags.ELEMENIX_OUTPUT_BLOCKS)
                .addTag(ModTags.ELEMENIX_INPUT_BLOCKS)
                .addTag(ModTags.ELEMENIC_OUTLET_BLOCKS)
                .add(ModBlocks.SOUL_RESHAPER.get())
        ;
    }
}
