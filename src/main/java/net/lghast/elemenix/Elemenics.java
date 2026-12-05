package net.lghast.elemenix;

import net.lghast.elemenix.client.misc.ModItemProperties;
import net.lghast.elemenix.compat.ftbquests.task.ModTaskTypes;
import net.lghast.elemenix.config.ClientConfig;
import net.lghast.elemenix.config.CommonConfig;
import net.lghast.elemenix.core.data.ElemenixDataSource;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.datagen.ModDataGenerators;
import net.lghast.elemenix.common.system.misc.RegistrationStageNotifier;
import net.lghast.elemenix.network.sync.SyncModStartedPayload;
import net.lghast.elemenix.register.content.ModBlockEntities;
import net.lghast.elemenix.register.content.ModBlocks;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.system.*;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.recipe.RecipeHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import javax.annotation.Nullable;
import java.util.List;

@Mod(Elemenics.MOD_ID)
public class Elemenics {
    public static final String MOD_ID = "elemenix";
    public static boolean started = false;
    private boolean commandIgnoredNotified = false;
    private static final boolean FTB_QUESTS_LOADED = ModUtils.isModLoaded("ftbquests");

    @Nullable
    private static ServerLevel currentServerLevel = null;

    public Elemenics(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);

        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModMenus.register(modEventBus);
        ModAdvancementTriggers.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModStats.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModSounds.register(modEventBus);

        if (FTB_QUESTS_LOADED) {
            ModTaskTypes.init();
        }

        modEventBus.addListener(this::gatherData);
        modEventBus.addListener(this::onClientSetup);
        modEventBus.addListener(this::onCommonSetup);

        NeoForge.EVENT_BUS.addListener(this::onServerStarting);
        NeoForge.EVENT_BUS.addListener(this::onServerStarted);
        NeoForge.EVENT_BUS.addListener(this::onServerStopped);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLogin);
    }

    private void gatherData(GatherDataEvent event) {
        ModDataGenerators.gatherData(event);
    }

    public void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ModItemProperties::register);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModStats::init);
    }

    private void onServerStarting(ServerStartingEvent event) {
        started = false;
        currentServerLevel = event.getServer().overworld();
        RegistrationStageNotifier.clear();
        BaseResolver.clearCaches();
    }

    private void onServerStarted(ServerStartedEvent event) {
        currentServerLevel = event.getServer().overworld();
        started = true;
        commandIgnoredNotified = false;
        ElemenixDataSource.setResourceManager(event.getServer().getResourceManager());
        BaseResolver.clearCaches();
        if (RecipeHelper.areRecipesLoaded(currentServerLevel)) {
            BaseResolver.initialize();
        }
        tryNotifyCommandIgnoredResolved(null);
    }

    private void onServerStopped(ServerStoppedEvent event) {
        currentServerLevel = null;
        started = false;
    }

    private void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!event.getEntity().level().isClientSide() && event.getEntity() instanceof ServerPlayer serverPlayer) {
            sendSyncStartedPacket(serverPlayer, started);
            tryNotifyCommandIgnoredResolved(serverPlayer);
        }
    }

    private void tryNotifyCommandIgnoredResolved(@Nullable ServerPlayer player) {
        if (commandIgnoredNotified) return;

        ServerPlayer target = player;
        if (target == null) {
            if (currentServerLevel == null) return;
            target = currentServerLevel.players().stream()
                    .filter(ModUtils::isDeveloper)
                    .findFirst()
                    .orElse(null);
        } else if (!ModUtils.isDeveloper(target)) {
            return;
        }

        if (target == null) return;

        List<String> resolved = BaseResolver.getResolvedCommandIgnoredItems();
        if (resolved.isEmpty()) return;

        target.sendSystemMessage(Component.translatable("message.elemenix.command_ignored_resolved",
                "\n" + String.join("\n", resolved)));
        commandIgnoredNotified = true;
    }

    @Nullable
    public static Level getCurrentLevel() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            return ModUtils.getClientLevel();
        } else {
            return currentServerLevel;
        }
    }

    private void sendSyncStartedPacket(ServerPlayer player, boolean modStarted) {
        SyncModStartedPayload payload = new SyncModStartedPayload(modStarted);
        player.connection.send(payload);
    }

    public static boolean isFtbQuestsLoaded() {
        return FTB_QUESTS_LOADED;
    }
}
