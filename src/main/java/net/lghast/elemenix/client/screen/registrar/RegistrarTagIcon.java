package net.lghast.elemenix.client.screen.registrar;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public record RegistrarTagIcon(ItemStack stack, @Nullable ResourceLocation texture, boolean sprite) {
    private static final ResourceLocation SHRUNK_ICON_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/shrunk.png");
    private static final ResourceLocation BANNED_ICON_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/icons/elemenics_banned.png");
    public static final RegistrarTagIcon MISSING = new RegistrarTagIcon(ItemStack.EMPTY, null, false);

    public static RegistrarTagIcon ofItem(ItemStack stack) {
        return new RegistrarTagIcon(stack, null, false);
    }

    public static RegistrarTagIcon ofSprite(ResourceLocation texture) {
        return new RegistrarTagIcon(ItemStack.EMPTY, texture, true);
    }

    public static RegistrarTagIcon ofShrunkIcon() {
        return new RegistrarTagIcon(ItemStack.EMPTY, SHRUNK_ICON_TEXTURE, false);
    }

    public static RegistrarTagIcon ofBannedIcon() {
        return new RegistrarTagIcon(ItemStack.EMPTY, BANNED_ICON_TEXTURE, false);
    }
}
