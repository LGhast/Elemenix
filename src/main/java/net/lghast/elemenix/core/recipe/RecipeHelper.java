package net.lghast.elemenix.core.recipe;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.system.ModRecipes;
import net.lghast.elemenix.register.system.ModTags;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.core.Elemenix;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.resolver.FluidResolver;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Derives item constituents from recipes; among all valid recipes for an item,
 * the one with the smallest total input constituents defines its composition.
 */
public class RecipeHelper {
    private static final Map<ResourceLocation, Item> RECIPE_OUTPUT_CACHE = new ConcurrentHashMap<>();
    private static final Set<ResourceLocation> RECIPE_IGNORED_CACHE = ConcurrentHashMap.newKeySet();
    private static final Map<Item, List<RecipeEntry>> RECIPE_MAP = new ConcurrentHashMap<>();
    private static final Map<RecipeType<?>, Boolean> RECIPE_TYPE_VALIDITY_CACHE = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RecipeInfo> INFO_CACHE = new ConcurrentHashMap<>();

    private static final ThreadLocal<Integer> BEST_RECIPE_DEPTH = ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<Integer> IN_PROGRESS_DEPTH = ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<Boolean> IN_PROGRESS_SEEN = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Boolean> TRANSIENT_FAILURE = ThreadLocal.withInitial(() -> false);

    private static final List<String> RECIPE_TYPES_NORMAL = new ArrayList<>();
    private static final List<String> RECIPE_TYPES_WITH_CONTAINER = new ArrayList<>();
    private static final List<String> RECIPE_TYPES_WITH_FLUIDS = new ArrayList<>();
    private static final List<String> RECIPE_TYPES_BREWING_LIKE = new ArrayList<>();
    private static final List<String> RECIPE_TYPES_GLODIUM = new ArrayList<>();
    private static final List<String> RECIPE_TYPES_GLODIUMS = new ArrayList<>();

    private static final boolean FARMERS_DELIGHT_LOADED;
    private static final boolean ANVILCRAFT_LOADED;
    private static final boolean CATACLYSM_LOADED;
    private static final boolean AE2_LOADED;
    private static final boolean AETHER_LOADED;
    private static final boolean CONFLUENCE_LOADED;
    private static final boolean KALEIDOSCOPE_LOADED;
    private static final boolean IRONS_SPELLBOOKS_LOADED;
    private static final boolean GOETY_LOADED;
    private static final boolean DELIGHTO_FLIGHT_LOADED;

    private static volatile boolean indexed = false;
    private static volatile boolean precomputing = false;
    private static volatile Thread precomputingThread = null;

    private static final Logger LOGGER = LogManager.getLogger();

    static {
        FARMERS_DELIGHT_LOADED = ModUtils.isModLoaded("farmersdelight");
        ANVILCRAFT_LOADED = ModUtils.isModLoaded("anvilcraft");
        CATACLYSM_LOADED = ModUtils.isModLoaded("cataclysm");
        AE2_LOADED = ModUtils.isModLoaded("ae2");
        AETHER_LOADED = ModUtils.isModLoaded("aether");
        CONFLUENCE_LOADED = ModUtils.isModLoaded("confluence");
        KALEIDOSCOPE_LOADED = ModUtils.isModLoaded("kaleidoscope_cookery");
        IRONS_SPELLBOOKS_LOADED = ModUtils.isModLoaded("irons_spellbooks");
        GOETY_LOADED = ModUtils.isModLoaded("goety");
        DELIGHTO_FLIGHT_LOADED = ModUtils.isModLoaded("delighto_flight");

        if(FARMERS_DELIGHT_LOADED){
            RECIPE_TYPES_WITH_CONTAINER.add("farmersdelight:cooking");
            if(ModUtils.isModLoaded("dungeonsdelight")){
                RECIPE_TYPES_WITH_CONTAINER.add("dungeonsdelight:monster_cooking");
            }
            if(ModUtils.isModLoaded("minersdelight")){
                RECIPE_TYPES_WITH_CONTAINER.add("minersdelight:cooking");
            }
            if(ModUtils.isModLoaded("youkaishomecoming")){
                RECIPE_TYPES_WITH_CONTAINER.add("youkaishomecoming:moka_pot");
                RECIPE_TYPES_WITH_CONTAINER.add("youkaishomecoming:kettle");
                RECIPE_TYPES_NORMAL.add("youkaishomecoming:steaming");
            }
            if(ModUtils.isModLoaded("youkaisfeasts")){
                RECIPE_TYPES_WITH_CONTAINER.add("youkaisfeasts:moka_pot");
                RECIPE_TYPES_NORMAL.add("youkaisfeasts:steaming");
            }
            if(DELIGHTO_FLIGHT_LOADED){
                RECIPE_TYPES_NORMAL.add("delighto_flight:spinning");
            }
        }
        if(ANVILCRAFT_LOADED){
            RECIPE_TYPES_NORMAL.add("anvilcraft:jewel_crafting");
        }
        if(AE2_LOADED){
            RECIPE_TYPES_NORMAL.add("ae2:inscriber");
            RECIPE_TYPES_NORMAL.add("ae2:charger");
            if(ModUtils.isModLoaded("extendedae")){
                RECIPE_TYPES_GLODIUM.add("extendedae:circuit_cutter");
                RECIPE_TYPES_GLODIUMS.add("extendedae:crystal_assembler");
            }
            if(ModUtils.isModLoaded("advanced_ae")){
                RECIPE_TYPES_GLODIUMS.add("advanced_ae:reaction");
            }
        }
        if(AETHER_LOADED){
            RECIPE_TYPES_NORMAL.add("aether:enchanting");
            RECIPE_TYPES_NORMAL.add("aether:freezing");
            if(ModUtils.isModLoaded("deep_aether")){
                RECIPE_TYPES_NORMAL.add("deep_aether:combining");
            }
        }
        if(KALEIDOSCOPE_LOADED){
            RECIPE_TYPES_NORMAL.add("kaleidoscope_cookery:chopping_board");
            RECIPE_TYPES_NORMAL.add("kaleidoscope_cookery:millstone");
            RECIPE_TYPES_NORMAL.add("kaleidoscope_cookery:steamer");

            if(ModUtils.isModLoaded("kaleidoscope_chinesefood")){
                RECIPE_TYPES_NORMAL.add("kaleidoscope_chinesefood:pickle_jar");
            }
        }
        if(GOETY_LOADED){
            RECIPE_TYPES_NORMAL.add("goety:brazier");
            RECIPE_TYPES_WITH_CONTAINER.add("goety:cauldron");
        }
        if(ModUtils.isModLoaded("goetydelight")){
            RECIPE_TYPES_WITH_CONTAINER.add("goetydelight:workstation_cooking");
        }
        if(CONFLUENCE_LOADED){
            RECIPE_TYPES_NORMAL.add("confluence:heavy_work_bench");
            RECIPE_TYPES_NORMAL.add("confluence:fletching_table");
            RECIPE_TYPES_NORMAL.add("confluence:altar");
            RECIPE_TYPES_NORMAL.add("confluence:hellforge");
            RECIPE_TYPES_NORMAL.add("confluence:loom");
            RECIPE_TYPES_NORMAL.add("confluence:sky_mill");
            RECIPE_TYPES_NORMAL.add("confluence:solidifier");
            RECIPE_TYPES_NORMAL.add("confluence:crystal_ball");
            RECIPE_TYPES_NORMAL.add("confluence:hardmode_anvil");
            RECIPE_TYPES_NORMAL.add("confluence:hardmode_forge");
            RECIPE_TYPES_NORMAL.add("terra_furniture:glass_kiln");
            RECIPE_TYPES_WITH_CONTAINER.add("confluence:alchemy_table");
            RECIPE_TYPES_WITH_CONTAINER.add("confluence:cooking_pot");
        }
        if(ModUtils.isModLoaded("twilightforest")){
            RECIPE_TYPES_NORMAL.add("twilightforest:drying");
        }
        if(ModUtils.isModLoaded("create")){
            RECIPE_TYPES_NORMAL.add("create:pressing");
            RECIPE_TYPES_NORMAL.add("create:mechanical_crafting");
            RECIPE_TYPES_NORMAL.add("create:sandpaper_polishing");
            RECIPE_TYPES_NORMAL.add("create:mixing");
            RECIPE_TYPES_NORMAL.add("create:filling");
            RECIPE_TYPES_NORMAL.add("create:compacting");

            RECIPE_TYPES_WITH_FLUIDS.add("create:mixing");
            RECIPE_TYPES_WITH_FLUIDS.add("create:filling");
            RECIPE_TYPES_WITH_FLUIDS.add("create:compacting");
        }
        if(ModUtils.isModLoaded("ars_nouveau")){
            RECIPE_TYPES_NORMAL.add("ars_nouveau:enchanting_apparatus");
            RECIPE_TYPES_NORMAL.add("ars_nouveau:glyph");
        }
        if(ModUtils.isModLoaded("cobblemon")){
            RECIPE_TYPES_NORMAL.add("cobblemon:cooking_pot");
            RECIPE_TYPES_NORMAL.add("cobblemon:cooking_pot_shapeless");
            RECIPE_TYPES_BREWING_LIKE.add("cobblemon:brewing_stand");
        }
        if(ModUtils.isModLoaded("terra_curio")){
            RECIPE_TYPES_NORMAL.add("terra_curio:workshop");
        }
        if(ModUtils.isModLoaded("farmers_spell")){
            RECIPE_TYPES_WITH_CONTAINER.add("farmers_spell:alchemist_cooking");
        }
        if(ModUtils.isModLoaded("avaritia")){
            RECIPE_TYPES_NORMAL.add("avaritia:crafting_table_recipe");
            RECIPE_TYPES_NORMAL.add("avaritia:extreme_smithing_recipe");
        }
        if(ModUtils.isModLoaded("graveyard")){
            RECIPE_TYPES_NORMAL.add("graveyard:ossuary_carving");
        }
    }

