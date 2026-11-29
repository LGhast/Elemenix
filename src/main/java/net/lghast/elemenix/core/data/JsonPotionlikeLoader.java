package net.lghast.elemenix.core.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.lghast.elemenix.common.util.ModUtils;
import net.minecraft.world.item.Item;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;

/**
 * Maps potion-content-bearing items to the ratio between one item and one potion content.
 * Loaded from data/elemenix/potionlike across every mod and datapack.
 */
public class JsonPotionlikeLoader {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setLenient().create();

    private static final Map<Item, Double> RATIO_MAP = new HashMap<>();

    public static void loadAll() {
        RATIO_MAP.clear();

        for (Map.Entry<String, String> entry : ElemenixDataSource.files(ElemenixDataSource.POTIONLIKE).entrySet()) {
            parseFile(entry.getKey(), entry.getValue());
        }
    }

    private static void parseFile(String name, String text) {
        try {
            JsonObject root = GSON.fromJson(new StringReader(text), JsonObject.class);
            if (root == null) return;

            if (root.has("mod_id")) {
                String modId = root.get("mod_id").getAsString();
                if (!ModUtils.hasServerMod(modId)) return;
            }

            JsonArray entries = root.getAsJsonArray("entries");
            if (entries == null) return;

            for (JsonElement elem : entries) {
                JsonObject obj = elem.getAsJsonObject();
                String itemId = obj.get("item").getAsString();
                double ratio = obj.get("content_ratio").getAsDouble();

                Item item = ModUtils.getItemFromString(itemId);
                if (item != null) {
                    RATIO_MAP.put(item, ratio);
                } else {
                    LOGGER.warn("Unknown item ID in potion content ratios: {}", itemId);
                }
            }
        } catch (Exception exception) {
            LOGGER.error("Failed to parse potion content ratio file: {}", name, exception);
        }
    }

    public static double getContentRatio(Item item) {
        return RATIO_MAP.getOrDefault(item, 1.0);
    }

    public static void clear() {
        RATIO_MAP.clear();
    }
}
