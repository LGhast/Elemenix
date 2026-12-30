package net.lghast.elemenix.client.misc;

import net.lghast.elemenix.common.util.Palette;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@OnlyIn(Dist.CLIENT)
public final class PotionEffects {
    private PotionEffects() {}

    public static List<Component> describe(ItemStack stack) {
        if (stack.isEmpty()) {
            return List.of();
        }
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>();
        for (MobEffectInstance effect : contents.getAllEffects()) {
            lines.add(format(effect));
        }
        return lines;
    }

    public static MutableComponent format(MobEffectInstance effect) {
        MutableComponent line = Component.literal("");
        line.append(Component.literal(Component.translatable(effect.getDescriptionId()).getString())
                .withColor(Palette.MAGENTA));
        if (effect.getAmplifier() > 0) {
            line.append(Component.literal(" " + Component.translatable("potion.potency." + effect.getAmplifier()).getString()));
        }
        if (effect.isInfiniteDuration()) {
            line.append(Component.literal(" ∞"));
        } else if (effect.getDuration() > 20) {
            line.append(Component.literal(" " + formatDuration(effect.getDuration())));
        }
        return line;
    }

    private static String formatDuration(int ticks) {
        int seconds = ticks / 20;
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return minutes + ":" + String.format(Locale.ROOT, "%02d", secs);
    }
}
