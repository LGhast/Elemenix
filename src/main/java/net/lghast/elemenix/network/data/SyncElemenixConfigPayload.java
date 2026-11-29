package net.lghast.elemenix.network.data;

import net.lghast.elemenix.config.CommonConfig;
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

public record SyncElemenixConfigPayload(double discount, double premium) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncElemenixConfigPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("elemenix", "sync_elemenix_config"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncElemenixConfigPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, SyncElemenixConfigPayload::discount,
                    ByteBufCodecs.DOUBLE, SyncElemenixConfigPayload::premium,
                    SyncElemenixConfigPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new SyncElemenixConfigPayload(
                CommonConfig.DC_DISCOUNT.get(),
                CommonConfig.RC_PREMIUM.get()
        ));
    }

    public static void handle(SyncElemenixConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Constituents.DISCOUNT = Math.max(Double.MIN_VALUE, Math.min(1.0, payload.discount()));
            Constituents.PREMIUM = Math.max(0.0, payload.premium());
            BaseResolver.bumpGeneration();
        });
    }
}
