package net.lghast.elemenix.network.sync;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.client.misc.ClientElemenixPrecompute;
import net.lghast.elemenix.config.CommonConfig;
import net.lghast.elemenix.config.SyncedServerConfig;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public record SyncElemenixMappingsPayload(int session, int index, int total, String chunk)
        implements CustomPacketPayload {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int CHUNK_SIZE = 8000;
    private static final int MAX_CHUNKS = 1024;
    private static final AtomicInteger SESSION = new AtomicInteger();

    private static String[] chunks = new String[0];
    private static int received = 0;
    private static int currentSession = Integer.MIN_VALUE;

    public static final CustomPacketPayload.Type<SyncElemenixMappingsPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("elemenix", "sync_elemenix_mappings"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncElemenixMappingsPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SyncElemenixMappingsPayload::session,
                    ByteBufCodecs.VAR_INT, SyncElemenixMappingsPayload::index,
                    ByteBufCodecs.VAR_INT, SyncElemenixMappingsPayload::total,
                    ByteBufCodecs.STRING_UTF8, SyncElemenixMappingsPayload::chunk,
                    SyncElemenixMappingsPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player) {
        JsonObject root = new JsonObject();
        root.add("m", toArray(CommonConfig.ELEMENIX_MAPPINGS.get()));
        root.add("u", toArray(CommonConfig.UNANALYSABLE_LIST.get()));

        String json = root.toString();
        int total = Math.max(1, (json.length() + CHUNK_SIZE - 1) / CHUNK_SIZE);
        int session = SESSION.incrementAndGet();

        for (int i = 0; i < total; i++) {
            int from = Math.min(json.length(), i * CHUNK_SIZE);
            int to = Math.min(json.length(), from + CHUNK_SIZE);
            PacketDistributor.sendToPlayer(player,
                    new SyncElemenixMappingsPayload(session, i, total, json.substring(from, to)));
        }
    }

    public static void handle(SyncElemenixMappingsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.total() <= 0 || payload.total() > MAX_CHUNKS) {
                return;
            }
            if (payload.index() < 0 || payload.index() >= payload.total()) {
                return;
            }

            if (payload.session() != currentSession) {
                currentSession = payload.session();
                chunks = new String[payload.total()];
                received = 0;
            } else if (payload.index() == 0) {
                chunks = new String[payload.total()];
                received = 0;
            }

            if (payload.total() != chunks.length) {
                return;
            }
            if (chunks[payload.index()] != null) {
                return;
            }

            chunks[payload.index()] = payload.chunk();
            received++;
            if (received < chunks.length) {
                return;
            }

            String json = String.join("", chunks);
            chunks = new String[0];
            received = 0;
            apply(json);
        });
    }

    private static void apply(String json) {
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            List<String> mappings = read(root.getAsJsonArray("m"));
            List<String> unanalysable = read(root.getAsJsonArray("u"));

            SyncedServerConfig.setMappings(mappings, unanalysable);
            BaseResolver.loadFromConfig();

            if (Elemenics.started && FMLEnvironment.dist == Dist.CLIENT) {
                ClientElemenixPrecompute.start();
            }
        } catch (Exception exception) {
            LOGGER.error("Failed to apply synced elemenix mappings", exception);
        }
    }

    private static JsonArray toArray(List<? extends String> values) {
        JsonArray array = new JsonArray();
        if (values != null) {
            for (String value : values) {
                if (value != null) {
                    array.add(value);
                }
            }
        }
        return array;
    }

    private static List<String> read(JsonArray array) {
        if (array == null) {
            return List.of();
        }
        List<String> values = new ArrayList<>(array.size());
        for (JsonElement element : array) {
            if (element != null && !element.isJsonNull()) {
                values.add(element.getAsString());
            }
        }
        return List.copyOf(values);
    }
}
