package net.lghast.elemenix.client.cache;

import net.minecraft.core.GlobalPos;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ClientInfuserCache {
    private static final Map<GlobalPos, CacheEntry> cache = new HashMap<>();
    private static final Map<GlobalPos, Long> lastRequest = new HashMap<>();
    private static final long CACHE_DURATION = 5000;
    private static final long REQUEST_INTERVAL = 1000;
    private static final int MAX_REQUEST_ENTRIES = 256;
    private static final int MAX_CACHE_ENTRIES = 256;

    public static void updateCache(GlobalPos pos, long[] data) {
        long now = System.currentTimeMillis();
        if (cache.size() >= MAX_CACHE_ENTRIES && !cache.containsKey(pos)) {
            cache.entrySet().removeIf(entry -> now - entry.getValue().timestamp >= CACHE_DURATION);
            if (cache.size() >= MAX_CACHE_ENTRIES) {
                cache.clear();
            }
        }
        cache.put(pos, new CacheEntry(data, now));
    }

    public static Optional<long[]> getCachedData(GlobalPos pos) {
        CacheEntry entry = cache.get(pos);
        if (entry != null && System.currentTimeMillis() - entry.timestamp < CACHE_DURATION) {
            return Optional.of(entry.data);
        }
        cache.remove(pos);
        return Optional.empty();
    }

    public static boolean shouldRequest(GlobalPos pos) {
        long now = System.currentTimeMillis();
        Long last = lastRequest.get(pos);
        if (last != null && now - last < REQUEST_INTERVAL) {
            return false;
        }
        if (lastRequest.size() >= MAX_REQUEST_ENTRIES) {
            lastRequest.clear();
        }
        lastRequest.put(pos, now);
        return true;
    }

    private record CacheEntry(long[] data, long timestamp) {}
}
