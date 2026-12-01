package net.lghast.elemenix.network.sync;

import net.lghast.elemenix.config.CommonConfig;
import net.lghast.elemenix.config.SyncedServerConfig;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record SyncElemenixConfigPayload(double discount, double premium, int outletMaxOutput,
                                        int replicatorEnergixCost, int replicatorInterval)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncElemenixConfigPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("elemenix", "sync_elemenix_config"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncElemenixConfigPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, SyncElemenixConfigPayload::discount,
                    ByteBufCodecs.DOUBLE, SyncElemenixConfigPayload::premium,
                    ByteBufCodecs.VAR_INT, SyncElemenixConfigPayload::outletMaxOutput,
                    ByteBufCodecs.VAR_INT, SyncElemenixConfigPayload::replicatorEnergixCost,
                    ByteBufCodecs.VAR_INT, SyncElemenixConfigPayload::replicatorInterval,
                    SyncElemenixConfigPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new SyncElemenixConfigPayload(
                CommonConfig.DC_DISCOUNT.get(),
                CommonConfig.RC_PREMIUM.get(),
                CommonConfig.OUTLET_MAX_OUTPUT_PER_TYPE.get(),
                CommonConfig.REPLICATOR_REPLICATION_ENERGIX_COST.get(),
                CommonConfig.REPLICATOR_REPLICATION_INTERVAL.get()
        ));
    }

    public static void sendAll(ServerPlayer player) {
        send(player);
        SyncElemenixMappingsPayload.send(player);
    }

    public static void handle(SyncElemenixConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            SyncedServerConfig.setScalars(payload.outletMaxOutput(), payload.replicatorEnergixCost()
            );
            Constituents.DISCOUNT = Math.max(Double.MIN_VALUE, Math.min(1.0, payload.discount()));
            Constituents.PREMIUM = Math.max(0.0, payload.premium());
            BaseResolver.bumpGeneration();
        });
    }
}
