package net.lghast.elemenix.datagen;

import net.lghast.elemenix.common.system.advancement.*;
import net.lghast.elemenix.common.system.datacomponent.Style;
import net.lghast.elemenix.register.content.ModBlocks;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.system.ModDataComponents;
import net.lghast.elemenix.register.system.ModTags;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

@ParametersAreNonnullByDefault
@SuppressWarnings("unused")
public class ModAdvancementProvider extends AdvancementProvider {
    public ModAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, existingFileHelper, List.of(new AdvancementGenerator()));
    }

    private static class AdvancementGenerator implements AdvancementProvider.AdvancementGenerator {
        @Override
        public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper existingFileHelper) {
            AdvancementHolder rootAdvancement = Advancement.Builder.advancement()
                    .display(
                            ModItems.ELEMENIC_ANALYZER,
                            Component.translatable("advancements.elemenix.root.title"),
                            Component.translatable("advancements.elemenix.root.description"),
                            ResourceLocation.parse("textures/block/blast_furnace_top.png"),
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("get_elemenic_analyzer", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.ELEMENIC_ANALYZER.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/root"), existingFileHelper);

            AdvancementHolder obtainComparator = display(Advancement.Builder.advancement()
                            .parent(rootAdvancement),
                    new ItemStack(ModBlocks.ELEMENIC_COMPARATOR.asItem()), "obtain_comparator", AdvancementType.TASK, false)
                    .addCriterion("get_comparator", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModBlocks.ELEMENIC_COMPARATOR.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_comparator"), existingFileHelper);

            ItemStack comparatorChainIcon = new ItemStack(ModBlocks.ELEMENIC_COMPARATOR.asItem());
            comparatorChainIcon.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);

            AdvancementHolder overengineered = display(Advancement.Builder.advancement()
                            .parent(obtainComparator),
                    comparatorChainIcon, "overengineered", AdvancementType.CHALLENGE, false)
                    .addCriterion("chain", ComparatorChainTrigger.chain())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/overengineered"), existingFileHelper);

            AdvancementHolder obtainMemorizer = display(Advancement.Builder.advancement()
                            .parent(rootAdvancement),
                    new ItemStack(ModItems.ELEMENIC_MEMORIZER.asItem()), "obtain_memorizer", AdvancementType.TASK, false)
                    .addCriterion("get_elemenic_memorizer", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.ELEMENIC_MEMORIZER.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_memorizer"), existingFileHelper);

            ItemStack styledMemorizerIcon = new ItemStack(ModItems.ELEMENIC_MEMORIZER.get());
            styledMemorizerIcon.set(ModDataComponents.STYLE, new Style(21));

            AdvancementHolder obtainStyle = display(Advancement.Builder.advancement()
                            .parent(obtainMemorizer),
                    styledMemorizerIcon, "obtain_style", AdvancementType.TASK, false)
                    .addCriterion("style", StyleTrigger.style())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_style"), existingFileHelper);

            AdvancementHolder enrichEssence = display(Advancement.Builder.advancement()
                            .parent(rootAdvancement),
                    new ItemStack(ModItems.ENERGIX_ESSENCE.asItem()), "enrich_essence", AdvancementType.TASK, false)
                    .addCriterion("get_essence", EnrichTrigger.enrich())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/enrich_essence"), existingFileHelper);

            AdvancementHolder enrichEquilibrium = display(Advancement.Builder.advancement()
                            .parent(enrichEssence),
                    new ItemStack(ModItems.ELEMENIC_EQUILIBRIUM.asItem()), "enrich_equilibrium", AdvancementType.TASK, false)
                    .addCriterion("get_equilibrium", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModTags.EQUILIBRIUM).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/enrich_equilibrium"), existingFileHelper);

            AdvancementHolder obtainTransformer = display(Advancement.Builder.advancement()
                            .parent(enrichEssence),
                    new ItemStack(ModItems.TRANSFORMING_CHIP.asItem()), "obtain_transformer", AdvancementType.TASK, false)
                    .addCriterion("get_transformer", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModTags.ELEMENIC_TRANSFORMERS).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_transformer"), existingFileHelper);

            AdvancementHolder obtainTank = display(Advancement.Builder.advancement()
                            .parent(rootAdvancement),
                    new ItemStack(ModBlocks.ELEMENIC_TANK.asItem()), "obtain_tank", AdvancementType.TASK, false)
                    .addCriterion("get_tank", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModBlocks.ELEMENIC_TANK).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_tank"), existingFileHelper);

            AdvancementHolder obtainDeconstructor = display(Advancement.Builder.advancement()
                            .parent(obtainTank),
                    new ItemStack(ModBlocks.ELEMENIC_DECONSTRUCTOR.asItem()), "obtain_deconstructor", AdvancementType.TASK, false)
                    .addCriterion("get_deconstructor", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModBlocks.ELEMENIC_DECONSTRUCTOR).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_deconstructor"), existingFileHelper);

            AdvancementHolder obtainInfuser = display(Advancement.Builder.advancement()
                            .parent(obtainDeconstructor),
                    new ItemStack(ModBlocks.ELEMENIC_INFUSER.asItem()), "obtain_infuser", AdvancementType.TASK, false)
                    .addCriterion("get_infuser", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModBlocks.ELEMENIC_INFUSER).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_infuser"), existingFileHelper);

            AdvancementHolder obtainEnricher = display(Advancement.Builder.advancement()
                            .parent(enrichEquilibrium),
                    new ItemStack(ModBlocks.ELEMENIC_ENRICHER.asItem()), "obtain_enricher", AdvancementType.TASK, false)
                    .addCriterion("get_enricher", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModBlocks.ELEMENIC_ENRICHER).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_enricher"), existingFileHelper);

            AdvancementHolder obtainEjector = display(Advancement.Builder.advancement()
                            .parent(obtainTank),
                    new ItemStack(ModBlocks.ELEMENIC_EJECTOR.asItem()), "obtain_ejector", AdvancementType.TASK, false)
                    .addCriterion("get_ejector", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModBlocks.ELEMENIC_EJECTOR).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_ejector"), existingFileHelper);

            AdvancementHolder bindShunts = display(Advancement.Builder.advancement()
                            .parent(obtainEjector),
                    new ItemStack(ModBlocks.ELEMENIC_SHUNT.asItem()), "bind_shunts", AdvancementType.CHALLENGE, false)
                    .addCriterion("bind_shunts", ShuntBindTrigger.bind())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/bind_shunts"), existingFileHelper);

            AdvancementHolder obtainStraightener = display(Advancement.Builder.advancement()
                            .parent(rootAdvancement),
                    new ItemStack(ModItems.FLOW_STRAIGHTENER.asItem()), "obtain_flow_straightener", AdvancementType.TASK, false)
                    .addCriterion("get_straightener", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.FLOW_STRAIGHTENER).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_flow_straightener"), existingFileHelper);

            AdvancementHolder waxOnMemorizer = display(Advancement.Builder.advancement()
                            .parent(obtainMemorizer),
                    new ItemStack(Items.HONEYCOMB), "wax_on_memorizer", AdvancementType.TASK, false)
                    .addCriterion("wax_on", WaxOnTrigger.waxOn())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/wax_on_memorizer"), existingFileHelper);

            AdvancementHolder waxOffMemorizer = display(Advancement.Builder.advancement()
                            .parent(waxOnMemorizer),
                    new ItemStack(Items.NETHERITE_AXE), "wax_off_memorizer", AdvancementType.TASK, false)
                    .addCriterion("wax_off", WaxOffTrigger.waxOff())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/wax_off_memorizer"), existingFileHelper);

            AdvancementHolder closeValve = display(Advancement.Builder.advancement()
                            .parent(obtainStraightener),
                    new ItemStack(ModItems.THROTTLE_VALVE.asItem()), "close_throttle_valve", AdvancementType.TASK, false)
                    .addCriterion("close_outlet", ValveTrigger.outletClosed())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/close_throttle_valve"), existingFileHelper);

            AdvancementHolder novicePlumber = display(Advancement.Builder.advancement()
                            .parent(closeValve),
                    new ItemStack(ModItems.WRENCH.asItem()), "novice_plumber", AdvancementType.GOAL, false)
                    .addCriterion("get_equipment", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModBlocks.ELEMENIC_CHANNEL.get()).build(),
                            ItemPredicate.Builder.item().of(ModTags.ELEMENIC_OUTLETS).build(),
                            ItemPredicate.Builder.item().of(ModItems.WRENCH.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/novice_plumber"), existingFileHelper);

            AdvancementHolder obtainSubstancePrinter = display(Advancement.Builder.advancement()
                            .parent(obtainTank),
                    new ItemStack(ModBlocks.SUBSTANCE_PRINTER.asItem()), "obtain_substance_printer", AdvancementType.TASK, false)
                    .addCriterion("get_substance_printer", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModBlocks.SUBSTANCE_PRINTER.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_substance_printer"), existingFileHelper);

            AdvancementHolder obtainAnalyticalWrench = display(Advancement.Builder.advancement()
                            .parent(novicePlumber),
                    new ItemStack(ModItems.ANALYTICAL_WRENCH.asItem()), "obtain_analytical_wrench", AdvancementType.CHALLENGE, false)
                    .addCriterion("get_analytical_wrench", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.ANALYTICAL_WRENCH.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_analytical_wrench"), existingFileHelper);

            AdvancementHolder obtainBurner = display(Advancement.Builder.advancement()
                            .parent(rootAdvancement),
                    new ItemStack(ModItems.MEMORY_BURNER.asItem()), "obtain_memory_burner", AdvancementType.TASK, false)
                    .addCriterion("get_burner", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.MEMORY_BURNER).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_burner"), existingFileHelper);

            AdvancementHolder obtainReplicator = display(Advancement.Builder.advancement()
                            .parent(obtainBurner),
                    new ItemStack(ModBlocks.MEMORIZER_REPLICATOR.asItem()), "obtain_replicator", AdvancementType.GOAL, false)
                    .addCriterion("get_replicator", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModBlocks.MEMORIZER_REPLICATOR).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_replicator"), existingFileHelper);

            AdvancementHolder obtainFondantCake = display(Advancement.Builder.advancement()
                            .parent(obtainStyle),
                    new ItemStack(ModItems.FONDANT_CAKE.asItem()), "obtain_fondant_cake", AdvancementType.CHALLENGE, true)
                    .addCriterion("get_fondant_cake", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.FONDANT_CAKE.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_fondant_cake"), existingFileHelper);

            AdvancementHolder obtainStorage = display(Advancement.Builder.advancement()
                            .parent(obtainInfuser),
                    new ItemStack(ModItems.ELEMENIC_STORAGE.asItem()), "obtain_storage", AdvancementType.TASK, false)
                    .addCriterion("get_storage", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.ELEMENIC_STORAGE.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_storage"), existingFileHelper);

            AdvancementHolder obtainRemoteStorage = display(Advancement.Builder.advancement()
                            .parent(obtainStorage),
                    new ItemStack(ModItems.REMOTE_ELEMENIC_STORAGE.asItem()), "obtain_remote_storage", AdvancementType.GOAL, false)
                    .addCriterion("get_remote_storage", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.REMOTE_ELEMENIC_STORAGE.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_remote_storage"), existingFileHelper);

            AdvancementHolder scanContainer = display(Advancement.Builder.advancement()
                            .parent(rootAdvancement),
                    new ItemStack(ModItems.ELEMENIC_SCANNER.asItem()), "scan_container", AdvancementType.TASK, false)
                    .addCriterion("scan_container", ScanTrigger.scan())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/scan_container"), existingFileHelper);

            AdvancementHolder obtainScanningStorage = display(Advancement.Builder.advancement()
                            .parent(scanContainer),
                    new ItemStack(ModItems.SCANNING_STORAGE.asItem()), "obtain_scanning_storage", AdvancementType.GOAL, false)
                    .addCriterion("get_scanning_storage", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.SCANNING_STORAGE.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_scanning_storage"), existingFileHelper);

            AdvancementHolder obtainAnalysisTerminal = display(Advancement.Builder.advancement()
                            .parent(enrichEquilibrium),
                    new ItemStack(ModItems.ANALYSIS_TERMINAL.asItem()), "obtain_analysis_terminal", AdvancementType.CHALLENGE, false)
                    .addCriterion("get_analysis_terminal", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.ANALYSIS_TERMINAL.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_analysis_terminal"), existingFileHelper);

            AdvancementHolder mineralize = display(Advancement.Builder.advancement()
                            .parent(obtainTransformer),
                    new ItemStack(ModBlocks.GEOLOGICAL_SIMULATOR.asItem()), "mineralize", AdvancementType.TASK, false)
                    .addCriterion("mineralize", MineralizeTrigger.mineralize())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/mineralize"), existingFileHelper);

            AdvancementHolder germinate = display(Advancement.Builder.advancement()
                            .parent(obtainTransformer),
                    new ItemStack(ModBlocks.GERMINAL_ACCELERATOR.asItem()), "germinate", AdvancementType.TASK, false)
                    .addCriterion("germinate", GerminateTrigger.germinate())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/germinate"), existingFileHelper);

            AdvancementHolder imitforge = display(Advancement.Builder.advancement()
                            .parent(obtainTransformer),
                    new ItemStack(ModBlocks.METALLURGICAL_ACTIVATOR.asItem()), "imitforge", AdvancementType.TASK, false)
                    .addCriterion("imitforge", ImitforgeTrigger.imitforge())
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/imitforge"), existingFileHelper);

            AdvancementHolder obtainWitchcraftTrove = display(Advancement.Builder.advancement()
                            .parent(rootAdvancement),
                    new ItemStack(ModItems.WITCHCRAFT_TROVE.asItem()), "obtain_witchcraft_trove", AdvancementType.TASK, false)
                    .addCriterion("get_witchcraft_trove", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.WITCHCRAFT_TROVE.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_witchcraft_trove"), existingFileHelper);

            AdvancementHolder obtainWitchcraftMemorizer = display(Advancement.Builder.advancement()
                            .parent(obtainWitchcraftTrove),
                    new ItemStack(ModItems.WITCHCRAFT_MEMORIZER.asItem()), "obtain_witchcraft_memorizer", AdvancementType.TASK, false)
                    .addCriterion("get_witchcraft_memorizer", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.WITCHCRAFT_MEMORIZER.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_witchcraft_memorizer"), existingFileHelper);

            AdvancementHolder obtainWitchcraftPrinter = display(Advancement.Builder.advancement()
                            .parent(obtainWitchcraftMemorizer),
                    new ItemStack(ModBlocks.WITCHCRAFT_PRINTER.asItem()), "obtain_witchcraft_printer", AdvancementType.TASK, false)
                    .addCriterion("get_witchcraft_printer", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModBlocks.WITCHCRAFT_PRINTER.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_witchcraft_printer"), existingFileHelper);

            AdvancementHolder obtainMemoryRegistrar = display(Advancement.Builder.advancement()
                            .parent(scanContainer),
                    new ItemStack(ModItems.MEMORY_REGISTRAR.asItem()), "obtain_memory_registrar", AdvancementType.TASK, false)
                    .addCriterion("get_memory_registrar", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(ModItems.MEMORY_REGISTRAR.get()).build()
                    ))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/obtain_memory_registrar"), existingFileHelper);

            ItemStack memoryTorrentIcon = new ItemStack(ModItems.MEMORY_REGISTRAR.get());
            memoryTorrentIcon.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);

            AdvancementHolder memoryTorrent = display(Advancement.Builder.advancement()
                            .parent(obtainMemoryRegistrar),
                    memoryTorrentIcon, "memory_torrent", AdvancementType.CHALLENGE, false)
                    .addCriterion("registered", MemoriesRegisteredTrigger.registered(64))
                    .save(saver, ResourceLocation.parse("elemenix:elemenics/memory_torrent"), existingFileHelper);
        }

        private static Advancement.Builder display(Advancement.Builder builder, ItemStack icon, String id,
                                                   AdvancementType type, boolean hidden) {
            return builder.display(icon,
                    Component.translatable("advancements.elemenix." + id + ".title"),
                    Component.translatable("advancements.elemenix." + id + ".description"),
                    null, type, true, true, hidden);
        }
    }
}
