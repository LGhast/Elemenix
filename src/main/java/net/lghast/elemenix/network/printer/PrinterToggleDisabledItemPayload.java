package net.lghast.elemenix.network.printer;

import net.lghast.elemenix.common.system.menu.PrinterMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record PrinterToggleDisabledItemPayload(String key) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PrinterToggleDisabledItemPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("elemenix", "printer_toggle_disabled_item"));

    public static final StreamCodec<FriendlyByteBuf, PrinterToggleDisabledItemPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, PrinterToggleDisabledItemPayload::key,
                    PrinterToggleDisabledItemPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PrinterToggleDisabledItemPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof PrinterMenu menu) {
                menu.toggleDisabled(payload.key());
            }
        });
    }
}
