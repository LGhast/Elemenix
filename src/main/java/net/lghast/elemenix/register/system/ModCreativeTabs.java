package net.lghast.elemenix.register.system;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.content.item.PredecessorsBequestItem;
import net.lghast.elemenix.register.content.ModBlocks;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.content.ModPotions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

@SuppressWarnings("unused")
public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Elemenics.MOD_ID);

    public static final Supplier<CreativeModeTab> ELEMENIX_TAB = CREATIVE_MODE_TAB.register("elemenix_tab",
            ()-> CreativeModeTab.builder().icon(()->new ItemStack(ModItems.ELEMENIC_ANALYZER.get()))
                    .title(Component.translatable("creativetab.elemenix.elemenix"))
                    .displayItems((itemDisplayParameters,output)->{
                        output.accept(ModItems.ELEMENIC_ANALYZER);
                        output.accept(ModItems.ELEMENIC_MEMORIZER);
                        output.accept(ModItems.WITCHCRAFT_MEMORIZER);
                        output.accept(ModItems.FONDANT_CAKE);
                        output.accept(PredecessorsBequestItem.createDefault());
                        output.accept(ModItems.ELEMENIC_SCANNER);
                        output.accept(ModItems.ELEMENIC_STORAGE);
                        output.accept(ModItems.REMOTE_ELEMENIC_STORAGE);
                        output.accept(ModItems.SCANNING_STORAGE);
                        output.accept(ModItems.MEMORIZER_BOX);
                        output.accept(ModItems.MEMORY_BURNER);
                        output.accept(ModItems.ANALYSIS_TERMINAL);
                        output.accept(ModItems.MEMORY_REGISTRAR);
                        output.accept(ModItems.WRENCH);
                        output.accept(ModItems.ANALYTICAL_WRENCH);
                        output.accept(ModItems.THROTTLE_VALVE);
                        output.accept(ModItems.FLOW_STRAIGHTENER);
                        output.accept(ModItems.PISTON_PUMP);
                        output.accept(ModItems.PRINTER_NOZZLE);
                        output.accept(ModItems.ANALYZING_CHIP);
                        output.accept(ModItems.TRANSFORMING_CHIP);
                        output.accept(ModItems.WITCHCRAFT_TROVE);
                        output.accept(ModItems.SOUL_WISP);
                        output.accept(ModItems.ORGANIX_ESSENCE);
                        output.accept(ModItems.TERRIX_ESSENCE);
                        output.accept(ModItems.FLUMIX_ESSENCE);
                        output.accept(ModItems.METALLIX_ESSENCE);
                        output.accept(ModItems.ENERGIX_ESSENCE);
                        output.accept(ModItems.ARCANIX_ESSENCE);
                        output.accept(ModItems.ELEMENIC_EQUILIBRIUM);
                        output.accept(ModItems.ORGANIX_ESSENPLEX);
                        output.accept(ModItems.TERRIX_ESSENPLEX);
                        output.accept(ModItems.FLUMIX_ESSENPLEX);
                        output.accept(ModItems.METALLIX_ESSENPLEX);
                        output.accept(ModItems.ENERGIX_ESSENPLEX);
                        output.accept(ModItems.ARCANIX_ESSENPLEX);
                        output.accept(ModItems.ELEMENIC_EQUILIPLEX);
                        output.accept(ModItems.ELEMENIC_CHAOS);
                        output.accept(ModItems.NULLVOID);
                        output.accept(ModBlocks.ELEMENIC_CHANNEL);
                        output.accept(ModBlocks.ELEMENIC_OUTLET);
                        output.accept(ModBlocks.ELEMENIC_PRESSURIZED_OUTLET);
                        output.accept(ModBlocks.ELEMENIC_COMPARATOR);
                        output.accept(ModBlocks.ELEMENIC_TANK);
                        output.accept(ModBlocks.ELEMENIC_DECONSTRUCTOR);
                        output.accept(ModBlocks.ELEMENIC_INFUSER);
                        output.accept(ModBlocks.ELEMENIC_ENRICHER);
                        output.accept(ModBlocks.ELEMENIC_EJECTOR);
                        output.accept(ModBlocks.ELEMENIC_SHUNT);
                        output.accept(ModBlocks.GEOLOGICAL_SIMULATOR);
                        output.accept(ModBlocks.METALLURGICAL_ACTIVATOR);
                        output.accept(ModBlocks.GERMINAL_ACCELERATOR);
                        output.accept(ModBlocks.TRANSPIRING_INCINERATOR);
                        output.accept(ModBlocks.OPTICAL_CAPTURER);
                        output.accept(ModBlocks.SUBSTANCE_PRINTER);
                        output.accept(ModBlocks.WITCHCRAFT_PRINTER);
                        output.accept(ModBlocks.MEMORIZER_REPLICATOR);
                        output.accept(ModBlocks.SOUL_RESHAPER);
                        output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.PHASMA));
                        output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.PHASMA_LONG));
                        output.accept(PotionContents.createItemStack(Items.SPLASH_POTION, ModPotions.PHASMA));
                        output.accept(PotionContents.createItemStack(Items.SPLASH_POTION, ModPotions.PHASMA_LONG));
                        output.accept(PotionContents.createItemStack(Items.LINGERING_POTION, ModPotions.PHASMA));
                        output.accept(PotionContents.createItemStack(Items.LINGERING_POTION, ModPotions.PHASMA_LONG));
                        output.accept(PotionContents.createItemStack(Items.TIPPED_ARROW, ModPotions.PHASMA));
                        output.accept(PotionContents.createItemStack(Items.TIPPED_ARROW, ModPotions.PHASMA_LONG));
                    }).build());

    public static void register(IEventBus eventBus){
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
