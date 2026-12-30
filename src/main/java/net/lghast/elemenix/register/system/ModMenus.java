package net.lghast.elemenix.register.system;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.content.blockentity.DeconstructorBlockEntity;
import net.lghast.elemenix.common.content.blockentity.EjectorBlockEntity;
import net.lghast.elemenix.common.content.blockentity.ElemenicComparatorBlockEntity;
import net.lghast.elemenix.common.content.blockentity.EnricherBlockEntity;
import net.lghast.elemenix.common.content.blockentity.InfuserBlockEntity;
import net.lghast.elemenix.common.content.blockentity.OutletBlockEntity;
import net.lghast.elemenix.common.content.blockentity.ShuntBlockEntity;
import net.lghast.elemenix.common.content.blockentity.AbstractPrinterBlockEntity;
import net.lghast.elemenix.common.content.blockentity.ReplicatorBlockEntity;
import net.lghast.elemenix.common.content.blockentity.TankBlockEntity;
import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.menu.*;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Elemenics.MOD_ID);

    public static final Supplier<MenuType<AnalyzerMenu>> ANALYZER_MENU =
            MENUS.register("analyzer_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new AnalyzerMenu(windowId, inv, ItemStack.EMPTY)));

    public static final Supplier<MenuType<MemorizerBoxMenu>> MEMORIZER_BOX_MENU =
            MENUS.register("memorizer_box_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new MemorizerBoxMenu(windowId, inv, ItemStack.EMPTY)));

    public static final Supplier<MenuType<MemoryBurnerMenu>> MEMORY_BURNER_MENU =
            MENUS.register("burner_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new MemoryBurnerMenu(windowId, inv)));

    public static final Supplier<MenuType<AnalysisTerminalMenu>> ANALYSIS_TERMINAL_MENU =
            MENUS.register("analysis_terminal_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new AnalysisTerminalMenu(windowId, inv, ItemStack.EMPTY, ItemStack.EMPTY)));

    public static final Supplier<MenuType<TransformerMenu>> TRANSFORMER_MENU =
            MENUS.register("transformer_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new TransformerMenu(windowId, inv, (TransformerBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final Supplier<MenuType<InfuserMenu>> INFUSER_MENU =
            MENUS.register("infuser_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new InfuserMenu(windowId, inv, (InfuserBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final Supplier<MenuType<EnricherMenu>> ENRICHER_MENU =
            MENUS.register("enricher_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new EnricherMenu(windowId, inv, (EnricherBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final Supplier<MenuType<EjectorMenu>> EJECTOR_MENU =
            MENUS.register("ejector_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new EjectorMenu(windowId, inv, (EjectorBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final Supplier<MenuType<ShuntMenu>> SHUNT_MENU =
            MENUS.register("shunt_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new ShuntMenu(windowId, inv, (ShuntBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final Supplier<MenuType<DeconstructorMenu>> DECONSTRUCTOR_MENU =
            MENUS.register("deconstructor_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new DeconstructorMenu(windowId, inv, (DeconstructorBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final Supplier<MenuType<TankMenu>> TANK_MENU =
            MENUS.register("tank_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new TankMenu(windowId, (TankBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final Supplier<MenuType<OutletMenu>> OUTLET_MENU =
            MENUS.register("outlet_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new OutletMenu(windowId, (OutletBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final Supplier<MenuType<ElemenicComparatorMenu>> ELEMENIC_COMPARATOR_MENU =
            MENUS.register("elemenic_comparator_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new ElemenicComparatorMenu(windowId, (ElemenicComparatorBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final Supplier<MenuType<PrinterMenu>> PRINTER_MENU =
            MENUS.register("printer_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new PrinterMenu(windowId, inv, (AbstractPrinterBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static final Supplier<MenuType<RegistrarMenu>> REGISTRAR_MENU =
            MENUS.register("registrar_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new RegistrarMenu(windowId)));

    public static final Supplier<MenuType<ReplicatorMenu>> REPLICATOR_MENU =
            MENUS.register("memorizer_replicator_menu", () ->
                    IMenuTypeExtension.create((windowId, inv, data) ->
                            new ReplicatorMenu(windowId, inv, (ReplicatorBlockEntity) inv.player.level().getBlockEntity(data.readBlockPos()))));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
