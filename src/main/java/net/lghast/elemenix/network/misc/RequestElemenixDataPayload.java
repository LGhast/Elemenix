package net.lghast.elemenix.network.misc;

import net.lghast.elemenix.network.sync.SyncElemenixDataPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record RequestElemenixDataPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RequestElemenixDataPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("elemenix", "request_elemenix_data"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestElemenixDataPayload> STREAM_CODEC =
            StreamCodec.unit(new RequestElemenixDataPayload());

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                SyncElemenixDataPayload.send(player);
            }
        });
    }
}
