package net.lghast.elemenix.client.screen.registrar;

import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.client.misc.PotionEffects;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.Constituents;
import net.lghast.elemenix.core.Elemenix;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class RegistrarItemInfo {
    private RegistrarItemInfo() {
    }

    public static List<RegistrarIconEntry> getDetailIcons(ItemStack stack) {
        List<RegistrarIconEntry> icons = new ArrayList<>();

        Rarity rarity = stack.get(DataComponents.RARITY);
        if (rarity != null && rarity != Rarity.COMMON) {
            String rarityKey = "rarity." + rarity.getSerializedName();
            if (I18n.exists(rarityKey)) {
                Component rarityName = Component.translatable(rarityKey).withStyle(rarity.getStyleModifier());
                icons.add(new RegistrarIconEntry(0, 0, List.of(ModUtils.labeledText("gui.elemenix.registrar.rarity", Palette.ANALYSIS, rarityName))));
            } else {
                Component specialName = Component.translatable("gui.elemenix.registrar.rarity_special");
                Component detail = Component.literal("(" + rarity.getSerializedName() + ")").withColor(Palette.GRAY_LIGHT);
                icons.add(new RegistrarIconEntry(0, 0, List.of(
                        ModUtils.labeledText("gui.elemenix.registrar.rarity", Palette.ANALYSIS, specialName),
                        detail
                )));
            }
        }

        if (stack.getMaxDamage() > 0) {
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(ModUtils.labeledText("gui.elemenix.registrar.durability", Palette.ANALYSIS, stack.getMaxDamage()));
            String repairName = getRepairItemName(stack);
            if (repairName != null) {
                tooltip.add(ModUtils.labeledText("gui.elemenix.registrar.repair_item", Palette.ANALYSIS, repairName));
            }
            icons.add(new RegistrarIconEntry(12, 0, tooltip));
        }

        if (stack.isEnchantable()) {
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(ModUtils.labeledText("gui.elemenix.registrar.enchantability", Palette.ANALYSIS, stack.getEnchantmentValue()));
            List<Holder.Reference<Enchantment>> enchantments = getEnchantments(stack);
            if (enchantments.size() == 1) {
                tooltip.add(ModUtils.labeledText("gui.elemenix.registrar.enchantments", Palette.ANALYSIS)
                        .append(coloredEnchantmentName(enchantments.getFirst())));
            } else if (enchantments.size() > 1) {
                tooltip.add(ModUtils.labeledText("gui.elemenix.registrar.enchantments", Palette.ANALYSIS));
                for (Holder<Enchantment> holder : enchantments) {
                    tooltip.add(coloredEnchantmentName(holder));
                }
            }
            icons.add(new RegistrarIconEntry(24, 0, tooltip));
        }

        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null) {
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(ModUtils.labeledText("gui.elemenix.registrar.food_hunger", Palette.ANALYSIS, food.nutrition()));
            tooltip.add(ModUtils.labeledText("gui.elemenix.registrar.food_saturation", Palette.ANALYSIS,
                    String.format(Locale.ROOT, "%.1f", food.saturation())));
            icons.add(new RegistrarIconEntry(36, 0, tooltip));
        }

        List<Component> effectLines = new ArrayList<>();
        PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
        if (potionContents != null) {
            for (MobEffectInstance effect : potionContents.getAllEffects()) {
                effectLines.add(PotionEffects.format(effect));
            }
        }
        if (food != null) {
            for (FoodProperties.PossibleEffect possible : food.effects()) {
                effectLines.add(PotionEffects.format(possible.effect()));
            }
        }
        if (!effectLines.isEmpty()) {
            icons.add(new RegistrarIconEntry(0, 12, effectLines));
        }

        double attackDamage = 0;
        double attackSpeed = 0;
        boolean hasWeapon = false;
        for (ItemAttributeModifiers.Entry entry : stack.getAttributeModifiers().modifiers()) {
            if (entry.attribute().value() == Attributes.ATTACK_DAMAGE.value()) {
                attackDamage = entry.modifier().amount();
                hasWeapon = true;
            } else if (entry.attribute().value() == Attributes.ATTACK_SPEED.value()) {
                attackSpeed = entry.modifier().amount() + 4.0;
                hasWeapon = true;
            }
        }
        if (hasWeapon) {
            List<Component> tooltip = new ArrayList<>();
            if (attackDamage != 0) {
                tooltip.add(ModUtils.labeledText("gui.elemenix.registrar.attack_damage", Palette.ANALYSIS, RegistrarTextSupport.formatAttributeValue(attackDamage)));
            }
            tooltip.add(ModUtils.labeledText("gui.elemenix.registrar.attack_speed", Palette.ANALYSIS, RegistrarTextSupport.formatAttributeValue(attackSpeed)));
            icons.add(new RegistrarIconEntry(12, 12, tooltip));
        }

        double armor = 0;
        double armorToughness = 0;
        double knockbackResistance = 0;
        for (ItemAttributeModifiers.Entry entry : stack.getAttributeModifiers().modifiers()) {
            if (entry.attribute().value() == Attributes.ARMOR.value()) {
                armor = entry.modifier().amount();
            } else if (entry.attribute().value() == Attributes.ARMOR_TOUGHNESS.value()) {
                armorToughness = entry.modifier().amount();
            } else if (entry.attribute().value() == Attributes.KNOCKBACK_RESISTANCE.value()) {
                knockbackResistance = entry.modifier().amount();
            }
        }
        List<Component> armorTooltip = new ArrayList<>();
        if (armor != 0) {
            armorTooltip.add(ModUtils.labeledText("gui.elemenix.registrar.armor_value", Palette.ANALYSIS, RegistrarTextSupport.formatAttributeValue(armor)));
        }
        if (armorToughness != 0) {
            armorTooltip.add(ModUtils.labeledText("gui.elemenix.registrar.armor_toughness", Palette.ANALYSIS, RegistrarTextSupport.formatAttributeValue(armorToughness)));
        }
        if (knockbackResistance != 0) {
            armorTooltip.add(ModUtils.labeledText("gui.elemenix.registrar.knockback_resistance", Palette.ANALYSIS,
                    RegistrarTextSupport.formatAttributeValue(knockbackResistance * 100) + "%"));
        }
        if (!armorTooltip.isEmpty()) {
            icons.add(new RegistrarIconEntry(24, 12, armorTooltip));
        }

        int burnTime = stack.getBurnTime(RecipeType.SMELTING);
        if (burnTime > 0) {
            icons.add(new RegistrarIconEntry(36, 12, List.of(ModUtils.labeledText("gui.elemenix.registrar.fuel", Palette.ANALYSIS, RegistrarTextSupport.formatBurnTime(burnTime)))));
        }

        Constituents constituents = BaseResolver.getConstituents(stack);
        if (constituents != null && !constituents.isUnanalysable()) {
            for (Elemenix e : Elemenix.values()) {
                if (constituents.isPure(e)) {
                    icons.add(new RegistrarIconEntry(0, 24, List.of(
                            Component.translatable("gui.elemenix.registrar.pure", e.getComponent()).withColor(e.getColor())
                    )));
                    break;
                }
            }
        }

        if (stack.has(DataComponents.FIRE_RESISTANT)) {
            icons.add(new RegistrarIconEntry(12, 24, List.of(Component.translatable("gui.elemenix.registrar.fireproof"))));
        }

        List<Component> trimMobTooltip = new ArrayList<>();
        if (stack.is(ItemTags.TRIM_MATERIALS)) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null) {
                Optional<Holder.Reference<TrimMaterial>> trimMaterial =
                        TrimMaterials.getFromIngredient(minecraft.level.registryAccess(), stack);
                if (trimMaterial.isPresent()) {
                    TextColor textColor = trimMaterial.get().value().description().getStyle().getColor();
                    int trimColor = textColor != null ? textColor.getValue() : Palette.WHITE;
                    Component colorBlock = Component.literal("■").withColor(trimColor);
                    trimMobTooltip.add(ModUtils.labeledText("gui.elemenix.registrar.trim_color", Palette.ANALYSIS, colorBlock));
                }
            }
        }
        if (stack.getItem() instanceof SpawnEggItem spawnEggItem) {
            EntityType<?> entityType = spawnEggItem.getType(stack);
            if (!trimMobTooltip.isEmpty()) {
                trimMobTooltip.add(Component.empty());
            }
            trimMobTooltip.add(ModUtils.labeledText("gui.elemenix.registrar.mob", Palette.ANALYSIS, entityType.getDescription()));
        }
        if (!trimMobTooltip.isEmpty()) {
            icons.add(new RegistrarIconEntry(24, 24, trimMobTooltip));
        }

        return icons;
    }

    private static List<Holder.Reference<Enchantment>> getEnchantments(ItemStack stack) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return List.of();
        Registry<Enchantment> registry = minecraft.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        return registry.holders()
                .filter(stack::supportsEnchantment)
                .sorted(Comparator.comparing((Holder<Enchantment> h) -> RegistrarTextSupport.namespaceKey(enchantNamespace(h)))
                        .thenComparingInt(RegistrarItemInfo::enchantCategory)
                        .thenComparing(RegistrarItemInfo::enchantPath))
                .toList();
    }

    private static Component coloredEnchantmentName(Holder<Enchantment> holder) {
        int color = holder.is(EnchantmentTags.CURSE) ? Palette.WARN
                : holder.is(EnchantmentTags.TREASURE) ? Palette.AMBER
                : Palette.MAGENTA;
        return Component.literal(holder.value().description().getString()).withColor(color);
    }

    private static int enchantCategory(Holder<Enchantment> holder) {
        if (holder.is(EnchantmentTags.CURSE)) return 2;
        if (holder.is(EnchantmentTags.TREASURE)) return 1;
        return 0;
    }

    private static String enchantNamespace(Holder<Enchantment> holder) {
        return holder.unwrapKey().map(key -> key.location().getNamespace()).orElse("");
    }

    private static String enchantPath(Holder<Enchantment> holder) {
        return holder.unwrapKey().map(key -> key.location().getPath()).orElse("");
    }

    @Nullable
    private static String getRepairItemName(ItemStack stack) {
        Ingredient ingredient = findRepairIngredient(stack.getItem());
        if (ingredient == null) return null;
        ItemStack[] items = ingredient.getItems();
        if (items.length == 0) return null;
        return items[0].getHoverName().getString();
    }

    @Nullable
    private static Ingredient findRepairIngredient(Item item) {
        if (item instanceof TieredItem tiered) {
            return tiered.getTier().getRepairIngredient();
        }
        if (item instanceof ArmorItem armor) {
            return armor.getMaterial().value().repairIngredient().get();
        }
        if (item == Items.SHIELD) return Ingredient.of(ItemTags.PLANKS);
        if (item == Items.ELYTRA) return Ingredient.of(Items.PHANTOM_MEMBRANE);
        if (item == Items.WOLF_ARMOR) return Ingredient.of(Items.ARMADILLO_SCUTE);
        return null;
    }
}
