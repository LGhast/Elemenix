package net.lghast.elemenix.network;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.network.analyzer.DeconstructionPayload;
import net.lghast.elemenix.network.analyzer.PotionReconstructionPayload;
import net.lghast.elemenix.network.analyzer.ReconstructionPayload;
import net.lghast.elemenix.network.burner.*;
import net.lghast.elemenix.network.misc.ComparatorUpdatePayload;
import net.lghast.elemenix.network.misc.RequestElemenixDataPayload;
import net.lghast.elemenix.network.sync.*;
import net.lghast.elemenix.network.misc.EjectorFilterPayload;
import net.lghast.elemenix.network.infuser.InfuserDataUpdatePayload;
import net.lghast.elemenix.network.infuser.RequestInfuserUpdatePayload;
import net.lghast.elemenix.network.memorizerbox.CollectMemorizersPayload;
import net.lghast.elemenix.network.memorizerbox.SyncMemorizerSlotLockPayload;
import net.lghast.elemenix.network.memorizerbox.ToggleMemorizerSlotLockPayload;
import net.lghast.elemenix.network.open.OpenAnalysisTerminalPayload;
import net.lghast.elemenix.network.open.OpenAnalyzerPayload;
import net.lghast.elemenix.network.open.OpenMemorizerBoxPayload;
import net.lghast.elemenix.network.open.OpenMemoryBurnerPayload;
import net.lghast.elemenix.network.misc.OutletPercentPayload;
import net.lghast.elemenix.network.printer.PrinterToggleDisabledItemPayload;
import net.lghast.elemenix.network.printer.PrinterModePayload;
import net.lghast.elemenix.network.registrar.RegistrationStageToastPayload;
import net.lghast.elemenix.network.registrar.ResponseRegistrarSyncPayload;
import net.lghast.elemenix.network.registrar.ToggleRegistrarDeveloperModePayload;
import net.lghast.elemenix.network.scan.RequestContainerScanPayload;
import net.lghast.elemenix.network.scan.ResponseContainerScanPayload;
import net.lghast.elemenix.network.misc.ShuntFilterPayload;
import net.lghast.elemenix.network.terminal.TerminalCarriedDeconstructPayload;
import net.lghast.elemenix.network.terminal.TerminalMemorizerSelectPayload;
import net.lghast.elemenix.network.terminal.TerminalFlagsPayload;
import net.lghast.elemenix.network.terminal.TerminalPotionReconstructPayload;
import net.lghast.elemenix.network.terminal.TerminalReconstructPayload;
import net.lghast.elemenix.network.transformer.TransformerSwitchPagePayload;
import net.lghast.elemenix.network.transformer.TransformerTogglePayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@SuppressWarnings("unused")
@EventBusSubscriber(modid = Elemenics.MOD_ID)
public class NetworkPayloadHandler {

