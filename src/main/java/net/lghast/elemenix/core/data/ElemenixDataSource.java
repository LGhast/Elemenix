package net.lghast.elemenix.core.data;

import net.lghast.elemenix.Elemenics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.CRC32;

public final class ElemenixDataSource {
    public static final String CONSTITUENTS = "mod_constituents";
    public static final String RECIPES = "technical_recipes";
    public static final String POTIONLIKE = "potionlike";

    private static final Logger LOGGER = LogManager.getLogger();

    @Nullable
    private static volatile ResourceManager resourceManager;
    private static volatile boolean authoritative;
    @Nullable
    private static volatile Map<String, String> networkConstituents;
    @Nullable
    private static volatile Map<String, String> networkRecipes;
    @Nullable
    private static volatile Map<String, String> networkPotionlike;
    @Nullable
    private static volatile Map<String, String> cachedConstituents;
    @Nullable
    private static volatile Map<String, String> cachedRecipes;
    @Nullable
    private static volatile Map<String, String> cachedPotionlike;

    private ElemenixDataSource() {
    }

    public static void setResourceManager(@Nullable ResourceManager manager) {
        authoritative = true;
        applyManager(manager);
    }

    public static void setFallbackResourceManager(@Nullable ResourceManager manager) {
        if (!authoritative && networkConstituents == null) {
            applyManager(manager);
        }
    }

    private static void applyManager(@Nullable ResourceManager manager) {
        if (manager != resourceManager) {
            resourceManager = manager;
            cachedConstituents = null;
            cachedRecipes = null;
            cachedPotionlike = null;
        }
    }

    public static void invalidate() {
        cachedConstituents = null;
        cachedRecipes = null;
        cachedPotionlike = null;
    }

    public static boolean hasNetworkData() {
        return networkConstituents != null;
    }

    public static void setFromNetwork(Map<String, String> constituents, Map<String, String> recipes, Map<String, String> potionlike) {
        networkConstituents = Collections.unmodifiableMap(new LinkedHashMap<>(constituents));
        networkRecipes = Collections.unmodifiableMap(new LinkedHashMap<>(recipes));
        networkPotionlike = Collections.unmodifiableMap(new LinkedHashMap<>(potionlike));
        cachedConstituents = null;
        cachedRecipes = null;
        cachedPotionlike = null;
    }

    public static void clearNetworkData() {
        networkConstituents = null;
        networkRecipes = null;
        networkPotionlike = null;
        cachedConstituents = null;
        cachedRecipes = null;
        cachedPotionlike = null;
    }

    public static Map<String, String> files(String folder) {
        if (networkConstituents != null) {
            return switch (folder) {
                case CONSTITUENTS -> networkConstituents;
                case RECIPES -> networkRecipes == null ? Map.of() : networkRecipes;
                case POTIONLIKE -> networkPotionlike == null ? Map.of() : networkPotionlike;
                default -> Map.of();
            };
        }

        ResourceManager manager = resolveManager();
        if (manager == null) {
            return Map.of();
        }

        return switch (folder) {
            case CONSTITUENTS -> {
                if (cachedConstituents == null) {
                    cachedConstituents = read(manager, folder);
                }
                yield cachedConstituents;
            }
            case RECIPES -> {
                if (cachedRecipes == null) {
                    cachedRecipes = read(manager, folder);
                }
                yield cachedRecipes;
            }
            case POTIONLIKE -> {
                if (cachedPotionlike == null) {
                    cachedPotionlike = read(manager, folder);
                }
                yield cachedPotionlike;
            }
            default -> Map.of();
        };
    }

    @Nullable
    private static ResourceManager resolveManager() {
        return resourceManager;
    }

    public static boolean hasSource() {
        return networkConstituents != null || resourceManager != null;
    }

    public static boolean hasAnyData() {
        return !files(CONSTITUENTS).isEmpty() || !files(RECIPES).isEmpty() || !files(POTIONLIKE).isEmpty();
    }

    public static int dataHash() {
        CRC32 crc = new CRC32();
        updateHash(crc, files(CONSTITUENTS));
        updateHash(crc, files(RECIPES));
        updateHash(crc, files(POTIONLIKE));
        return (int) crc.getValue();
    }

    private static void updateHash(CRC32 crc, Map<String, String> files) {
        for (Map.Entry<String, String> entry : files.entrySet()) {
            crc.update(entry.getKey().getBytes(StandardCharsets.UTF_8));
            crc.update(0);
            crc.update(entry.getValue().getBytes(StandardCharsets.UTF_8));
            crc.update(0);
        }
    }

    private static Map<String, String> read(ResourceManager manager, String folder) {
        Map<ResourceLocation, List<Resource>> stacks = manager.listResourceStacks(folder,
                location -> location.getNamespace().equals(Elemenics.MOD_ID) && location.getPath().endsWith(".json"));

        List<FileEntry> files = new ArrayList<>();
        for (Map.Entry<ResourceLocation, List<Resource>> entry : stacks.entrySet()) {
            String path = entry.getKey().getPath();
            if (!path.startsWith(folder + "/")) continue;

            Resource best = null;
            int bestTier = Integer.MIN_VALUE;
            for (Resource resource : entry.getValue()) {
                int tier = tierOf(resource.source());
                if (best == null || tier > bestTier) {
                    best = resource;
                    bestTier = tier;
                }
            }
            if (best == null) continue;

            String text = readText(best);
            if (text == null) continue;
            files.add(new FileEntry(path.substring(folder.length() + 1), text, bestTier, best.source().packId()));
        }

        files.sort(Comparator.comparingInt(FileEntry::tier)
                .thenComparing(FileEntry::pack)
                .thenComparing(FileEntry::name));

        Map<String, String> result = new LinkedHashMap<>();
        for (FileEntry file : files) {
            result.put(file.name(), file.text());
        }
        return Collections.unmodifiableMap(result);
    }

    private static int tierOf(PackResources pack) {
        String id = pack.packId();
        if (id.startsWith("mod/") || id.equals("vanilla")) {
            return 0;
        }
        return 1;
    }

    private record FileEntry(String name, String text, int tier, String pack) {
    }

    @Nullable
    private static String readText(Resource resource) {
        try (Reader reader = resource.openAsReader()) {
            StringBuilder builder = new StringBuilder();
            char[] buffer = new char[4096];
            int read;
            while ((read = reader.read(buffer)) >= 0) {
                builder.append(buffer, 0, read);
            }
            return builder.toString();
        } catch (Exception exception) {
            LOGGER.error("Failed to read elemenix data file", exception);
            return null;
        }
    }
}
