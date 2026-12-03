package net.lghast.elemenix.common.system.command;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntFunction;

public final class CommandPages {
    private CommandPages() {}

    public record Labels(String empty, String header, String pageOutOfRange, String pageInfo, String nextHint) {
        public static Labels of(String prefix) {
            return new Labels(prefix + ".empty", prefix + ".header",
                    prefix + ".page_out_of_range", prefix + ".page_info", prefix + ".next_page_hint");
        }
    }

    public static int pageCount(int total, int pageSize) {
        return (total + pageSize - 1) / pageSize;
    }

    public static <T> List<T> pageOf(List<T> all, int page, int pageSize) {
        int start = (page - 1) * pageSize;
        if (start < 0 || start >= all.size()) {
            return List.of();
        }
        return all.subList(start, Math.min(start + pageSize, all.size()));
    }

    public static <T> Map<String, List<T>> groupByNamespace(List<T> entries, Function<T, String> namespace) {
        Map<String, List<T>> grouped = new LinkedHashMap<>();
        for (T entry : entries) {
            grouped.computeIfAbsent(namespace.apply(entry), key -> new ArrayList<>()).add(entry);
        }
        return grouped;
    }

    public static <T> int sendPage(CommandSourceStack source, List<T> entries, int page, int pageSize,
                                   Labels labels, IntFunction<String> nextCommand,
                                   Function<T, String> namespace, Function<T, Component> line) {
        if (entries.isEmpty()) {
            source.sendSuccess(() -> Component.translatable(labels.empty()), false);
            return 1;
        }

        int total = entries.size();
        int totalPages = pageCount(total, pageSize);
        if (page > totalPages) {
            source.sendFailure(Component.translatable(labels.pageOutOfRange(), totalPages));
            return 0;
        }

        source.sendSuccess(() -> Component.translatable(labels.header(), total), false);
        for (Map.Entry<String, List<T>> group
                : groupByNamespace(pageOf(entries, page, pageSize), namespace).entrySet()) {
            String namespaceLabel = group.getKey() + "：";
            source.sendSuccess(() -> Component.literal(namespaceLabel), false);
            for (T entry : group.getValue()) {
                Component text = line.apply(entry);
                source.sendSuccess(() -> text, false);
            }
        }

        source.sendSuccess(() -> Component.translatable(labels.pageInfo(), page, totalPages), false);
        if (page < totalPages) {
            String command = nextCommand.apply(page + 1);
            Component hint = Component.translatable(labels.nextHint())
                    .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)))
                    .withStyle(ChatFormatting.BLUE).withStyle(ChatFormatting.ITALIC);
            source.sendSuccess(() -> hint, false);
        }
        return 1;
    }
}
