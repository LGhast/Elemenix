package net.lghast.elemenix.client.screen.registrar;

import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class RegistrarTextSupport {
    private RegistrarTextSupport() {
    }

    public static String formatAttributeValue(double value) {
        if (value == Math.floor(value) && !Double.isInfinite(value)) {
            return String.format(Locale.ROOT, "%+.0f", value);
        }
        return String.format(Locale.ROOT, "%+.1f", value);
    }

    public static String formatBurnTime(int ticks) {
        int totalSeconds = ticks / 20;
        int remainingTicks = ticks % 20;
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        List<String> parts = new ArrayList<>(4);
        if (hours > 0) {
            parts.add(Component.translatable("gui.elemenix.duration.hours", hours).getString());
        }
        if (minutes > 0) {
            parts.add(Component.translatable("gui.elemenix.duration.minutes", minutes).getString());
        }
        if (seconds > 0) {
            parts.add(Component.translatable("gui.elemenix.duration.seconds", seconds).getString());
        }
        if (remainingTicks > 0 || parts.isEmpty()) {
            parts.add(Component.translatable("gui.elemenix.duration.ticks", remainingTicks).getString());
        }

        return String.join(Component.translatable("gui.elemenix.duration.separator").getString(), parts);
    }

    public static String getModDisplayName(String modId) {
        String key = "modname." + modId;
        if (I18n.exists(key)) {
            return I18n.get(key);
        }
        String name = ModList.get().getModContainerById(modId)
                .map(container -> container.getModInfo().getDisplayName())
                .orElse(null);
        if (name == null || name.isEmpty()) {
            return idToWords(modId);
        }
        return name;
    }

    public static String idToWords(String id) {
        StringBuilder sb = new StringBuilder();
        boolean capitalize = true;
        for (char c : id.toCharArray()) {
            if (c == '_' || c == '-') {
                sb.append(' ');
                capitalize = true;
            } else if (capitalize) {
                sb.append(Character.toUpperCase(c));
                capitalize = false;
            } else if (Character.isUpperCase(c)) {
                sb.append(' ').append(c);
            } else {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    public static String namespaceKey(String namespace) {
        if ("minecraft".equals(namespace)) return "";
        if ("c".equals(namespace)) return "!";
        return namespace;
    }

    @Nullable
    public static String computeDescription(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String ns = id.getNamespace();
        String path = id.getPath();
        String[] keys = {
                "description." + ns + "." + path,
                "lore." + ns + "." + path,
                "jei.info." + ns + "." + path,
                "jei." + ns + ".info." + path,
                "jei.info." + path,
                "item." + ns + "." + path + ".desc",
                "item." + ns + "." + path + ".description",
        };
        for (String key : keys) {
            if (I18n.exists(key)) {
                return I18n.get(key);
            }
        }
        return null;
    }

    public static List<String> wrapDescription(Font font, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        String[] paragraphs = text.split("\n", -1);
        for (String paragraph : paragraphs) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            int start = 0;
            while (start < paragraph.length()) {
                int end = start;
                int width = 0;
                while (end < paragraph.length()) {
                    int charWidth = font.width(String.valueOf(paragraph.charAt(end)));
                    if (width + charWidth > maxWidth) break;
                    width += charWidth;
                    end++;
                }
                if (end == start) end = start + 1;

                boolean englishBreak = end > start && end < paragraph.length()
                        && isEnglishLetter(paragraph.charAt(end - 1))
                        && isEnglishLetter(paragraph.charAt(end));

                if (englishBreak) {
                    int wordEnd = end;
                    while (wordEnd < paragraph.length() && isEnglishLetter(paragraph.charAt(wordEnd))) {
                        wordEnd++;
                    }
                    if (wordEnd - end == 1) {
                        int wordStart = end;
                        while (wordStart > start && isEnglishLetter(paragraph.charAt(wordStart - 1))) {
                            wordStart--;
                        }
                        if (wordStart > start) {
                            end = wordStart;
                            englishBreak = false;
                        }
                    }
                }

                if (!englishBreak) {
                    while (end < paragraph.length() && isForbiddenLineStart(paragraph.charAt(end))) {
                        end++;
                    }
                }

                String line = paragraph.substring(start, end).stripTrailing();
                if (englishBreak) {
                    line = line + "-";
                }
                lines.add(line);
                start = end;
                while (start < paragraph.length() && paragraph.charAt(start) == ' ') {
                    start++;
                }
            }
        }
        return lines;
    }

    private static boolean isEnglishLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private static boolean isForbiddenLineStart(char c) {
        return switch (c) {
            case '，', '。', '、', '；', '：', '？', '！', '）', '】', '》', '〉', '〕', '」', '』',
                 ',', '.', ';', ':', '?', '!', ')', ']', '}', '…' -> true;
            default -> false;
        };
    }
}
