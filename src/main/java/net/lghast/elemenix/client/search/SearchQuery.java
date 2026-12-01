package net.lghast.elemenix.client.search;

import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.core.Elemenix;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SearchQuery {
    private static final Pattern VALUE_PATTERN =
            Pattern.compile("^([otfmea])\\s*(<=|>=|<|>|=)\\s*(-?\\d+)$", Pattern.CASE_INSENSITIVE);

    private final List<String> namespaces;
    private final List<String> exactNamespaces;
    private final List<String> tags;
    private final List<String> exactTags;
    private final List<ValueFilter> values;
    private final String name;
    private final String lowerName;

    private SearchQuery(List<String> namespaces, List<String> exactNamespaces,
                        List<String> tags, List<String> exactTags,
                        List<ValueFilter> values, String name) {
        this.namespaces = List.copyOf(namespaces);
        this.exactNamespaces = List.copyOf(exactNamespaces);
        this.tags = List.copyOf(tags);
        this.exactTags = List.copyOf(exactTags);
        this.values = List.copyOf(values);
        this.name = name;
        this.lowerName = name.toLowerCase(Locale.ROOT);
    }

    public static SearchQuery parse(String raw) {
        List<String> namespaces = new ArrayList<>();
        List<String> exactNamespaces = new ArrayList<>();
        List<String> tags = new ArrayList<>();
        List<String> exactTags = new ArrayList<>();
        List<ValueFilter> values = new ArrayList<>();
        String text = raw == null ? "" : raw;
        String name = "";
        int start = 0;

        while (start < text.length()) {
            int separator = text.indexOf(';', start);
            String segment = separator < 0 ? text.substring(start) : text.substring(start, separator);
            String trimmed = segment.trim();

            if (trimmed.isEmpty()) {
                if (separator < 0) break;
                start = separator + 1;
                continue;
            }

            boolean parsed = false;
            if (trimmed.startsWith("@@")) {
                String namespace = trimmed.substring(2).trim().toLowerCase(Locale.ROOT);
                if (!namespace.isEmpty()) {
                    exactNamespaces.add(namespace);
                    parsed = true;
                }
            } else if (trimmed.startsWith("##")) {
                String tag = trimmed.substring(2).trim().toLowerCase(Locale.ROOT);
                if (!tag.isEmpty()) {
                    exactTags.add(tag);
                    parsed = true;
                }
            } else if (trimmed.charAt(0) == '@') {
                String namespace = trimmed.substring(1).trim().toLowerCase(Locale.ROOT);
                if (!namespace.isEmpty()) {
                    namespaces.add(namespace);
                    parsed = true;
                }
            } else if (trimmed.charAt(0) == '#') {
                for (String fragment : trimmed.substring(1).split("#")) {
                    String tag = fragment.trim().toLowerCase(Locale.ROOT);
                    if (!tag.isEmpty()) {
                        tags.add(tag);
                        parsed = true;
                    }
                }
            } else {
                Matcher matcher = VALUE_PATTERN.matcher(trimmed);
                if (matcher.matches()) {
                    try {
                        values.add(new ValueFilter(
                                typeOf(matcher.group(1).charAt(0)),
                                operatorOf(matcher.group(2)),
                                Long.parseLong(matcher.group(3))));
                        parsed = true;
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            if (!parsed) {
                name = text.substring(start).trim();
                break;
            }
            if (separator < 0) break;
            start = separator + 1;
        }

        return new SearchQuery(namespaces, exactNamespaces, tags, exactTags, values, name);
    }

    private static Elemenix typeOf(char type) {
        return switch (Character.toLowerCase(type)) {
            case 'o' -> Elemenix.ORGANIX;
            case 't' -> Elemenix.TERRIX;
            case 'f' -> Elemenix.FLUMIX;
            case 'm' -> Elemenix.METALLIX;
            case 'e' -> Elemenix.ENERGIX;
            default -> Elemenix.ARCANIX;
        };
    }

    private static Operator operatorOf(String operator) {
        return switch (operator) {
            case "<" -> Operator.LESS;
            case "<=" -> Operator.LESS_OR_EQUAL;
            case ">" -> Operator.GREATER;
            case ">=" -> Operator.GREATER_OR_EQUAL;
            default -> Operator.EQUAL;
        };
    }

    public boolean isEmpty() {
        return namespaces.isEmpty() && exactNamespaces.isEmpty()
                && tags.isEmpty() && exactTags.isEmpty()
                && values.isEmpty() && name.isEmpty();
    }

    public boolean hasName() {
        return !name.isEmpty();
    }

    public String name() {
        return name;
    }

    public boolean noTags() {
        return tags.isEmpty() && exactTags.isEmpty();
    }

    public boolean matchesNonTagFilters(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;

        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String namespace = id.getNamespace().toLowerCase(Locale.ROOT);
        for (String query : exactNamespaces) {
            if (!namespace.equals(query)) return false;
        }
        for (String query : namespaces) {
            if (!namespace.contains(query)) return false;
        }

        if (!values.isEmpty()) {
            Constituents constituents = BaseResolver.getConstituents(stack);
            if (constituents == null || constituents.isUnanalysable()) return false;
            for (ValueFilter filter : values) {
                if (!filter.test(constituents.get(filter.type()))) return false;
            }
        }
        return true;
    }

    public boolean matchesTags(ItemStack stack) {
        if (noTags()) return true;
        if (stack == null || stack.isEmpty()) return false;

        List<String> ids = stack.getTags()
                .map(tag -> tag.location().toString().toLowerCase(Locale.ROOT))
                .toList();
        return matchesTagIds(ids);
    }

    public boolean matchesTagIds(List<String> ids) {
        for (String query : exactTags) {
            if (!ids.contains(query)) return false;
        }
        for (String query : tags) {
            boolean found = false;
            for (String id : ids) {
                if (id.contains(query)) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    public boolean matchesFilters(ItemStack stack) {
        return matchesNonTagFilters(stack) && matchesTags(stack);
    }

    public boolean mismatchesName(ItemStack stack) {
        if (name.isEmpty()) return false;
        if (stack == null || stack.isEmpty()) return true;
        return !stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(lowerName);
    }

    private record ValueFilter(Elemenix type, Operator operator, long value) {
        boolean test(long actual) {
            return operator.test(actual, value);
        }
    }

    private enum Operator {
        LESS {
            @Override
            boolean test(long actual, long expected) {
                return actual < expected;
            }
        },
        LESS_OR_EQUAL {
            @Override
            boolean test(long actual, long expected) {
                return actual <= expected;
            }
        },
        GREATER {
            @Override
            boolean test(long actual, long expected) {
                return actual > expected;
            }
        },
        GREATER_OR_EQUAL {
            @Override
            boolean test(long actual, long expected) {
                return actual >= expected;
            }
        },
        EQUAL {
            @Override
            boolean test(long actual, long expected) {
                return actual == expected;
            }
        };

        abstract boolean test(long actual, long expected);
    }
}
