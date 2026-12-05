package net.lghast.elemenix.client.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.ISlotType;

@OnlyIn(Dist.CLIENT)
public final class CuriosSlotIcons {
    private CuriosSlotIcons() {}

    @Nullable
    public static ResourceLocation findIcon(ResourceLocation tag) {
        if (!CuriosApi.MODID.equals(tag.getNamespace())) {
            return null;
        }
        ResourceLocation icon = CuriosApi.getSlot(tag.getPath(), true)
                .map(ISlotType::getIcon)
                .orElse(null);
        if (icon == null || !isSpritePresent(icon)) {
            return null;
        }
        return icon;
    }

    public static boolean hasIcon(ResourceLocation tag) {
        return findIcon(tag) != null;
    }

    private static boolean isSpritePresent(ResourceLocation icon) {
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS);
        return texture instanceof TextureAtlas atlas && atlas.getTextures().containsKey(icon);
    }
}
