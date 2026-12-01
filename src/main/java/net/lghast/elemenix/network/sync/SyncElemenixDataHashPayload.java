package net.lghast.elemenix.network.sync;

import net.lghast.elemenix.core.data.ElemenixDataSource;
import net.lghast.elemenix.network.misc.RequestElemenixDataPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record SyncElemenixDataHashPayload(int hash) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncElemenixDataHashPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("elemenix", "sync_elemenix_data_hash"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncElemenixDataHashPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SyncElemenixDataHashPayload::hash,
                    SyncElemenixDataHashPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player) {
        if (!ElemenixDataSource.hasAnyData()) {
            return;
        }
        PacketDistributor.sendToPlayer(player, new SyncElemenixDataHashPayload(ElemenixDataSource.dataHash()));
    }

    public static void handle(SyncElemenixDataHashPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (ElemenixDataSource.dataHash() != payload.hash()) {
                PacketDistributor.sendToServer(new RequestElemenixDataPayload());
            }
        });
    }
}
