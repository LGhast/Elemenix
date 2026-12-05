package net.lghast.elemenix.client.misc;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
public final class ClientRepresentatives {
    private ClientRepresentatives() {}

    public static Set<ResourceLocation> collectItemTagIds() {
        return new HashSet<>(loadItemRepresentatives().keySet());
    }

    public static Set<ResourceLocation> collectEntityTagIds() {
        return new HashSet<>(loadEntityRepresentatives().keySet());
    }

    public static Map<ResourceLocation, Item> loadItemRepresentatives() {
        Map<ResourceLocation, Item> map = new HashMap<>();
        for (Resource resource : getRepresentativeResources("item.json")) {
            try (Reader reader = resource.openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (json.has("replace") && json.get("replace").getAsBoolean()) {
                    map.clear();
                }
                for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                    if (entry.getKey().equals("replace")) continue;
                    ResourceLocation tagId = ResourceLocation.tryParse(entry.getKey());
                    if (tagId == null) continue;
                    for (String candidate : parseCandidates(entry.getValue())) {
                        ResourceLocation itemId = ResourceLocation.tryParse(candidate);
                        if (itemId == null) continue;
                        Item item = BuiltInRegistries.ITEM.get(itemId);
                        if (item != Items.AIR) {
                            map.put(tagId, item);
                            break;
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return map;
    }

    public static Map<ResourceLocation, ItemStack> loadEntityRepresentatives() {
        Map<ResourceLocation, ItemStack> map = new HashMap<>();
        for (Resource resource : getRepresentativeResources("entity.json")) {
            try (Reader reader = resource.openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (json.has("replace") && json.get("replace").getAsBoolean()) {
                    map.clear();
                }
                for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                    if (entry.getKey().equals("replace")) continue;
                    ResourceLocation tagId = ResourceLocation.tryParse(entry.getKey());
                    if (tagId == null) continue;
                    for (String candidate : parseCandidates(entry.getValue())) {
                        ItemStack icon = resolveEntityRepresentative(candidate);
                        if (icon != null) {
                            map.put(tagId, icon);
                            break;
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return map;
    }

    private static List<Resource> getRepresentativeResources(String fileName) {
        List<Resource> resources = new ArrayList<>();
        Minecraft minecraft = Minecraft.getInstance();
        List<String> namespaces = new ArrayList<>(minecraft.getResourceManager().getNamespaces());
        namespaces.sort(Comparator.naturalOrder());
        for (String namespace : namespaces) {
            ResourceLocation location = ResourceLocation.fromNamespaceAndPath(namespace, "representatives/" + fileName);
            resources.addAll(minecraft.getResourceManager().getResourceStack(location));
        }
        return resources;
    }

    @Nullable
    private static ItemStack resolveEntityRepresentative(String candidate) {
        ResourceLocation id = ResourceLocation.tryParse(candidate);
        if (id == null) return null;
        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(id);
        SpawnEggItem egg = SpawnEggItem.byId(entityType);
        if (egg != null) return new ItemStack(egg);
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item != Items.AIR) return new ItemStack(item);
        return null;
    }

    private static List<String> parseCandidates(JsonElement element) {
        List<String> candidates = new ArrayList<>();
        if (element.isJsonArray()) {
            for (JsonElement e : element.getAsJsonArray()) {
                if (e.isJsonPrimitive()) {
                    candidates.add(e.getAsString());
                }
            }
        } else if (element.isJsonPrimitive()) {
            for (String part : element.getAsString().split(";")) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    candidates.add(trimmed);
                }
            }
        }
        return candidates;
    }
}
