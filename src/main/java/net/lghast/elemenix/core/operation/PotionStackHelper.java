package net.lghast.elemenix.core.operation;

import net.lghast.elemenix.common.system.datacomponent.PotionMemories;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

import javax.annotation.Nullable;
import java.util.Optional;

public final class PotionStackHelper {
    private PotionStackHelper() {}

    public static ItemStack create(Item item, Holder<Potion> potion) {
        return PotionContents.createItemStack(item, potion);
    }

    public static ItemStack createOrEmpty(ResourceLocation itemId, ResourceLocation potionId) {
        Item item = BuiltInRegistries.ITEM.get(itemId);
        Holder.Reference<Potion> potion = findPotion(potionId);
        return potion != null ? PotionContents.createItemStack(item, potion) : ItemStack.EMPTY;
    }

    public static ItemStack createOrEmpty(PotionMemories.Entry entry) {
        try {
            return createOrEmpty(entry.itemId(), entry.potionId());
        } catch (Exception ignored) {
            return ItemStack.EMPTY;
        }
    }

    public static ItemStack createOrPlain(ResourceLocation itemId, ResourceLocation potionId) {
        Item item = BuiltInRegistries.ITEM.get(itemId);
        Holder.Reference<Potion> potion = findPotion(potionId);
        return potion != null ? PotionContents.createItemStack(item, potion) : new ItemStack(item);
    }

    public static ItemStack createOrPlain(PotionMemories.Entry entry) {
        return createOrPlain(entry.itemId(), entry.potionId());
    }

    @Nullable
    private static Holder.Reference<Potion> findPotion(ResourceLocation potionId) {
        return BuiltInRegistries.POTION.getHolder(ResourceKey.create(Registries.POTION, potionId)).orElse(null);
    }

    @Nullable
    public static ResourceLocation getPotionId(@Nullable PotionContents contents) {
        if (contents == null) {
            return null;
        }
        Optional<Holder<Potion>> potion = contents.potion();
        return potion.map(PotionStackHelper::getPotionId).orElse(null);
    }

    @Nullable
    public static ResourceLocation getPotionId(Holder<Potion> potion) {
        ResourceLocation id = potion.unwrapKey().map(ResourceKey::location).orElse(null);
        if (id == null) {
            id = BuiltInRegistries.POTION.getKey(potion.value());
        }
        return id;
    }
}
