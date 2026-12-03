package net.lghast.elemenix.core;

import net.minecraft.network.chat.Component;

public enum Elemenix {
    ORGANIX("elemenix.elemenix.organix", 0xFF12C414, 0),
    TERRIX("elemenix.elemenix.terrix", 0xFFC44A12, 1),
    FLUMIX("elemenix.elemenix.flumix", 0xFF2A86E2, 2),
    METALLIX("elemenix.elemenix.metallix", 0xFF7C8A9E, 3),
    ENERGIX("elemenix.elemenix.energix", 0xFFFD9942, 4),
    ARCANIX("elemenix.elemenix.arcanix", 0xFFC146EB, 5);

    private final String name;
    private final int color;
    private final int index;

    Elemenix(String name, int color, int index) {
        this.name = name;
        this.color = color;
        this.index = index;
    }

    public Component getComponent() {
        return Component.translatable(name);
    }

    public String getName() {
        return getComponent().getString();
    }

    public int getColor() {
        return color;
    }

    public int getIndex(){
        return index;
    }
}
