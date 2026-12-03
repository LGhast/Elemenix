package net.lghast.elemenix.register.system;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.content.blockentity.DeconstructorBlockEntity;
import net.lghast.elemenix.common.content.blockentity.EnricherBlockEntity;
import net.lghast.elemenix.common.content.blockentity.InfuserBlockEntity;
import net.lghast.elemenix.common.content.blockentity.ReplicatorBlockEntity;
import net.lghast.elemenix.common.content.blockentity.SubstancePrinterBlockEntity;
import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.content.blockentity.WitchcraftPrinterBlockEntity;
import net.lghast.elemenix.common.system.transfer.ElemenixHolder;
import net.lghast.elemenix.register.content.ModBlockEntities;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@SuppressWarnings("unused")
@EventBusSubscriber(modid = Elemenics.MOD_ID)
public class ModCapabilities {
    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.TRANSFORMER.get(),
                TransformerBlockEntity::getItemHandler
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.INFUSER.get(),
                InfuserBlockEntity::getItemHandler
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.ENRICHER.get(),
                EnricherBlockEntity::getItemHandler
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.SUBSTANCE_PRINTER.get(),
                SubstancePrinterBlockEntity::getItemHandler
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.WITCHCRAFT_PRINTER.get(),
                WitchcraftPrinterBlockEntity::getItemHandler
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.DECONSTRUCTOR.get(),
                DeconstructorBlockEntity::getItemHandler
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.MEMORIZER_REPLICATOR.get(),
                ReplicatorBlockEntity::getItemHandler
        );
        event.registerBlockEntity(
                ElemenixHolder.CAPABILITY,
                ModBlockEntities.TRANSFORMER.get(),
                (blockEntity, side) -> blockEntity
        );
        event.registerBlockEntity(
                ElemenixHolder.CAPABILITY,
                ModBlockEntities.INFUSER.get(),
                (blockEntity, side) -> blockEntity
        );
        event.registerBlockEntity(
                ElemenixHolder.CAPABILITY,
                ModBlockEntities.ENRICHER.get(),
                (blockEntity, side) -> blockEntity
        );
        event.registerBlockEntity(
                ElemenixHolder.CAPABILITY,
                ModBlockEntities.DECONSTRUCTOR.get(),
                (blockEntity, side) -> blockEntity
        );
        event.registerBlockEntity(
                ElemenixHolder.CAPABILITY,
                ModBlockEntities.EJECTOR.get(),
                (blockEntity, side) -> blockEntity
        );
        event.registerBlockEntity(
                ElemenixHolder.CAPABILITY,
                ModBlockEntities.SHUNT.get(),
                (blockEntity, side) -> blockEntity
        );
        event.registerBlockEntity(
                ElemenixHolder.CAPABILITY,
                ModBlockEntities.TANK.get(),
                (blockEntity, side) -> blockEntity
        );
        event.registerBlockEntity(
                ElemenixHolder.CAPABILITY,
                ModBlockEntities.SUBSTANCE_PRINTER.get(),
                (blockEntity, side) -> blockEntity
        );
        event.registerBlockEntity(
                ElemenixHolder.CAPABILITY,
                ModBlockEntities.WITCHCRAFT_PRINTER.get(),
                (blockEntity, side) -> blockEntity
        );
        event.registerBlockEntity(
                ElemenixHolder.CAPABILITY,
                ModBlockEntities.MEMORIZER_REPLICATOR.get(),
                (blockEntity, side) -> blockEntity
        );
    }
}
