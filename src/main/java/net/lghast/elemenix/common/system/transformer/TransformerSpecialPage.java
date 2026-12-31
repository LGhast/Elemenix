package net.lghast.elemenix.common.system.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerPageMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public abstract class TransformerSpecialPage {
    public abstract ResourceLocation getId();

    public abstract Component getDisplayName();

    @Nullable
    public ResourceLocation getBackgroundTexture() {
        return null;
    }

    public void onActivated(TransformerBlockEntity blockEntity) {
    }

    @Nullable
    public Component getWorkName() {
        return null;
    }

    public boolean isAlwaysActive() {
        return false;
    }

    @Nullable
    public int[] getSpecialOutputSlots() {
        return null;
    }

    public boolean canTakeFromSpecialSlot(int slot) {
        return false;
    }

    public TransformerSpecialPageState createState() {
        return TransformerSpecialPageState.NONE;
    }

    public abstract TransformerPageMenu createMenuHandler(TransformerMenu menu, TransformerBlockEntity blockEntity);
}
