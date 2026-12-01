package net.lghast.elemenix.network.sync;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.client.misc.ClientElemenixPrecompute;
import net.lghast.elemenix.core.data.ElemenixDataSource;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record SyncElemenixDataPayload(int index, int total, String chunk) implements CustomPacketPayload {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int CHUNK_SIZE = 16000;

    public static final CustomPacketPayload.Type<SyncElemenixDataPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("elemenix", "sync_elemenix_data"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncElemenixDataPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SyncElemenixDataPayload::index,
                    ByteBufCodecs.VAR_INT, SyncElemenixDataPayload::total,
                    ByteBufCodecs.STRING_UTF8, SyncElemenixDataPayload::chunk,
                    SyncElemenixDataPayload::new
            );

    private static final List<String> RECEIVED = new ArrayList<>();
    private static int expected = 0;

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player) {
        Map<String, String> constituents = ElemenixDataSource.files(ElemenixDataSource.CONSTITUENTS);
        Map<String, String> recipes = ElemenixDataSource.files(ElemenixDataSource.RECIPES);
        Map<String, String> potionlike = ElemenixDataSource.files(ElemenixDataSource.POTIONLIKE);
        if (constituents.isEmpty() && recipes.isEmpty() && potionlike.isEmpty()) {
            return;
        }

        JsonObject root = new JsonObject();
        root.add("c", toJson(constituents));
        root.add("r", toJson(recipes));
        root.add("p", toJson(potionlike));

        String json = root.toString();
        int total = Math.max(1, (json.length() + CHUNK_SIZE - 1) / CHUNK_SIZE);
        for (int i = 0; i < total; i++) {
            int from = Math.min(json.length(), i * CHUNK_SIZE);
            int to = Math.min(json.length(), from + CHUNK_SIZE);
            PacketDistributor.sendToPlayer(player, new SyncElemenixDataPayload(i, total, json.substring(from, to)));
        }
    }

    private static JsonObject toJson(Map<String, String> files) {
        JsonObject object = new JsonObject();
        for (Map.Entry<String, String> entry : files.entrySet()) {
            object.addProperty(entry.getKey(), entry.getValue());
        }
        return object;
    }

    public static void handle(SyncElemenixDataPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.index() == 0) {
                RECEIVED.clear();
                expected = payload.total();
            }
            RECEIVED.add(payload.chunk());
            if (RECEIVED.size() < expected) {
                return;
            }

            String json = String.join("", RECEIVED);
            RECEIVED.clear();
            expected = 0;

            try {
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                ElemenixDataSource.setFromNetwork(
                        read(root.getAsJsonObject("c")),
                        read(root.getAsJsonObject("r")),
                        read(root.getAsJsonObject("p")));
                BaseResolver.clearCaches();
                if (Elemenics.started && FMLEnvironment.dist == Dist.CLIENT) {
                    ClientElemenixPrecompute.start();
                }
            } catch (Exception exception) {
                LOGGER.error("Failed to apply synced elemenix data", exception);
            }
        });
    }

    private static Map<String, String> read(JsonObject object) {
        Map<String, String> result = new LinkedHashMap<>();
        if (object == null) {
            return result;
        }
        for (String key : object.keySet()) {
            result.put(key, object.get(key).getAsString());
        }
        return result;
    }
}
