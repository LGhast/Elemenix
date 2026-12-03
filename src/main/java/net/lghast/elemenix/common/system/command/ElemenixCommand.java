package net.lghast.elemenix.common.system.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.register.system.ModTags;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.resolver.FluidResolver;
import net.lghast.elemenix.core.resolver.PotionResolver;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforgespi.language.IModInfo;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@EventBusSubscriber()
@SuppressWarnings("unused")
public class ElemenixCommand {
    private static final int PAGE_SIZE = 50;

    private static final SuggestionProvider<CommandSourceStack> MOD_ID_SUGGESTIONS = (context, builder) -> {
        List<String> modIds = net.neoforged.fml.ModList.get().getMods().stream()
                .map(IModInfo::getModId)
                .collect(Collectors.toList());
        return SharedSuggestionProvider.suggest(modIds, builder);
    };

    private static final SuggestionProvider<CommandSourceStack> ITEM_ID_SUGGESTIONS =
            (context, builder) -> suggestIds(BuiltInRegistries.ITEM.keySet(), builder);

    private static final SuggestionProvider<CommandSourceStack> FLUID_ID_SUGGESTIONS =
            (context, builder) -> suggestIds(BuiltInRegistries.FLUID.keySet(), builder);

    private static final SuggestionProvider<CommandSourceStack> POTION_ID_SUGGESTIONS =
            (context, builder) -> suggestIds(BuiltInRegistries.POTION.keySet(), builder);

