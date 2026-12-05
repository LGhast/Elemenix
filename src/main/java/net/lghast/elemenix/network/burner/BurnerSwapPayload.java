package net.lghast.elemenix.network.burner;

import net.lghast.elemenix.common.system.menu.MemoryBurnerMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record BurnerSwapPayload(int selectedIndex, int targetIndex) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BurnerSwapPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath("elemenix", "burner_swap")
            );

    public static final StreamCodec<FriendlyByteBuf, BurnerSwapPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, BurnerSwapPayload::selectedIndex,
                    ByteBufCodecs.VAR_INT, BurnerSwapPayload::targetIndex,
                    BurnerSwapPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BurnerSwapPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player &&
                    player.containerMenu instanceof MemoryBurnerMenu menu) {
                menu.swapItems(payload.selectedIndex(), payload.targetIndex());
            }
        });
    }
}
