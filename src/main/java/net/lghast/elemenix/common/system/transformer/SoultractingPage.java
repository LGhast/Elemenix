package net.lghast.elemenix.common.system.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.menu.transformer.SoultractingPageMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerMenu;
import net.lghast.elemenix.common.system.menu.transformer.TransformerPageMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class SoultractingPage extends TransformerSpecialPage {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("elemenix", "soultracting");
    public static final int INPUT_SLOT = 3;
    public static final int OUTPUT_SLOT = 4;
    public static final int EXUVIA_SLOT_FIRST = 5;
    public static final int EXUVIA_SLOT_COUNT = 3;

    private static final int[] OUTPUT_SLOTS = new int[]{
            OUTPUT_SLOT,
            EXUVIA_SLOT_FIRST,
            EXUVIA_SLOT_FIRST + 1,
            EXUVIA_SLOT_FIRST + 2
    };

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("mode.elemenix.transformer.soultract");
    }

    @Override
    public ResourceLocation getBackgroundTexture() {
        return ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/transpiring_incinerator_soultracting.png");
    }

    @Override
    public int[] getSpecialOutputSlots() {
        return OUTPUT_SLOTS;
    }

    @Override
    public boolean canTakeFromSpecialSlot(int slot) {
        return isOutputSlot(slot);
    }

    public static boolean isExuviaSlot(int slot) {
        return slot >= EXUVIA_SLOT_FIRST && slot < EXUVIA_SLOT_FIRST + EXUVIA_SLOT_COUNT;
    }

    public static boolean isOutputSlot(int slot) {
        return slot == OUTPUT_SLOT || isExuviaSlot(slot);
    }

    @Override
    public boolean isAlwaysActive() {
        return true;
    }

    @Override
    public TransformerSpecialPageState createState() {
        return new SoultractingState();
    }

    @Override
    public TransformerPageMenu createMenuHandler(TransformerMenu menu, TransformerBlockEntity blockEntity) {
        return new SoultractingPageMenu(menu, blockEntity);
    }
}
