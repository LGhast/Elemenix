package net.lghast.elemenix.client.screen.registrar;

import net.lghast.elemenix.client.cache.ClientRegistrarCache;
import net.lghast.elemenix.client.search.SearchQuery;
import net.lghast.elemenix.common.content.blockentity.MemoryRegistrarBlockEntity;
import net.lghast.elemenix.common.system.datacomponent.PotionMemories;
import net.lghast.elemenix.compat.jech.JechCompat;
import net.lghast.elemenix.core.operation.PotionStackHelper;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.register.system.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class RegistrarEntryModel {
    private static final ResourceLocation WATER_POTION_ID = ResourceLocation.parse("minecraft:water");

    private final List<RegistrarEntry> entries = new ArrayList<>();
    private final List<RegistrarEntry> baseEntries = new ArrayList<>();
    private int currentPage = 0;
    private int baseVersion = 0;
    private Object pinyinSearcher = null;
    private int pinyinBaseVersion = -1;
    private final Map<Item, List<String>> tagIdsCache = new HashMap<>();
    private long tagIdsGeneration = Long.MIN_VALUE;
    private boolean tagIdsDeveloperMode = false;
    private long hiddenGeneration = Long.MIN_VALUE;
    private boolean hiddenReady = false;
    private final Map<Item, Boolean> hiddenCache = new HashMap<>();
    private int countsVersion = -1;
    private boolean countsReady;
    private int totalItemCount;
    private int registeredItemCount;

    public List<RegistrarEntry> getEntries() {
        return entries;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void resetPage() {
        currentPage = 0;
    }

    public void changePage(int delta) {
        int totalPages = getTotalPages();
        currentPage = (currentPage + delta + totalPages) % totalPages;
    }

    public int getTotalPages() {
        return Math.max(1, (int) Math.ceil((double) entries.size() / RegistrarLayout.PAGE_SIZE));
    }

    public void rebuild(RegistrarEntryOptions options, String rawQuery) {
        baseEntries.clear();

        if (options.developerMode()) {
            rebuildDeveloperEntries(options.developerFilter());
        } else {
            Set<ResourceLocation> registeredItems = ClientRegistrarCache.getItems();
            Set<PotionMemories.Entry> registeredPotions = ClientRegistrarCache.getPotions();
            boolean showUnregistered = options.showUnregistered();
            boolean showPotions = options.showPotions();

            for (ResourceLocation id : registeredItems) {
                Item item = BuiltInRegistries.ITEM.get(id);
                if (isItemHidden(item)) continue;
                baseEntries.add(itemEntry(new ItemStack(item), true));
            }

            if (showPotions) {
                for (PotionMemories.Entry potion : registeredPotions) {
                    ItemStack stack = PotionStackHelper.createOrEmpty(potion);
                    if (stack.isEmpty()) continue;
                    baseEntries.add(potionEntry(stack, potion));
                }
            }

            if (showUnregistered) {
                for (Item item : BuiltInRegistries.ITEM) {
                    if (isItemHidden(item)) continue;
                    if (isPotionLike(item)) continue;
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                    if (registeredItems.contains(id)) continue;
                    baseEntries.add(itemEntry(new ItemStack(item), false));
                }
            }

            if (showUnregistered && showPotions) {
                Set<ResourceLocation> registeredPotionItems = new HashSet<>();
                for (PotionMemories.Entry potion : registeredPotions) {
                    registeredPotionItems.add(potion.itemId());
                }
                for (Item item : BuiltInRegistries.ITEM) {
                    if (item == Items.AIR) continue;
                    if (!isPotionLike(item)) continue;
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                    if (registeredPotionItems.contains(id)) continue;
                    baseEntries.add(itemEntry(new ItemStack(item), false));
                }
            }
        }

        baseVersion++;
        sortEntries(options);
        entries.clear();
        entries.addAll(baseEntries);
        applySearchFilter(rawQuery, options.developerMode());
        clampPage();
    }

    public void refilter(String rawQuery, boolean developerMode) {
        entries.clear();
        entries.addAll(baseEntries);
        applySearchFilter(rawQuery, developerMode);
        clampPage();
    }

    private void rebuildDeveloperEntries(int developerFilter) {
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            if (developerFilter >= 0 && !matchesDeveloperFilter(item, developerFilter)) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (isPotionLike(item)) {
                PotionMemories.Entry entry = new PotionMemories.Entry(id, WATER_POTION_ID);
                ItemStack stack = PotionStackHelper.createOrEmpty(entry);
                if (stack.isEmpty()) continue;
                baseEntries.add(potionEntry(stack, entry));
            } else {
                baseEntries.add(itemEntry(new ItemStack(item), true));
            }
        }
    }

    private boolean matchesDeveloperFilter(Item item, int developerFilter) {
        ItemStack stack = new ItemStack(item);
        return switch (developerFilter) {
            case 0 -> BaseResolver.isUnanalysable(item)
                    && !stack.is(ModTags.STRICTLY_UNANALYSABLE)
                    && !stack.is(ModTags.COMMAND_IGNORED)
                    && !stack.is(ModTags.SPAWN_EGGS);
            case 1 -> stack.is(ModTags.STRICTLY_UNANALYSABLE);
            case 2 -> stack.is(ModTags.COMMAND_IGNORED);
            case 3 -> stack.is(ModTags.SPAWN_EGGS);
            default -> true;
        };
    }

    private void sortEntries(RegistrarEntryOptions options) {
        if (options.sortByMod()) {
            baseEntries.sort(Comparator.comparing((RegistrarEntry e) -> modSortKey(e.sortNamespace()))
                    .thenComparing(RegistrarEntry::sortNamespace)
                    .thenComparing(RegistrarEntry::sortPath)
                    .thenComparing(RegistrarEntry::sortTiebreak));
        } else {
            baseEntries.sort(Comparator.comparing(RegistrarEntry::sortPath)
                    .thenComparing(RegistrarEntry::sortTiebreak)
                    .thenComparing(RegistrarEntry::sortNamespace));
        }
        if (options.putUnregisteredLast()) {
            baseEntries.sort(Comparator.comparing(RegistrarEntry::registered).reversed());
        }
    }

    private void applySearchFilter(String rawQuery, boolean developerMode) {
        entries.clear();
        entries.addAll(baseEntries);
        String query = rawQuery == null ? "" : rawQuery.trim();
        if (query.isEmpty()) return;

        SearchQuery search = SearchQuery.parse(query);
        if (search.isEmpty()) return;

        boolean nameSearch = search.hasName();

        if (nameSearch && JechCompat.isAvailable()) {
            ensureRegistrarPinyinIndex();
            Set<Object> matched = pinyinSearcher == null ? null : JechCompat.searchValues(pinyinSearcher, search.name());
            if (matched != null && !matched.isEmpty()) {
                List<RegistrarEntry> filtered = new ArrayList<>();
                for (int i = 0; i < entries.size(); i++) {
                    RegistrarEntry entry = entries.get(i);
                    if (matched.contains(i) && entry.registered()
                            && matchesSearch(search, entry, developerMode)) {
                        filtered.add(entry);
                    }
                }
                entries.clear();
                entries.addAll(filtered);
                return;
            }
        }

        List<RegistrarEntry> filtered = new ArrayList<>();
        for (RegistrarEntry entry : entries) {
            if (nameSearch && !entry.registered()) continue;
            if (!matchesSearch(search, entry, developerMode)) continue;
            if (nameSearch && search.mismatchesName(entry.stack())) continue;
            filtered.add(entry);
        }
        entries.clear();
        entries.addAll(filtered);
    }

    private void ensureRegistrarPinyinIndex() {
        if (pinyinBaseVersion == baseVersion) return;
        pinyinSearcher = JechCompat.createSearcher();
        if (pinyinSearcher == null) return;
        for (int i = 0; i < entries.size(); i++) {
            ItemStack stack = entries.get(i).stack();
            if (!stack.isEmpty()) {
                JechCompat.putEntry(pinyinSearcher, stack.getHoverName().getString(), i);
            }
        }
        pinyinBaseVersion = baseVersion;
    }

    private boolean matchesSearch(SearchQuery search, RegistrarEntry entry, boolean developerMode) {
        if (!search.matchesNonTagFilters(entry.stack())) return false;
        if (search.noTags()) return true;
        return search.matchesTagIds(getTagIds(entry.stack(), developerMode));
    }

    private List<String> getTagIds(ItemStack stack, boolean developerMode) {
        long generation = BaseResolver.getGeneration();
        if (generation != tagIdsGeneration || tagIdsDeveloperMode != developerMode) {
            tagIdsGeneration = generation;
            tagIdsDeveloperMode = developerMode;
            tagIdsCache.clear();
        }
        return tagIdsCache.computeIfAbsent(stack.getItem(), item -> {
            List<String> ids = new ArrayList<>();
            stack.getTags()
                    .map(tag -> tag.location().toString().toLowerCase(Locale.ROOT))
                    .forEach(ids::add);
            if (developerMode && item instanceof SpawnEggItem spawnEggItem) {
                EntityType<?> entityType = spawnEggItem.getType(stack);
                entityType.getTags()
                        .map(tag -> tag.location().toString().toLowerCase(Locale.ROOT))
                        .forEach(ids::add);
            }
            return ids;
        });
    }

    private static String modSortKey(String namespace) {
        return "minecraft".equals(namespace) ? "" : namespace;
    }

    private static RegistrarEntry itemEntry(ItemStack stack, boolean registered) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return new RegistrarEntry(stack, registered, id.getNamespace(), id.getPath(), "");
    }

    private static RegistrarEntry potionEntry(ItemStack stack, PotionMemories.Entry potion) {
        String tiebreak = potion.potionId().equals(WATER_POTION_ID) ? "" : potion.potionId().getPath();
        return new RegistrarEntry(stack, true, potion.potionId().getNamespace(), potion.itemId().getPath(), tiebreak);
    }

    private static boolean isPotionLike(Item item) {
        return new ItemStack(item).is(ModTags.POTIONLIKE);
    }

    private boolean isItemHidden(Item item) {
        long generation = BaseResolver.getGeneration();
        boolean ready = BaseResolver.isReady();
        if (generation != hiddenGeneration || ready != hiddenReady) {
            hiddenGeneration = generation;
            hiddenReady = ready;
            hiddenCache.clear();
        }
        Boolean cached = hiddenCache.get(item);
        if (cached != null) {
            return cached;
        }
        boolean hidden = shouldHide(item);
        hiddenCache.put(item, hidden);
        return hidden;
    }

    private static boolean shouldHide(Item item) {
        if (item == Items.AIR) return true;
        if (MemoryRegistrarBlockEntity.isBuiltInMemoryItem(item)) return false;
        ItemStack stack = new ItemStack(item);
        if (stack.is(ModTags.UNMEMORIZABLE)) return true;
        if (stack.is(ModTags.REGISTRAR_HIDDEN)) return true;
        return BaseResolver.isUnanalysable(item);
    }

    private void ensureCounts() {
        int cacheVersion = ClientRegistrarCache.getVersion();
        boolean ready = BaseResolver.isReady();
        if (countsVersion == cacheVersion && countsReady == ready) {
            return;
        }

        countsVersion = cacheVersion;
        countsReady = ready;

        int total = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            if (isItemHidden(item)) continue;
            total++;
        }
        totalItemCount = total;

        Set<ResourceLocation> baseIds = new HashSet<>();
        for (ResourceLocation id : ClientRegistrarCache.getItems()) {
            if (isItemHidden(BuiltInRegistries.ITEM.get(id))) continue;
            baseIds.add(id);
        }
        for (PotionMemories.Entry potion : ClientRegistrarCache.getPotions()) {
            if (isItemHidden(BuiltInRegistries.ITEM.get(potion.itemId()))) continue;
            baseIds.add(potion.itemId());
        }
        registeredItemCount = baseIds.size();
    }

    public int getRegisteredCount() {
        ensureCounts();
        return registeredItemCount;
    }

    public int getTotalCount() {
        ensureCounts();
        return totalItemCount;
    }

    private void clampPage() {
        int totalPages = getTotalPages();
        if (currentPage >= totalPages) {
            currentPage = totalPages - 1;
        }
        if (currentPage < 0) {
            currentPage = 0;
        }
    }
}
