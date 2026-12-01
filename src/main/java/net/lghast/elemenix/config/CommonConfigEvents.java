package net.lghast.elemenix.config;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.common.system.misc.ScanHelper;
import net.lghast.elemenix.network.sync.SyncElemenixConfigPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

@SuppressWarnings("unused")
@EventBusSubscriber(modid = Elemenics.MOD_ID)
public class CommonConfigEvents {
    @SubscribeEvent
    public static void onConfigLoaded(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == CommonConfig.SPEC) {
            BaseResolver.loadFromConfig();
            if (shouldLoadConstituents()) {
                Constituents.loadFromConfig();
            }
            ScanHelper.loadFromConfig();
            BaseResolver.bumpGeneration();
        }
    }

    @SubscribeEvent
    public static void onConfigReloaded(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == CommonConfig.SPEC) {
            BaseResolver.loadFromConfig();
            if (shouldLoadConstituents()) {
                Constituents.loadFromConfig();
            }
            ScanHelper.loadFromConfig();
            BaseResolver.bumpGeneration();

            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                server.execute(BaseResolver::initialize);

                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    SyncElemenixConfigPayload.sendAll(player);
                }
            }
        }
    }

    private static boolean shouldLoadConstituents() {
        return FMLEnvironment.dist != Dist.CLIENT
                || !Elemenics.started
                || ServerLifecycleHooks.getCurrentServer() != null;
    }
}