    @SubscribeEvent
    public static void registerPayloadHandlers(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1.1");

        registrar.playToServer(
                DeconstructionPayload.TYPE,
                DeconstructionPayload.STREAM_CODEC,
                DeconstructionPayload::handle
        );

        registrar.playToServer(
                ReconstructionPayload.TYPE,
                ReconstructionPayload.STREAM_CODEC,
                ReconstructionPayload::handle
        );

        registrar.playToServer(
                PotionReconstructionPayload.TYPE,
                PotionReconstructionPayload.STREAM_CODEC,
                PotionReconstructionPayload::handle
        );

        registrar.playToServer(
                OpenMemorizerBoxPayload.TYPE,
                OpenMemorizerBoxPayload.STREAM_CODEC,
                OpenMemorizerBoxPayload::handle
        );

        registrar.playToServer(
                OpenAnalyzerPayload.TYPE,
                OpenAnalyzerPayload.STREAM_CODEC,
                OpenAnalyzerPayload::handle
        );

        registrar.playToServer(
                OpenAnalysisTerminalPayload.TYPE,
                OpenAnalysisTerminalPayload.STREAM_CODEC,
                OpenAnalysisTerminalPayload::handle
        );

        registrar.playToServer(
                OpenMemoryBurnerPayload.TYPE,
                OpenMemoryBurnerPayload.STREAM_CODEC,
                OpenMemoryBurnerPayload::handle
        );

        registrar.playToServer(
                ToggleRegistrarDeveloperModePayload.TYPE,
                ToggleRegistrarDeveloperModePayload.STREAM_CODEC,
                ToggleRegistrarDeveloperModePayload::handle
        );

        registrar.playToServer(
                BurnerMovePayload.TYPE,
                BurnerMovePayload.STREAM_CODEC,
                BurnerMovePayload::handle
        );

        registrar.playToServer(
                BurnerDeletePayload.TYPE,
                BurnerDeletePayload.STREAM_CODEC,
                BurnerDeletePayload::handle
        );

        registrar.playToServer(
                BurnerSwapPayload.TYPE,
                BurnerSwapPayload.STREAM_CODEC,
                BurnerSwapPayload::handle
        );

        registrar.playToServer(
                BurnerActionPayload.TYPE,
                BurnerActionPayload.STREAM_CODEC,
                BurnerActionPayload::handle
        );

        registrar.playToServer(
                BurnerInsertBeforePayload.TYPE,
                BurnerInsertBeforePayload.STREAM_CODEC,
                BurnerInsertBeforePayload::handle
        );

        registrar.playToServer(
                RequestInfuserUpdatePayload.TYPE,
                RequestInfuserUpdatePayload.STREAM_CODEC,
                RequestInfuserUpdatePayload::handle
        );

        registrar.playToClient(
                InfuserDataUpdatePayload.TYPE,
                InfuserDataUpdatePayload.STREAM_CODEC,
                InfuserDataUpdatePayload::handle
        );

        registrar.playToClient(
                SyncModStartedPayload.TYPE,
                SyncModStartedPayload.STREAM_CODEC,
                SyncModStartedPayload::handle
        );

        registrar.playToServer(
                TerminalReconstructPayload.TYPE,
                TerminalReconstructPayload.STREAM_CODEC,
                TerminalReconstructPayload::handle
        );

        registrar.playToServer(
                TerminalPotionReconstructPayload.TYPE,
                TerminalPotionReconstructPayload.STREAM_CODEC,
                TerminalPotionReconstructPayload::handle
        );

        registrar.playToServer(
                TerminalFlagsPayload.TYPE,
                TerminalFlagsPayload.STREAM_CODEC,
                TerminalFlagsPayload::handle
        );

        registrar.playToServer(
                TerminalMemorizerSelectPayload.TYPE,
                TerminalMemorizerSelectPayload.STREAM_CODEC,
                TerminalMemorizerSelectPayload::handle
        );

        registrar.playToServer(
                TerminalCarriedDeconstructPayload.TYPE,
                TerminalCarriedDeconstructPayload.STREAM_CODEC,
                TerminalCarriedDeconstructPayload::handle
        );

        registrar.playToServer(
                TransformerSwitchPagePayload.TYPE,
                TransformerSwitchPagePayload.STREAM_CODEC,
                TransformerSwitchPagePayload::handle
        );

        registrar.playToServer(
                TransformerTogglePayload.TYPE,
                TransformerTogglePayload.STREAM_CODEC,
                TransformerTogglePayload::handle
        );

        registrar.playToServer(
                OutletPercentPayload.TYPE,
                OutletPercentPayload.STREAM_CODEC,
                OutletPercentPayload::handle
        );

        registrar.playToServer(
                ComparatorUpdatePayload.TYPE,
                ComparatorUpdatePayload.STREAM_CODEC,
                ComparatorUpdatePayload::handle
        );

        registrar.playToServer(
                EjectorFilterPayload.TYPE,
                EjectorFilterPayload.STREAM_CODEC,
                EjectorFilterPayload::handle
        );

        registrar.playToServer(
                ShuntFilterPayload.TYPE,
                ShuntFilterPayload.STREAM_CODEC,
                ShuntFilterPayload::handle
        );

        registrar.playToServer(
                PrinterModePayload.TYPE,
                PrinterModePayload.STREAM_CODEC,
                PrinterModePayload::handle
        );

        registrar.playToServer(
                PrinterToggleDisabledItemPayload.TYPE,
                PrinterToggleDisabledItemPayload.STREAM_CODEC,
                PrinterToggleDisabledItemPayload::handle
        );

        registrar.playToServer(
                RequestContainerScanPayload.TYPE,
                RequestContainerScanPayload.STREAM_CODEC,
                RequestContainerScanPayload::handle
        );

        registrar.playToClient(
                ResponseContainerScanPayload.TYPE,
                ResponseContainerScanPayload.STREAM_CODEC,
                ResponseContainerScanPayload::handle
        );

        registrar.playToServer(
                CollectMemorizersPayload.TYPE,
                CollectMemorizersPayload.STREAM_CODEC,
                CollectMemorizersPayload::handle
        );

        registrar.playToServer(
                ToggleMemorizerSlotLockPayload.TYPE,
                ToggleMemorizerSlotLockPayload.STREAM_CODEC,
                ToggleMemorizerSlotLockPayload::handle
        );

        registrar.playToClient(
                SyncMemorizerSlotLockPayload.TYPE,
                SyncMemorizerSlotLockPayload.STREAM_CODEC,
                SyncMemorizerSlotLockPayload::handle
        );

        registrar.playToClient(
                ResponseRegistrarSyncPayload.TYPE,
                ResponseRegistrarSyncPayload.STREAM_CODEC,
                ResponseRegistrarSyncPayload::handle
        );

        registrar.playToClient(
                RegistrationStageToastPayload.TYPE,
                RegistrationStageToastPayload.STREAM_CODEC,
                RegistrationStageToastPayload::handle
        );

        registrar.playToClient(
                SyncElemenixDataPayload.TYPE,
                SyncElemenixDataPayload.STREAM_CODEC,
                SyncElemenixDataPayload::handle
        );

        registrar.playToClient(
                SyncElemenixDataHashPayload.TYPE,
                SyncElemenixDataHashPayload.STREAM_CODEC,
                SyncElemenixDataHashPayload::handle
        );

        registrar.playToServer(
                RequestElemenixDataPayload.TYPE,
                RequestElemenixDataPayload.STREAM_CODEC,
                (payload, context) -> RequestElemenixDataPayload.handle(context)
        );

        registrar.playToClient(
                SyncElemenixConfigPayload.TYPE,
                SyncElemenixConfigPayload.STREAM_CODEC,
                SyncElemenixConfigPayload::handle
        );

        registrar.playToClient(
                SyncElemenixMappingsPayload.TYPE,
                SyncElemenixMappingsPayload.STREAM_CODEC,
                SyncElemenixMappingsPayload::handle
        );
    }
}