    private static CompletableFuture<Suggestions> suggestIds(Collection<ResourceLocation> ids, SuggestionsBuilder builder) {
        String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (ResourceLocation id : ids) {
            String full = id.toString();
            if (full.toLowerCase(Locale.ROOT).contains(remaining)) {
                builder.suggest(full);
            }
        }
        return builder.buildFuture();
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        LiteralArgumentBuilder<CommandSourceStack> itemCommand = Commands.literal("item")
                .then(Commands.literal("show")
                        .then(Commands.argument("item", StringArgumentType.greedyString())
                                .suggests(ITEM_ID_SUGGESTIONS)
                                .executes(guarded(ElemenixCommand::showItem))))
                .then(Commands.literal("all")
                        .executes(guarded(ctx -> listItems(ctx, null, 1)))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(guarded(ctx -> listItems(ctx, null, IntegerArgumentType.getInteger(ctx, "page")))))
                        .then(Commands.argument("modid", StringArgumentType.string())
                                .suggests(MOD_ID_SUGGESTIONS)
                                .executes(guarded(ctx -> listItems(ctx, StringArgumentType.getString(ctx, "modid"), 1)))
                                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                        .executes(guarded(ctx -> listItems(ctx, StringArgumentType.getString(ctx, "modid"),
                                                IntegerArgumentType.getInteger(ctx, "page")))))))
                .then(Commands.literal("unanalysable")
                        .executes(guarded(ctx -> listUnanalysableItems(ctx, null, 1)))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(guarded(ctx -> listUnanalysableItems(ctx, null, IntegerArgumentType.getInteger(ctx, "page")))))
                        .then(Commands.argument("modid", StringArgumentType.string())
                                .suggests(MOD_ID_SUGGESTIONS)
                                .executes(guarded(ctx -> listUnanalysableItems(ctx, StringArgumentType.getString(ctx, "modid"), 1)))
                                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                        .executes(guarded(ctx -> listUnanalysableItems(ctx, StringArgumentType.getString(ctx, "modid"),
                                                IntegerArgumentType.getInteger(ctx, "page")))))));

        LiteralArgumentBuilder<CommandSourceStack> fluidCommand = Commands.literal("fluid")
                .then(Commands.literal("show")
                        .then(Commands.argument("fluid", StringArgumentType.greedyString())
                                .suggests(FLUID_ID_SUGGESTIONS)
                                .executes(guarded(ElemenixCommand::showFluid))))
                .then(Commands.literal("all")
                        .executes(guarded(ctx -> listFluids(ctx, null, 1)))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(guarded(ctx -> listFluids(ctx, null, IntegerArgumentType.getInteger(ctx, "page")))))
                        .then(Commands.argument("modid", StringArgumentType.string())
                                .suggests(MOD_ID_SUGGESTIONS)
                                .executes(guarded(ctx -> listFluids(ctx, StringArgumentType.getString(ctx, "modid"), 1)))
                                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                        .executes(guarded(ctx -> listFluids(ctx, StringArgumentType.getString(ctx, "modid"),
                                                IntegerArgumentType.getInteger(ctx, "page")))))))
                .then(Commands.literal("unanalysable")
                        .executes(guarded(ctx -> listUnanalysableFluids(ctx, null, 1)))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(guarded(ctx -> listUnanalysableFluids(ctx, null, IntegerArgumentType.getInteger(ctx, "page")))))
                        .then(Commands.argument("modid", StringArgumentType.string())
                                .suggests(MOD_ID_SUGGESTIONS)
                                .executes(guarded(ctx -> listUnanalysableFluids(ctx, StringArgumentType.getString(ctx, "modid"), 1)))
                                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                        .executes(guarded(ctx -> listUnanalysableFluids(ctx, StringArgumentType.getString(ctx, "modid"),
                                                IntegerArgumentType.getInteger(ctx, "page")))))));

        LiteralArgumentBuilder<CommandSourceStack> potionCommand = Commands.literal("potion")
                .then(Commands.literal("show")
                        .then(Commands.argument("potion", StringArgumentType.greedyString())
                                .suggests(POTION_ID_SUGGESTIONS)
                                .executes(guarded(ElemenixCommand::showPotion))))
                .then(Commands.literal("all")
                        .executes(guarded(ctx -> listPotions(ctx, null, 1)))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(guarded(ctx -> listPotions(ctx, null, IntegerArgumentType.getInteger(ctx, "page")))))
                        .then(Commands.argument("modid", StringArgumentType.string())
                                .suggests(MOD_ID_SUGGESTIONS)
                                .executes(guarded(ctx -> listPotions(ctx, StringArgumentType.getString(ctx, "modid"), 1)))
                                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                        .executes(guarded(ctx -> listPotions(ctx, StringArgumentType.getString(ctx, "modid"),
                                                IntegerArgumentType.getInteger(ctx, "page")))))))
                .then(Commands.literal("unanalysable")
                        .executes(guarded(ctx -> listUnanalysablePotions(ctx, null, 1)))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(guarded(ctx -> listUnanalysablePotions(ctx, null, IntegerArgumentType.getInteger(ctx, "page")))))
                        .then(Commands.argument("modid", StringArgumentType.string())
                                .suggests(MOD_ID_SUGGESTIONS)
                                .executes(guarded(ctx -> listUnanalysablePotions(ctx, StringArgumentType.getString(ctx, "modid"), 1)))
                                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                        .executes(guarded(ctx -> listUnanalysablePotions(ctx, StringArgumentType.getString(ctx, "modid"),
                                                IntegerArgumentType.getInteger(ctx, "page")))))));

        dispatcher.register(Commands.literal("elemenix")
                .requires(source -> source.hasPermission(0))
                .then(itemCommand)
                .then(fluidCommand)
                .then(potionCommand));
    }

    private static Command<CommandSourceStack> guarded(Command<CommandSourceStack> command) {
        return context -> {
            if (BaseResolver.isCalculating()) {
                context.getSource().sendFailure(Component.translatable("command.elemenix.calculating"));
                return 0;
            }
            return command.run(context);
        };
    }

    private static int showItem(CommandContext<CommandSourceStack> context) {
        String itemId = StringArgumentType.getString(context, "item");
        Item item = ModUtils.getItemFromString(itemId);

        if (item == null) {
            context.getSource().sendFailure(Component.translatable("command.elemenix.item.show.invalid", itemId));
            return 0;
        }

        Constituents constituents = BaseResolver.getConstituents(item);
        String itemName = item.getDescription().getString();

        context.getSource().sendSuccess(
                () -> Component.translatable("command.elemenix.item.show.result", itemName, constituents.toString()),
                false
        );
        return 1;
    }

    private static int showFluid(CommandContext<CommandSourceStack> context) {
        String fluidId = StringArgumentType.getString(context, "fluid");
        if (fluidId.startsWith("&")) {
            fluidId = fluidId.substring(1);
        }

        Fluid fluid;
        try {
            fluid = BuiltInRegistries.FLUID.get(ResourceLocation.parse(fluidId));
        } catch (Exception e) {
            fluid = null;
        }
        if (fluid == null) {
            context.getSource().sendFailure(Component.translatable("command.elemenix.fluid.show.invalid", fluidId));
            return 0;
        }

        Constituents mapped = FluidResolver.getMappedConstituents(fluid);
        Constituents display = (mapped == null) ? new Constituents(true) : mapped;
        String fluidName = getFluidDisplayName(fluid);

        context.getSource().sendSuccess(
                () -> Component.translatable("command.elemenix.fluid.show.result", fluidName, display.toString()),
                false
        );
        return 1;
    }

    private static int listItems(CommandContext<CommandSourceStack> context, String modId, int page) {
        List<Item> items = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (modId != null && !id.getNamespace().equals(modId)) continue;
            items.add(item);
        }

        items.sort(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).toString()));
        return CommandPages.sendPage(context.getSource(), items, page, PAGE_SIZE,
                CommandPages.Labels.of("command.elemenix.item.all"),
                nextPage -> modId == null ? "/elemenix item all " + nextPage
                        : "/elemenix item all " + modId + " " + nextPage,
                item -> BuiltInRegistries.ITEM.getKey(item).getNamespace(),
                item -> {
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                    return Component.translatable("command.elemenix.item.all.entry",
                            item.getDescription().getString(), id.getPath(),
                            BaseResolver.getConstituents(item).toString());
                });
    }

    private static int listUnanalysableItems(CommandContext<CommandSourceStack> context, String modId, int page) {
        List<Item> items = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (modId != null && !id.getNamespace().equals(modId)) continue;
            if (BaseResolver.isUnanalysable(item) && !isStrictlyUnanalysable(item) && !isCommandIgnored(item)) {
                items.add(item);
            }
        }

        items.sort(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).toString()));
        return CommandPages.sendPage(context.getSource(), items, page, PAGE_SIZE,
                CommandPages.Labels.of("command.elemenix.item.unanalysable"),
                nextPage -> modId == null ? "/elemenix item unanalysable " + nextPage
                        : "/elemenix item unanalysable " + modId + " " + nextPage,
                item -> BuiltInRegistries.ITEM.getKey(item).getNamespace(),
                item -> {
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                    return Component.translatable("command.elemenix.item.unanalysable.entry",
                            item.getDescription().getString(), id.getPath());
                });
    }

    private static int listFluids(CommandContext<CommandSourceStack> context, String modId, int page) {
        List<Fluid> fluids = new ArrayList<>();
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (fluid == Fluids.EMPTY) continue;
            ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
            if (modId != null && !id.getNamespace().equals(modId)) continue;
            fluids.add(fluid);
        }

        fluids.sort(Comparator.comparing(fluid -> BuiltInRegistries.FLUID.getKey(fluid).toString()));
        return CommandPages.sendPage(context.getSource(), fluids, page, PAGE_SIZE,
                CommandPages.Labels.of("command.elemenix.fluid.all"),
                nextPage -> modId == null ? "/elemenix fluid all " + nextPage
                        : "/elemenix fluid all " + modId + " " + nextPage,
                fluid -> BuiltInRegistries.FLUID.getKey(fluid).getNamespace(),
                fluid -> {
                    Constituents mapped = FluidResolver.getMappedConstituents(fluid);
                    Constituents display = (mapped == null) ? new Constituents(true) : mapped;
                    return Component.translatable("command.elemenix.fluid.all.entry",
                            getFluidDisplayName(fluid), BuiltInRegistries.FLUID.getKey(fluid).getPath(),
                            display.toString());
                });
    }

    private static int listUnanalysableFluids(CommandContext<CommandSourceStack> context, String modId, int page) {
        List<Fluid> fluids = new ArrayList<>();
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (fluid == Fluids.EMPTY) continue;
            ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
            if (modId != null && !id.getNamespace().equals(modId)) continue;

            Constituents mapped = FluidResolver.getMappedConstituents(fluid);
            if (mapped == null || mapped.isUnanalysable()) {
                fluids.add(fluid);
            }
        }

        fluids.sort(Comparator.comparing(fluid -> BuiltInRegistries.FLUID.getKey(fluid).toString()));
        return CommandPages.sendPage(context.getSource(), fluids, page, PAGE_SIZE,
                CommandPages.Labels.of("command.elemenix.fluid.unanalysable"),
                nextPage -> modId == null ? "/elemenix fluid unanalysable " + nextPage
                        : "/elemenix fluid unanalysable " + modId + " " + nextPage,
                fluid -> BuiltInRegistries.FLUID.getKey(fluid).getNamespace(),
                fluid -> Component.translatable("command.elemenix.fluid.unanalysable.entry",
                        getFluidDisplayName(fluid), BuiltInRegistries.FLUID.getKey(fluid).getPath()));
    }

    private static int showPotion(CommandContext<CommandSourceStack> context) {
        String potionId = StringArgumentType.getString(context, "potion");
        ResourceLocation id = ResourceLocation.parse(potionId);
        Optional<Holder.Reference<Potion>> holder = BuiltInRegistries.POTION.getHolder(ResourceKey.create(Registries.POTION, id));
        if (holder.isEmpty()) {
            context.getSource().sendFailure(Component.translatable("command.elemenix.potion.show.invalid", potionId));
            return 0;
        }
        Constituents constituents = PotionResolver.getConstituents(holder.get());
        String potionName = getPotionDisplayName(holder.get());
        context.getSource().sendSuccess(
                () -> Component.translatable("command.elemenix.potion.show.result", potionName, constituents.toString()),
                false);
        return 1;
    }

    private static int listPotions(CommandContext<CommandSourceStack> context, String modId, int page) {
        List<Holder.Reference<Potion>> potions = new ArrayList<>();
        for (Potion potion : BuiltInRegistries.POTION) {
            ResourceLocation id = BuiltInRegistries.POTION.getKey(potion);
            if (id == null) continue;
            if (modId != null && !id.getNamespace().equals(modId)) continue;
            BuiltInRegistries.POTION.getHolder(ResourceKey.create(Registries.POTION, id)).ifPresent(potions::add);
        }

        potions.sort(Comparator.comparing(h -> h.key().location().toString()));
        return CommandPages.sendPage(context.getSource(), potions, page, PAGE_SIZE,
                CommandPages.Labels.of("command.elemenix.potion.all"),
                nextPage -> modId == null ? "/elemenix potion all " + nextPage
                        : "/elemenix potion all " + modId + " " + nextPage,
                holder -> holder.key().location().getNamespace(),
                holder -> Component.translatable("command.elemenix.potion.all.entry",
                        getPotionDisplayName(holder), holder.key().location().getPath(),
                        PotionResolver.getConstituents(holder).toString()));
    }

    private static int listUnanalysablePotions(CommandContext<CommandSourceStack> context, String modId, int page) {
        List<Holder.Reference<Potion>> potions = new ArrayList<>();
        for (Potion potion : BuiltInRegistries.POTION) {
            ResourceLocation id = BuiltInRegistries.POTION.getKey(potion);
            if (id == null) continue;
            if (modId != null && !id.getNamespace().equals(modId)) continue;

            Optional<Holder.Reference<Potion>> holderOpt = BuiltInRegistries.POTION.getHolder(ResourceKey.create(Registries.POTION, id));
            if (holderOpt.isEmpty()) continue;
            if (PotionResolver.getConstituents(holderOpt.get()).isUnanalysable()) {
                potions.add(holderOpt.get());
            }
        }

        potions.sort(Comparator.comparing(h -> h.key().location().toString()));
        return CommandPages.sendPage(context.getSource(), potions, page, PAGE_SIZE,
                CommandPages.Labels.of("command.elemenix.potion.unanalysable"),
                nextPage -> modId == null ? "/elemenix potion unanalysable " + nextPage
                        : "/elemenix potion unanalysable " + modId + " " + nextPage,
                holder -> holder.key().location().getNamespace(),
                holder -> Component.translatable("command.elemenix.potion.unanalysable.entry",
                        getPotionDisplayName(holder), holder.key().location().getPath()));
    }

    private static String getPotionDisplayName(Holder<Potion> holder) {
        try {
            ItemStack stack = PotionContents.createItemStack(Items.POTION, holder);
            String name = stack.getHoverName().getString();
            if (!name.isEmpty()) {
                return name;
            }
        } catch (Exception ignored) {}
        return holder.unwrapKey().map(ResourceKey::location).map(ResourceLocation::toString).orElse("?");
    }

    private static String getFluidDisplayName(Fluid fluid) {
        try {
            Component description = fluid.getFluidType().getDescription();
            String name = description.getString();
            if (!name.isEmpty()) {
                return name;
            }
        } catch (Exception ignored) {}
        ResourceLocation key = BuiltInRegistries.FLUID.getKey(fluid);
        return key.toString();
    }

    private static boolean isStrictlyUnanalysable(Item item) {
        ItemStack stack = new ItemStack(item);
        if (stack.is(Items.AIR)) {
            return true;
        }
        if (stack.is(ModTags.STRICTLY_UNANALYSABLE)) {
            return true;
        }
        if (BaseResolver.isUnanalysableStrictly(item)) {
            return true;
        }
        String fullId = BuiltInRegistries.ITEM.getKey(item).toString();
        return fullId.contains("spawn_egg");
    }

    private static boolean isCommandIgnored(Item item) {
        return new ItemStack(item).is(ModTags.COMMAND_IGNORED);
    }
}