    public static void clearCache() {
        RECIPE_OUTPUT_CACHE.clear();
        RECIPE_IGNORED_CACHE.clear();
        RECIPE_MAP.clear();
        RECIPE_TYPE_VALIDITY_CACHE.clear();
        INFO_CACHE.clear();
        METHOD_CACHE.clear();
        FIELD_CACHE.clear();
        indexed = false;
    }

    public static boolean isPrecomputing() {
        return precomputing;
    }

    @Nullable
    public static Thread getPrecomputingThread() {
        return precomputingThread;
    }

    public static boolean areRecipesLoaded(@Nullable Level level) {
        if (level == null) {
            return false;
        }
        return level.getRecipeManager().getRecipeIds().findAny().isPresent();
    }

    /**
     * Scans every loaded recipe and caches valid ones per output item;
     * runs once per world start or recipe reload.
     *
     * @param level world whose recipe manager is scanned
     */
    public static synchronized void precomputeRecipes(@Nullable Level level) {
        if(!Elemenics.started) return;

        if (indexed) {
            return;
        }

        if (level == null) {
            LOGGER.warn("Cannot precompute recipes: level is null");
            return;
        }

        if (precomputing) {
            LOGGER.warn("Recipe precomputation is already in progress, duplicate call skipped");
            return;
        }

        if (!areRecipesLoaded(level)) {
            LOGGER.warn("Cannot precompute recipes: the recipe manager is empty, recipes have not been loaded yet");
            return;
        }

        long startTime = System.currentTimeMillis();
        precomputing = true;
        precomputingThread = Thread.currentThread();

        try {
            RecipeManager recipeManager = level.getRecipeManager();

            RECIPE_MAP.clear();
            RECIPE_OUTPUT_CACHE.clear();
            RECIPE_IGNORED_CACHE.clear();
            RECIPE_TYPE_VALIDITY_CACHE.clear();
            INFO_CACHE.clear();
            indexed = false;

            for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
                ResourceLocation recipeId = holder.id();
                Recipe<?> recipe = holder.value();
                ItemStack result = getRecipeResultItem(recipe, level.registryAccess());

                if (result == null || result.isEmpty()) {
                    continue;
                }
                Item resultItem = result.getItem();

                if (result.is(ModTags.POTIONLIKE)) {
                    RECIPE_IGNORED_CACHE.add(recipeId);
                    continue;
                }

                if (isValidRecipeType(recipe)) {
                    RECIPE_MAP.computeIfAbsent(resultItem, k -> new ArrayList<>()).add(new RecipeEntry(holder, recipe, result));
                    RECIPE_OUTPUT_CACHE.put(recipeId, resultItem);
                    continue;
                }

                RECIPE_IGNORED_CACHE.add(recipeId);
            }

            indexed = true;

            TRecipeHelper.ensureHandled();
            BaseResolver.logRecursionSummary();
            LOGGER.info("RecipeHelper indexed {} recipes in {} ms", RECIPE_OUTPUT_CACHE.size(), System.currentTimeMillis() - startTime);
        } finally {
            precomputing = false;
            precomputingThread = null;
        }
    }

    public static void warmUpConstituents(@Nullable Level level) {
        if (level == null) return;

        long startTime = System.currentTimeMillis();
        int resolved = 0;
        List<Item> pending = new ArrayList<>(RECIPE_MAP.keySet());

        for (int pass = 0; pass < 2; pass++) {
            List<Item> next = new ArrayList<>();
            for (Item item : pending) {
                if (BaseResolver.hasCache(item)) continue;

                BaseResolver.getConstituents(item, level);
                if (BaseResolver.hasCache(item)) {
                    resolved++;
                } else {
                    next.add(item);
                }
            }
            pending = next;
            if (pending.isEmpty()) {
                break;
            }
        }

        if (pending.isEmpty()) {
            LOGGER.info("RecipeHelper warmed up constituents for {} items in {} ms", resolved, System.currentTimeMillis() - startTime);
        } else {
            List<String> names = new ArrayList<>();
            for (Item item : pending) {
                names.add(item.getDescription().getString());
            }
            LOGGER.info("RecipeHelper warmed up constituents for {} items in {} ms, {} unresolved: {}", resolved, System.currentTimeMillis() - startTime, pending.size(), names);
        }
    }

    /**
     * Normalizes ingredient items whose NBT variety would skew values:
     * enchanted books -> book
     */
    private static ItemStack replacedStack(RecipeType<?> type, ItemStack stack) {
        Item item = stack.getItem();

        if(AE2_LOADED){
            String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
            if(type.toString().equals("ae2:inscriber") && (itemId.equals("ae2:calculation_processor_press")
                    || itemId.equals("ae2:engineering_processor_press") || itemId.equals("ae2:logic_processor_press")
                    || itemId.equals("ae2:silicon_press"))){
                return new ItemStack(ModItems.NULLVOID.asItem(), stack.getCount());
            }
        }

        if(IRONS_SPELLBOOKS_LOADED){
            String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
            if(itemId.equals("irons_spellbooks:scroll")){
                return new ItemStack(Items.PAPER, stack.getCount());
            }
        }

        if(GOETY_LOADED){
            String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
            if(itemId.equals("goety:totem_of_souls") || itemId.equals("goety:totem_of_roots")){
                return new ItemStack(ModItems.NULLVOID.asItem(), stack.getCount());
            }

            if(itemId.equals("goety:brew") || itemId.equals("goety:lingering_brew") || itemId.equals("goety:splash_brew") || itemId.equals("goety:gas_brew")){
                return new ItemStack(ModItems.NULLVOID.asItem(), stack.getCount());
            }
        }

        return stack;
    }

    /**
     * Tries vanilla getIngredients(), then falls back to reflection
     */
    private static List<Ingredient> getRecipeIngredients(Recipe<?> recipe) {
        try {
            NonNullList<Ingredient> ingredients = recipe.getIngredients();
            //noinspection ConstantConditions
            if (ingredients != null && !ingredients.isEmpty()) {
                return ingredients;
            }
        } catch (Exception ignored) {}

        Optional<List<?>> fromMethod = tryInvokeMethods(recipe,
                obj -> obj instanceof List<?> list && !list.isEmpty() ? Optional.of(list) : Optional.empty(),
                "getInputs");
        if (fromMethod.isPresent()) {
            List<Ingredient> ingredients = new ArrayList<>();
            for (Object obj : fromMethod.get()) {
                if (obj instanceof Ingredient ing) {
                    ingredients.add(ing);
                }
            }
            if (!ingredients.isEmpty()) {
                return ingredients;
            }
        }

        Optional<List<?>> fromField = tryGetFields(recipe,
                obj -> obj instanceof List<?> list && !list.isEmpty() ? Optional.of(list) : Optional.empty(),
                "ingredients");
        if (fromField.isPresent()) {
            List<Ingredient> ingredients = new ArrayList<>();
            for (Object obj : fromField.get()) {
                if (obj instanceof Ingredient ing) {
                    ingredients.add(ing);
                }
            }
            if (!ingredients.isEmpty()) {
                return ingredients;
            }
        }

        return Collections.emptyList();
    }

    private static @NotNull Optional<List<FluidStack>> convertToList(Object obj) {
        List<FluidStack> stacks = convertToFluidStacks(obj);
        return (stacks != null && !stacks.isEmpty()) ? Optional.of(stacks) : Optional.empty();
    }

    /**
     * Extracts fluid inputs via reflection on common mod getter names and fields.
     */
    private static @NotNull List<FluidStack> getFluidStacks(Recipe<?> recipe) {
        if (recipe == null) return Collections.emptyList();
        Optional<List<FluidStack>> fromMethod = tryInvokeMethods(recipe,
                RecipeHelper::convertToList,
                "getFluidIngredients", "getInputFluids", "getFluids",
                "getRequiredFluid", "getInputFluid", "getFluidIngredient", "getFluid");
        if (fromMethod.isPresent()) return fromMethod.get();
        Optional<List<FluidStack>> fromField = tryGetFields(recipe,
                RecipeHelper::convertToList,
                "fluidIngredients", "inputFluids", "inputFluid", "fluidIngredient",
                "fluidStack", "inputFluidStack", "fluid", "fluids");
        return fromField.orElse(Collections.emptyList());
    }

    /**
     * Tries vanilla getResultItem(), then reflected getters/fields for mod recipes.
     */
    private static ItemStack getRecipeResultItem(Recipe<?> recipe, @Nullable HolderLookup.Provider registryAccess) {
        if (registryAccess == null) return ItemStack.EMPTY;

        try {
            ItemStack result = recipe.getResultItem(registryAccess);
            //noinspection ConstantConditions
            if (result != null && !result.isEmpty()) return result;
        } catch (Exception ignored) {}

        Optional<ItemStack> fromMethod = tryInvokeMethods(recipe,
                RecipeHelper::tryExtractItemStack,
                "getResultItem", "getOutput", "getResult");
        if (fromMethod.isPresent()) return fromMethod.get();

        Optional<ItemStack> fromField = tryGetFields(recipe,
                RecipeHelper::tryExtractItemStack,
                "output", "result");
        return fromField.orElse(ItemStack.EMPTY);
    }

    /**
     * Resolves the container item composing the output for certain recipe types, via reflection.
     */
    private static ItemStack getRecipeContainer(Recipe<?> recipe) {
        Optional<ItemStack> fromMethod = tryInvokeMethods(recipe,
                RecipeHelper::tryExtractItemStack,
                "getOutputContainer", "getContainerOverride", "getBase", "getTakeWith");
        if (fromMethod.isPresent()) return fromMethod.get();

        Optional<ItemStack> fromField = tryGetFields(recipe,
                RecipeHelper::tryExtractItemStack,
                "container", "outputContainer", "containerItem", "base", "takeWith");
        return fromField.orElse(ItemStack.EMPTY);
    }

    /**
     * Serves cached recipes for an item; falls back to a full manager scan when uninitialized.
     */
    private static List<RecipeInfo> getRecipesForItem(Item targetItem, @Nullable Level level) {
        if (indexed) {
            if (level == null) {
                return Collections.emptyList();
            }

            List<RecipeEntry> entries = RECIPE_MAP.get(targetItem);
            if (entries == null || entries.isEmpty()) {
                return Collections.emptyList();
            }

            List<RecipeInfo> infos = new ArrayList<>(entries.size());
            for (RecipeEntry entry : entries) {
                RecipeInfo info = INFO_CACHE.get(entry.holder().id());
                if (info == null) {
                    info = getInfo(entry.holder(), entry.recipe(), level, entry.result());
                    if (!info.isTransient) {
                        INFO_CACHE.put(entry.holder().id(), info);
                    }
                }
                infos.add(info);
            }
            return infos;
        }
        if(level == null){
            return Collections.emptyList();
        }

        List<RecipeInfo> recipes = new ArrayList<>();
        RecipeManager recipeManager = level.getRecipeManager();
        for (RecipeHolder<?> recipeHolder : recipeManager.getRecipes()) {
            ResourceLocation recipeId = recipeHolder.id();
            Item cachedOutput = RECIPE_OUTPUT_CACHE.get(recipeId);
            if (cachedOutput != null && cachedOutput != targetItem) continue;

            Recipe<?> recipe = recipeHolder.value();
            ItemStack result = getRecipeResultItem(recipe, level.registryAccess());
            if(result == null) continue;
            if(result.isEmpty()) continue;

            Item resultItem = result.getItem();
            RECIPE_OUTPUT_CACHE.put(recipeId, resultItem);
            if (resultItem != targetItem) continue;
            if(RECIPE_IGNORED_CACHE.contains(recipeId)) continue;

            if (!isValidRecipeType(recipe)) {
                RECIPE_IGNORED_CACHE.add(recipeId);
                continue;
            }
            recipes.add(getInfo(recipeHolder, recipe, level, result));
        }
        return recipes;
    }

    /**
     * Picks the representative recipe for an item; null when none is usable.
     *
     * @return the cheapest valid RecipeInfo, or null
     */
    private static RecipeInfo getBestRecipeForItem(Item targetItem, @Nullable Level level) {
        if(BaseResolver.isUnanalysableStrictly(targetItem)){
            return null;
        }

        Integer depth = BEST_RECIPE_DEPTH.get();
        BEST_RECIPE_DEPTH.set(depth + 1);
        if (depth == 0) {
            TRANSIENT_FAILURE.set(false);
        }

        try {
            List<RecipeInfo> recipes = getRecipesForItem(targetItem, level);
            if (recipes.isEmpty()) {
                LOGGER.info("Fail to calculate: recipes of " + targetItem.getDescription().getString() + " not found");
                return null;
            }
            RecipeInfo bestRecipe = null;
            long bestSum = Long.MAX_VALUE;
            int bestAmount = Integer.MAX_VALUE;
            for (RecipeInfo current : recipes) {
                if (current.isComplex) {
                    continue;
                }
                if (hasInProgressIngredients(current)) {
                    TRANSIENT_FAILURE.set(true);
                    continue;
                }
                if (current.isTransient) {
                    TRANSIENT_FAILURE.set(true);
                    continue;
                }
                if (current.hasUnanalysable) {
                    continue;
                }
                Constituents constituents = current.getConstituents();
                long currentSum = constituents.getSum();
                if (currentSum <= 0 || currentSum == Long.MAX_VALUE) {
                    continue;
                }
                if (currentSum < bestSum || (currentSum == bestSum && current.amount < bestAmount)) {
                    bestRecipe = current;
                    bestSum = currentSum;
                    bestAmount = current.amount;
                }
            }
            return bestRecipe;
        } finally {
            BEST_RECIPE_DEPTH.set(depth);
        }
    }

    private static boolean hasInProgressIngredients(RecipeInfo info) {
        for (ItemStack stack : info.ingredients) {
            if (stack != null && !stack.isEmpty() && BaseResolver.isCalculating(stack.getItem())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isTransientFailure() {
        return TRANSIENT_FAILURE.get();
    }

    /**
     * Picks the candidate with the smallest mapped constituents as the representative fluid.
     */
    private static List<FluidStack> getBestFluid(@Nullable List<FluidStack> candidates) {
        if (candidates == null || candidates.isEmpty()) return Collections.emptyList();
        FluidStack best = null;
        long bestSum = Long.MAX_VALUE;

        for (FluidStack candidate : candidates) {
            if (candidate == null || candidate.isEmpty()) continue;
            Constituents mapped = FluidResolver.getMappedConstituents(candidate.getFluid());
            if (mapped == null || mapped.isUnanalysable()) continue;
            long sum = mapped.getSum();
            if (sum < bestSum) {
                bestSum = sum;
                best = candidate;
            }
        }

        if (best != null) return Collections.singletonList(best);

        for (FluidStack candidate : candidates) {
            if (candidate != null && !candidate.isEmpty()) {
                return Collections.singletonList(candidate);
            }
        }

        return Collections.emptyList();
    }

    /**
     * Entry point used by BaseResolver: constituents of the representative recipe.
     */
    public static Constituents getRecipeConstituents(Item item, @Nullable Level level) {
        RecipeInfo recipeInfo = getBestRecipeForItem(item, level);
        if(recipeInfo == null) return null;
        return recipeInfo.getConstituents();
    }

    /**
     * Whitelist gate: vanilla types plus mod recipe types handled by the is* checks.
     */
    private static boolean isValidRecipeType(Recipe<?> recipe) {
        if (recipe instanceof SmithingTransformRecipe) {
            return true;
        }

        RecipeType<?> type = recipe.getType();
        Boolean cached = RECIPE_TYPE_VALIDITY_CACHE.get(type);
        if (cached != null) {
            return cached;
        }

        boolean valid = type == RecipeType.CRAFTING ||
                type == RecipeType.SMELTING ||
                type == RecipeType.SMOKING ||
                type == RecipeType.STONECUTTING ||
                type == ModRecipes.MINERALIZING.get() ||
                isNormalModRecipe(recipe) ||
                isRecipeWithContainer(recipe) ||
                isCuttingBoardRecipe(recipe) ||
                isMultipleToOneSmithingRecipe(recipe) ||
                isBrewingLikeRecipe(recipe) ||
                isWeaponFusionRecipe(recipe) ||
                isGlodiumRecipe(recipe) ||
                isGlodiumsRecipe(recipe) ||
                isKaleidoscopeCookeryPotRecipe(recipe) ||
                isRitualRecipe(recipe);

        RECIPE_TYPE_VALIDITY_CACHE.put(type, valid);
        return valid;
    }

    /**
     * Dispatches to the matching handler to fill a RecipeInfo with ingredients and flags.
     */
    private static RecipeInfo getInfo(RecipeHolder<?> holder, Recipe<?> recipe, @Nullable Level level, ItemStack result) {
        RecipeInfo info = new RecipeInfo();
        if(level == null) return info;

        Integer depth = IN_PROGRESS_DEPTH.get();
        IN_PROGRESS_DEPTH.set(depth + 1);

        if (depth == 0) {
            IN_PROGRESS_SEEN.set(false);
        }

        try {
            info.recipeId = holder.id();
            info.type = recipe.getType();
            info.ingredients = new ArrayList<>();
            info.result = result;
            info.resultAmount = info.result.getCount();
            info.amount = 0;

            if (isRecipeWithContainer(recipe)) {
                handleRecipeWithContainer(recipe, info);
            } else if (isCuttingBoardRecipe(recipe)) {
                handleCuttingBoardRecipe(recipe, info);
            } else if (recipe.getType() == RecipeType.SMITHING) {
                handleSmithingRecipe(recipe, info);
            } else if (isMultipleToOneSmithingRecipe(recipe)) {
                handleMultipleToOneSmithingRecipe(recipe, info);
            } else if (isBrewingLikeRecipe(recipe)){
                handleBrewingStandRecipe(recipe, info);
            } else if (isWeaponFusionRecipe(recipe)) {
                handleWeaponFusionRecipe(recipe, info);
            } else if(isGlodiumRecipe(recipe)){
                handleGlodiumRecipe(recipe, info);
            } else if(isGlodiumsRecipe(recipe)){
                handleGlodiumsRecipe(recipe, info);
            } else if(isKaleidoscopeCookeryPotRecipe(recipe)){
                handleKaleidoscopeCookeryPotRecipe(recipe, info);
            } else if (isRitualRecipe(recipe)) {
                handleRitualRecipe(recipe, info);
            } else {
                List<Ingredient> ingredients = getRecipeIngredients(recipe);
                for (Ingredient ingredient : ingredients) {
                    if (ingredient != Ingredient.EMPTY) {
                        ItemStack[] matchingItems = ingredient.getItems();
                        if (matchingItems.length > 0) {
                            ItemStack bestItemStack = findBestItemStack(recipe.getType(), matchingItems);
                            if(bestItemStack == null || bestItemStack.isEmpty()){
                                info.hasUnanalysable = true;
                            }else {
                                info.ingredients.add(bestItemStack);
                                info.amount += bestItemStack.getCount();
                            }
                        }
                    }
                }
            }
            if (isDelightoFlightSpinningRecipe(recipe)) {
                info.ingredients.add(new ItemStack(Items.STICK));
                info.amount += 1;
            }
            if (isRecipeWithFluids(recipe)) {
                addFluidConstituents(recipe, info);
            }
            if (info.hasUnanalysable && IN_PROGRESS_SEEN.get()) {
                info.hasUnanalysable = false;
                info.isTransient = true;
            }
            return info;
        } finally {
            IN_PROGRESS_DEPTH.set(depth);
        }
    }

    private static ItemStack findBestItemStack(RecipeType<?> type, ItemStack[] matchingItems) {
        if (matchingItems.length == 1) {
            ItemStack replacedStack = replacedStack(type, matchingItems[0]);
            if (BaseResolver.isCalculating(replacedStack.getItem())) {
                IN_PROGRESS_SEEN.set(true);
                return ItemStack.EMPTY;
            }
            return replacedStack;
        }

        ItemStack bestItemStack = ItemStack.EMPTY;
        long minSum = Long.MAX_VALUE;
        for (ItemStack matchingItem : matchingItems) {
            ItemStack replacedStack = replacedStack(type, matchingItem);
            if (BaseResolver.isCalculating(replacedStack.getItem())) {
                IN_PROGRESS_SEEN.set(true);
                continue;
            }
            if (BaseResolver.isUnanalysable(replacedStack.getItem())) {
                continue;
            }
            long currentSum = getConstituentsSum(replacedStack);
            if (currentSum < minSum) {
                minSum = currentSum;
                bestItemStack = replacedStack;
            }
        }
        return bestItemStack;
    }

    private static long getConstituentsSum(ItemStack stack) {
        Constituents constituents = BaseResolver.getConstituents(stack);
        return constituents != null ? constituents.getSum() : Long.MAX_VALUE;
    }

    private static void handleSmithingRecipe(Recipe<?> recipe, RecipeInfo info) {
        RecipeType<?> type = recipe.getType();

        Optional<Ingredient> templateOpt = tryGetFields(recipe,
                obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(), "template");
        Optional<Ingredient> baseOpt = tryGetFields(recipe,
                obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(), "base");
        Optional<Ingredient> additionOpt = tryGetFields(recipe,
                obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(), "addition");

        if (baseOpt.isEmpty() || additionOpt.isEmpty()) {
            info.hasUnanalysable = true;
            return;
        }

        List<Ingredient> validIngredients = new ArrayList<>();
        templateOpt.ifPresent(validIngredients::add);
        validIngredients.add(baseOpt.get());
        validIngredients.add(additionOpt.get());

        for (Ingredient ingredient : validIngredients) {
            ItemStack best = extractBestFromIngredient(ingredient, type);
            if (best.isEmpty()) {
                info.hasUnanalysable = true;
                return;
            }
            info.ingredients.add(best);
            info.amount += best.getCount();
        }
    }

    private static boolean isNormalModRecipe(Recipe<?> recipe) {
        ResourceLocation id = getRecipeTypeId(recipe);
        return id != null && RECIPE_TYPES_NORMAL.contains(id.toString());
    }

    private static boolean isDelightoFlightSpinningRecipe(Recipe<?> recipe) {
        if (!DELIGHTO_FLIGHT_LOADED) {
            return false;
        }
        try {
            return recipe.getType().toString().equals("delighto_flight:spinning");
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isRecipeWithContainer(Recipe<?> recipe) {
        ResourceLocation id = getRecipeTypeId(recipe);
        return id != null && RECIPE_TYPES_WITH_CONTAINER.contains(id.toString());
    }

    private static boolean isRecipeWithFluids(Recipe<?> recipe) {
        ResourceLocation id = getRecipeTypeId(recipe);
        return id != null && RECIPE_TYPES_WITH_FLUIDS.contains(id.toString());
    }

    private static boolean isBrewingLikeRecipe(Recipe<?> recipe) {
        ResourceLocation id = getRecipeTypeId(recipe);
        return id != null && RECIPE_TYPES_BREWING_LIKE.contains(id.toString());
    }

    private static boolean isGlodiumRecipe(Recipe<?> recipe) {
        ResourceLocation id = getRecipeTypeId(recipe);
        return id != null && RECIPE_TYPES_GLODIUM.contains(id.toString());
    }

    private static boolean isGlodiumsRecipe(Recipe<?> recipe) {
        ResourceLocation id = getRecipeTypeId(recipe);
        return id != null && RECIPE_TYPES_GLODIUMS.contains(id.toString());
    }

    private static boolean isCuttingBoardRecipe(Recipe<?> recipe) {
        if(!FARMERS_DELIGHT_LOADED){
          return false;
        }
        try {
            RecipeType<?> type = recipe.getType();
            return type.toString().equals("farmersdelight:cutting");
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isMultipleToOneSmithingRecipe(Recipe<?> recipe) {
        if(!ANVILCRAFT_LOADED){
            return false;
        }
        try {
            RecipeType<?> type = recipe.getType();
            return type.toString().contains("anvilcraft:multiple_to_one_smithing") || type.toString().contains("anvilcraft:two_to_one_smithing") ||
                    type.toString().contains("anvilcraft:four_to_one_smithing") || type.toString().contains("anvilcraft:eight_to_one_smithing");
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isWeaponFusionRecipe(Recipe<?> recipe) {
        if(!CATACLYSM_LOADED){
            return false;
        }
        try {
            RecipeType<?> type = recipe.getType();
            return type.toString().equals("cataclysm:weapon_fusion");
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isFreezingRecipe(RecipeType<?> type) {
        if(!AETHER_LOADED){
            return false;
        }
        try {
            return type.toString().equals("aether:freezing");
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isAetherEnchantingRecipe(RecipeType<?> type) {
        if(!AETHER_LOADED){
            return false;
        }
        try {
            return type.toString().equals("aether:enchanting");
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isKaleidoscopeCookeryPotRecipe(Recipe<?> recipe) {
        if(!KALEIDOSCOPE_LOADED) return false;
        try {
            RecipeType<?> type = recipe.getType();
            return type.toString().equals("kaleidoscope_cookery:pot") || type.toString().equals("kaleidoscope_cookery:stockpot");
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isRitualRecipe(Recipe<?> recipe) {
        if (!GOETY_LOADED) {
            return false;
        }
        try {
            ResourceLocation id = getRecipeTypeId(recipe);
            return id != null && id.toString().equals("goety:ritual");
        } catch (Exception e) {
            return false;
        }
    }

    @Nullable
    private static ResourceLocation getRecipeTypeId(Recipe<?> recipe) {
        try {
            ResourceLocation typeKey = BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
            if (typeKey != null) return typeKey;
        } catch (Exception ignored) {}

        try {
            ResourceLocation serializerKey = BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.getSerializer());
            if (serializerKey != null) return serializerKey;
        } catch (Exception ignored) {}

        try {
            ResourceLocation parsed = ResourceLocation.tryParse(recipe.getType().toString());
            if (parsed != null) return parsed;
        } catch (Exception ignored) {}

        return null;
    }

    /**
     * Stores the output container for later addition, otherwise identical to the generic handler.
     */
    private static void handleRecipeWithContainer(Recipe<?> recipe, RecipeInfo info) {
        List<Ingredient> ingredients = getRecipeIngredients(recipe);
        if (ingredients.isEmpty()) {
            info.hasUnanalysable = true;
            return;
        }

        for (Ingredient ingredient : ingredients) {
            if (ingredient != Ingredient.EMPTY) {
                ItemStack[] matchingItems = ingredient.getItems();
                if (matchingItems.length > 0) {
                    ItemStack bestItemStack = findBestItemStack(recipe.getType(), matchingItems);
                    if(bestItemStack == null || bestItemStack.isEmpty()){
                        info.hasUnanalysable = true;
                    }else {
                        info.ingredients.add(bestItemStack);
                        info.amount += bestItemStack.getCount();
                    }
                }
            }
        }

        ItemStack container = getRecipeContainer(recipe);
        if (!container.isEmpty()) {
            info.container = container;
        }
    }

    /**
     * Only a single 100%-chance result is accepted; anything else marks the recipe complex.
     */
    private static void handleCuttingBoardRecipe(Recipe<?> recipe, RecipeInfo info) {
        Optional<List<?>> rollableResultsOpt = tryInvokeMethods(recipe,
                obj -> obj instanceof List<?> list ? Optional.of(list) : Optional.empty(),
                "getRollableResults");

        if (rollableResultsOpt.isEmpty()) {
            info.isComplex = true;
            return;
        }

        List<?> resultsList = rollableResultsOpt.get();
        if (resultsList.size() != 1) {
            info.isComplex = true;
            return;
        }

        Object chanceResult = resultsList.getFirst();
        Optional<ItemStack> stackOpt = tryInvokeMethods(chanceResult,
                obj -> obj instanceof ItemStack stack && !stack.isEmpty() ? Optional.of(stack) : Optional.empty(),
                "stack", "getStack");

        if (stackOpt.isEmpty()) {
            info.isComplex = true;
            return;
        }

        Optional<Float> chanceOpt = tryInvokeMethods(chanceResult,
                obj -> obj instanceof Float f ? Optional.of(f) : Optional.empty(),
                "chance", "getChance");

        if (chanceOpt.isEmpty() || chanceOpt.get() < 1.0f) {
            info.isComplex = true;
            return;
        }

        info.result = stackOpt.get().copy();
        info.resultAmount = info.result.getCount();

        Optional<Ingredient> inputOpt = tryInvokeMethods(recipe,
                obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(),
                "getInput");
        if (inputOpt.isPresent()) {
            ItemStack best = extractBestFromIngredient(inputOpt.get(), recipe.getType());
            if (!best.isEmpty()) {
                info.ingredients.add(best);
                info.amount += best.getCount();
            } else {
                info.hasUnanalysable = true;
            }
        } else {
            Optional<List<?>> ingredientsList = tryInvokeMethods(recipe,
                    obj -> obj instanceof List<?> list && !list.isEmpty() ? Optional.of(list) : Optional.empty(),
                    "getIngredients");
            if (ingredientsList.isPresent()) {
                for (Object obj : ingredientsList.get()) {
                    if (obj instanceof Ingredient ing && ing != Ingredient.EMPTY) {
                        ItemStack best = extractBestFromIngredient(ing, recipe.getType());
                        if (!best.isEmpty()) {
                            info.ingredients.add(best);
                            info.amount += best.getCount();
                        } else {
                            info.hasUnanalysable = true;
                        }
                    } else {
                        info.hasUnanalysable = true;
                    }
                }
            } else {
                info.hasUnanalysable = true;
            }
        }
    }

    private static void handleMultipleToOneSmithingRecipe(Recipe<?> recipe, RecipeInfo info) {
        RecipeType<?> type = recipe.getType();

        Optional<Object> materialPredicate = tryGetFields(recipe, obj -> obj != null ? Optional.of(obj) : Optional.empty(), "material");
        Optional<List<?>> inputsList = tryGetFields(recipe, obj -> obj instanceof List<?> list ? Optional.of(list) : Optional.empty(), "inputs");

        if (materialPredicate.isEmpty() || inputsList.isEmpty()) {
            info.hasUnanalysable = true;
            return;
        }

        java.util.function.Function<Object, List<ItemStack>> extractStacks = predicate -> {
            List<ItemStack> stacks = new ArrayList<>();
            try {
                Optional<Set<?>> itemsSet = tryInvokeMethods(predicate,
                        obj -> obj instanceof Set<?> set && !set.isEmpty() ? Optional.of(set) : Optional.empty(),
                        "items");
                if (itemsSet.isPresent()) {
                    for (Object itemObj : itemsSet.get()) {
                        if (itemObj instanceof Item item) {
                            stacks.add(new ItemStack(item));
                        }
                    }
                } else {
                    Optional<ItemStack[]> matchingStacks = tryInvokeMethods(predicate,
                            obj -> obj instanceof ItemStack[] arr && arr.length > 0 ? Optional.of(arr) : Optional.empty(),
                            "getMatchingStacks", "getItems");
                    matchingStacks.ifPresent(itemStacks -> stacks.addAll(Arrays.asList(itemStacks)));
                }
            } catch (Exception ignored) {}
            return stacks;
        };

        List<ItemStack> materialCandidates = extractStacks.apply(materialPredicate.get());
        if (materialCandidates.isEmpty()) {
            info.hasUnanalysable = true;
            return;
        }
        ItemStack bestMaterial = findBestItemStack(type, materialCandidates.toArray(new ItemStack[0]));
        if (bestMaterial.isEmpty()) {
            info.hasUnanalysable = true;
            return;
        }
        info.ingredients.add(bestMaterial);
        info.amount += bestMaterial.getCount();

        List<?> inputs = inputsList.get();
        for (Object inputPredicate : inputs) {
            List<ItemStack> inputCandidates = extractStacks.apply(inputPredicate);
            if (inputCandidates.isEmpty()) {
                info.hasUnanalysable = true;
                return;
            }
            ItemStack bestInput = findBestItemStack(type, inputCandidates.toArray(new ItemStack[0]));
            if (bestInput.isEmpty()) {
                info.hasUnanalysable = true;
                return;
            }
            info.ingredients.add(bestInput);
            info.amount += bestInput.getCount();
        }
    }

    private static void handleBrewingStandRecipe(Recipe<?> recipe, RecipeInfo info) {
        RecipeType<?> type = recipe.getType();
        info.isBrewingStandRecipe = true;

        Optional<Ingredient> inputOpt = tryInvokeMethods(recipe,
                obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(),
                "getInput");
        Optional<Ingredient> bottleOpt = tryInvokeMethods(recipe,
                obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(),
                "getBottle");

        if (inputOpt.isPresent()) {
            ItemStack best = extractBestFromIngredient(inputOpt.get(), type);
            if (!best.isEmpty()) {
                info.ingredients.add(best);
                info.amount += best.getCount();
            } else {
                info.hasUnanalysable = true;
            }
        }
        if (bottleOpt.isPresent()) {
            ItemStack best = extractBestFromIngredient(bottleOpt.get(), type);
            if (!best.isEmpty()) {
                info.ingredients.add(best);
                info.amount += best.getCount();
            } else {
                info.hasUnanalysable = true;
            }
        }
        if (info.ingredients.isEmpty()) info.hasUnanalysable = true;
    }

    private static void handleWeaponFusionRecipe(Recipe<?> recipe, RecipeInfo info) {
        RecipeType<?> type = recipe.getType();

        Optional<Ingredient> baseOpt = tryInvokeMethods(recipe,
                obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(),
                "getbaseIngredient", "getBaseIngredient");
        Optional<Ingredient> additionOpt = tryInvokeMethods(recipe,
                obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(),
                "getAdditionIngredient");

        if (baseOpt.isEmpty() || additionOpt.isEmpty()) {
            info.hasUnanalysable = true;
            return;
        }

        ItemStack bestBase = extractBestFromIngredient(baseOpt.get(), type);
        ItemStack bestAddition = extractBestFromIngredient(additionOpt.get(), type);
        if (bestBase.isEmpty() || bestAddition.isEmpty()) {
            info.hasUnanalysable = true;
            return;
        }
        info.ingredients.add(bestBase);
        info.amount += bestBase.getCount();
        info.ingredients.add(bestAddition);
        info.amount += bestAddition.getCount();
    }

    /**
     * Converts a glodium-style ingredient stack (getIngredient/getAmount)
     * into a counted ItemStack.
     */
    private static void handleGlodiumRecipe(Recipe<?> recipe, RecipeInfo info) {
        Optional<Object> ingredientStackOpt = tryInvokeMethods(recipe,
                obj -> obj != null ? Optional.of(obj) : Optional.empty(),
                "getInput");
        if (ingredientStackOpt.isEmpty()) {
            info.hasUnanalysable = true;
            return;
        }
        ItemStack extracted = extractFromGlodiumStack(ingredientStackOpt.get(), recipe.getType());
        if (extracted.isEmpty()) {
            info.hasUnanalysable = true;
            return;
        }
        info.ingredients.add(extracted);
        info.amount += extracted.getCount();
    }

    private static void handleGlodiumsRecipe(Recipe<?> recipe, RecipeInfo info) {
        Optional<List<?>> inputsOpt = tryInvokeMethods(recipe,
                obj -> obj instanceof List<?> list ? Optional.of(list) : Optional.empty(),
                "getInputs");
        if (inputsOpt.isEmpty()) {
            info.hasUnanalysable = true;
            return;
        }
        List<?> inputs = inputsOpt.get();
        for (Object stackObj : inputs) {
            if (stackObj == null) continue;
            try {
                Method isEmptyMethod = getMethod(stackObj.getClass(), "isEmpty");
                if (isEmptyMethod != null) {
                    Boolean isEmpty = (Boolean) isEmptyMethod.invoke(stackObj);
                    if (isEmpty != null && isEmpty) continue;
                }
            } catch (Exception ignored) {}

            ItemStack extracted = extractFromGlodiumStack(stackObj, recipe.getType());
            if (extracted.isEmpty()) {
                info.hasUnanalysable = true;
                return;
            }
            info.ingredients.add(extracted);
            info.amount += extracted.getCount();
        }
    }

    private static void handleKaleidoscopeCookeryPotRecipe(Recipe<?> recipe, RecipeInfo info) {
        RecipeType<?> type = recipe.getType();
        List<Ingredient> ingredients = new ArrayList<>(getRecipeIngredients(recipe));
        Optional<Ingredient> carrierOpt = tryInvokeMethods(recipe,
                obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(),
                "carrier", "getCarrier");
        if (carrierOpt.isEmpty()) {
            carrierOpt = tryGetFields(recipe,
                    obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(),
                    "carrier");
        }
        carrierOpt.ifPresent(ingredients::add);
        for (Ingredient ingredient : ingredients) {
            if (ingredient == null || ingredient == Ingredient.EMPTY) continue;
            ItemStack best = extractBestFromIngredient(ingredient, type);
            if (best == null || best.isEmpty()) {
                info.hasUnanalysable = true;
            } else {
                info.ingredients.add(best);
                info.amount += best.getCount();
            }
        }
    }

    private static void handleRitualRecipe(Recipe<?> recipe, RecipeInfo info) {
        RecipeType<?> type = recipe.getType();
        Optional<Ingredient> activationOpt = tryInvokeMethods(recipe,
                obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(),
                "getActivationItem");
        activationOpt.ifPresent(ing -> {
            ItemStack best = extractBestFromIngredient(ing, type);
            if (best == null || best.isEmpty()) {
                info.hasUnanalysable = true;
            } else {
                info.ingredients.add(best);
                info.amount += best.getCount();
            }
        });
        for (Ingredient ingredient : getRecipeIngredients(recipe)) {
            if (ingredient == null || ingredient == Ingredient.EMPTY) {
                continue;
            }
            ItemStack best = extractBestFromIngredient(ingredient, type);
            if (best == null || best.isEmpty()) {
                info.hasUnanalysable = true;
            } else {
                info.ingredients.add(best);
                info.amount += best.getCount();
            }
        }
        if (info.ingredients.isEmpty()) {
            info.hasUnanalysable = true;
        }
    }

    /**
     * Sums fluid contributions, scaling each by amount / 250 mB.
     */
    private static void addFluidConstituents(Recipe<?> recipe, RecipeInfo info) {
        List<FluidStack> fluidStacks = getFluidStacks(recipe);

        for (FluidStack fluidStack : fluidStacks) {
            if (fluidStack == null || fluidStack.isEmpty()) continue;

            long rawUnits = fluidStack.getAmount() / FluidResolver.FLUID_UNIT;
            if (rawUnits <= 0) continue;

            int units = (int) rawUnits;
            Constituents mapped = FluidResolver.getMappedConstituents(fluidStack.getFluid());
            if (mapped == null) continue;

            if (mapped.isUnanalysable()) {
                info.hasUnanalysable = true;
                return;
            }

            if (mapped.getSum() <= 0) continue;

            Constituents scaled = mapped.copy();
            scaled.multiply(units);
            info.additions.add(scaled);
        }
    }

    private record RecipeEntry(RecipeHolder<?> holder, Recipe<?> recipe, ItemStack result) {}

    /**
     * Internal per-recipe analysis result: ingredients, output, flags and precomputed sums.
     */
    public static class RecipeInfo {
        public ResourceLocation recipeId;
        public List<ItemStack> ingredients;
        public ItemStack result;
        public RecipeType<?> type;
        public int resultAmount = 1;
        public int amount = 0;
        public boolean hasUnanalysable = false;
        public boolean isTransient = false;
        public boolean isComplex = false;
        public boolean isBrewingStandRecipe = false;
        public ItemStack container = ItemStack.EMPTY;

        public Constituents additions = new Constituents();

        /**
         * Aggregates ingredient constituents, subtracts crafting remainders,
         * divides by output count, then applies the special-case corrections:
         * smelting/smoking (flumix cleared, or x0.2 + energix for foods),
         * eggshells (terrix removed), aether freezing/enchanting bonuses, and the output container.
         */
        public Constituents getConstituents(){
            Constituents constituents = Constituents.sumConstituents(ingredients);

            for(ItemStack stack : ingredients){
                ItemStack remaining = stack.getCraftingRemainingItem();
                if(!remaining.isEmpty()){
                    constituents.deduct(BaseResolver.getConstituents(remaining));
                }
            }

            if (isBrewingStandRecipe) {
                if (ingredients.size() >= 2) {
                    ItemStack input = ingredients.get(0);
                    ItemStack bottle = ingredients.get(1);

                    Constituents inputConstituents = BaseResolver.getConstituents(input).copy();
                    Constituents bottleConstituents = BaseResolver.getConstituents(bottle).copy();

                    if (inputConstituents.isUnanalysable() || bottleConstituents.isUnanalysable()) {
                        return new Constituents(true);
                    }

                    Constituents total = bottleConstituents.copy();
                    inputConstituents.multiply(1.0 / 3.0);
                    total.add(inputConstituents);

                    return total;
                } else {
                    return new Constituents(true);
                }
            }

            if(result.is(ModTags.C_FOODS) || result.getFoodProperties(null) != null){
                for(ItemStack stack : ingredients) {
                    if(stack.is(ModTags.EGGS_WITH_TERRIX_SHELL)){
                        constituents.deduct(Elemenix.TERRIX, BaseResolver.getConstituents(stack).get(Elemenix.TERRIX));
                    }
                }
            }

            constituents.add(additions);

            constituents.multiply(1.0 / resultAmount);

            if (!container.isEmpty()) {
                constituents.add(BaseResolver.getConstituents(container));
            }

            if(type == RecipeType.SMELTING || type == RecipeType.SMOKING){
                if(result.getFoodProperties(null) == null){
                    constituents.set(Elemenix.FLUMIX, 0);
                }else{
                    constituents.set(Elemenix.FLUMIX, (long)(constituents.get(Elemenix.FLUMIX) * 0.2));
                    constituents.set(Elemenix.ENERGIX, constituents.get(Elemenix.ENERGIX) + Math.min(10, constituents.getSum()));
                }
            }

            if(isFreezingRecipe(type)){
                constituents.set(Elemenix.FLUMIX, constituents.get(Elemenix.FLUMIX) + 10);
            }
            if(isAetherEnchantingRecipe(type)){
                constituents.set(Elemenix.ENERGIX, constituents.get(Elemenix.ENERGIX) + 10);
            }
            return constituents;
        }
    }

    private static final Map<Class<?>, Map<String, Optional<Method>>> METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Map<String, Optional<Field>>> FIELD_CACHE = new ConcurrentHashMap<>();

    @Nullable
    private static Method getMethod(Class<?> clazz, String methodName) {
        if (clazz == null || methodName == null) return null;

        return METHOD_CACHE.computeIfAbsent(clazz, k -> new ConcurrentHashMap<>())
                .computeIfAbsent(methodName, name -> {
                    try {
                        Method method = clazz.getMethod(name);
                        method.setAccessible(true);
                        return Optional.of(method);
                    } catch (NoSuchMethodException e) {
                        return Optional.empty();
                    }
                })
                .orElse(null);
    }

    @Nullable
    private static Field getField(Class<?> clazz, String fieldName) {
        if (clazz == null || fieldName == null) return null;

        return FIELD_CACHE.computeIfAbsent(clazz, k -> new ConcurrentHashMap<>())
                .computeIfAbsent(fieldName, name -> Optional.ofNullable(findFieldRecursive(clazz, name)))
                .orElse(null);
    }

    @Nullable
    private static Field findFieldRecursive(Class<?> clazz, String fieldName) {
        if (clazz == null || fieldName == null) return null;
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            Class<?> superclass = clazz.getSuperclass();
            if (superclass != null && superclass != Object.class) {
                return findFieldRecursive(superclass, fieldName);
            }
            return null;
        }
    }

    private static <T> Optional<T> tryInvokeMethods(Object target, Function<Object, Optional<T>> converter, String... methodNames) {
        if (target == null || methodNames == null) return Optional.empty();
        Class<?> clazz = target.getClass();
        for (String name : methodNames) {
            if (name == null) continue;
            Method method = getMethod(clazz, name);
            if (method == null) continue;
            try {
                Object result = method.invoke(target);
                Optional<T> converted = converter.apply(result);
                if (converted.isPresent()) {
                    return converted;
                }
            } catch (Exception ignored) {}
        }
        return Optional.empty();
    }

    private static <T> Optional<T> tryGetFields(Object target, Function<Object, Optional<T>> converter, String... fieldNames) {
        if (target == null || fieldNames == null) return Optional.empty();
        Class<?> clazz = target.getClass();
        for (String name : fieldNames) {
            if (name == null) continue;
            Field field = getField(clazz, name);
            if (field == null) continue;
            try {
                Object value = field.get(target);
                Optional<T> converted = converter.apply(value);
                if (converted.isPresent()) {
                    return converted;
                }
            } catch (IllegalAccessException ignored) {}
        }
        return Optional.empty();
    }

    private static ItemStack extractItemStackFromObject(Object obj) {
        if (obj instanceof ItemStack stack && !stack.isEmpty()) {
            return stack;
        }
        if (obj instanceof Ingredient ingredient && ingredient != Ingredient.EMPTY) {
            ItemStack[] items = ingredient.getItems();
            if (items.length > 0 && items[0] != null && !items[0].isEmpty()) {
                return items[0].copy();
            }
        }
        return ItemStack.EMPTY;
    }

    private static Optional<ItemStack> tryExtractItemStack(Object obj) {
        ItemStack stack = extractItemStackFromObject(obj);
        return stack.isEmpty() ? Optional.empty() : Optional.of(stack);
    }

    private static ItemStack extractBestFromIngredient(Ingredient ing, RecipeType<?> type) {
        ItemStack[] items = ing.getItems();
        if (items.length == 0) return ItemStack.EMPTY;
        return findBestItemStack(type, items);
    }

    private static ItemStack extractFromGlodiumStack(Object stackObj, RecipeType<?> type) {
        if (stackObj == null) return ItemStack.EMPTY;
        try {
            Optional<Ingredient> ingOpt = tryInvokeMethods(stackObj,
                    obj -> obj instanceof Ingredient ing && ing != Ingredient.EMPTY ? Optional.of(ing) : Optional.empty(),
                    "getIngredient");
            Optional<Integer> amountOpt = tryInvokeMethods(stackObj,
                    obj -> obj instanceof Integer i ? Optional.of(i) : Optional.empty(),
                    "getAmount");
            if (ingOpt.isEmpty() || amountOpt.isEmpty()) return ItemStack.EMPTY;

            Ingredient ing = ingOpt.get();
            int amount = amountOpt.get();
            ItemStack[] items = ing.getItems();
            if (items.length == 0) return ItemStack.EMPTY;

            ItemStack best = findBestItemStack(type, items);
            if (best.isEmpty()) return ItemStack.EMPTY;
            best = best.copy();
            best.setCount(amount);
            return best;
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    @Nullable
    private static List<FluidStack> convertToFluidStacks(Object obj) {
        return convertToFluidStacks(obj, 0);
    }

    /**
     * Converts arbitrary objects (FluidStack, Fluid, Holder, lists, arrays,
     * SizedFluidIngredient, ...) into a flat FluidStack list, recursing up to depth 3.
     */
    @Nullable
    private static List<FluidStack> convertToFluidStacks(Object obj, int depth) {
        if (obj == null) return Collections.emptyList();
        if (depth > 3) return null;
        if (obj instanceof Optional<?> optional) {
            return optional.isEmpty() ? Collections.emptyList() : convertToFluidStacks(optional.get(), depth + 1);
        }
        if (obj instanceof FluidStack stack) {
            return stack.isEmpty() ? Collections.emptyList() : Collections.singletonList(stack);
        }
        if (obj instanceof Fluid fluid) {
            return Collections.singletonList(new FluidStack(fluid, FluidResolver.FLUID_UNIT * 4));
        }
        if (obj instanceof Holder<?> holder && holder.value() instanceof Fluid fluid) {
            return Collections.singletonList(new FluidStack(fluid, FluidResolver.FLUID_UNIT * 4));
        }
        if (obj instanceof SizedFluidIngredient sized) {
            List<FluidStack> candidates = convertToFluidStacks(sized.getFluids(), depth + 1);
            if (candidates == null) return null;
            return getBestFluid(candidates);
        }
        if (obj instanceof FluidIngredient ingredient) {
            List<FluidStack> candidates = convertToFluidStacks(ingredient.getStacks(), depth + 1);
            if (candidates == null) return null;
            return getBestFluid(candidates);
        }
        if (obj instanceof List<?> list) {
            List<FluidStack> result = new ArrayList<>();
            for (Object element : list) {
                List<FluidStack> converted = convertToFluidStacks(element, depth + 1);
                if (converted == null) return null;
                result.addAll(converted);
            }
            return result;
        }
        if (obj instanceof Collection<?> collection) {
            List<FluidStack> result = new ArrayList<>();
            for (Object element : collection) {
                List<FluidStack> converted = convertToFluidStacks(element, depth + 1);
                if (converted == null) return null;
                result.addAll(converted);
            }
            return result;
        }
        if (obj instanceof Object[] array) {
            List<FluidStack> result = new ArrayList<>();
            for (Object element : array) {
                List<FluidStack> converted = convertToFluidStacks(element, depth + 1);
                if (converted == null) return null;
                result.addAll(converted);
            }
            return result;
        }
        return null;
    }
}
