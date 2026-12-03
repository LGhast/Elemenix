package net.lghast.elemenix.common.system.transfer;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.core.Elemenix;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;

/**
 * Uniform view of a block entity's elemenix storage for the transfer network.
 * Sources allow {@link #extract};
 * targets allow {@link #receive}.
 */
public interface ElemenixHolder {
    BlockCapability<ElemenixHolder, Direction> CAPABILITY =
            BlockCapability.createSided(
                    ResourceLocation.fromNamespaceAndPath(Elemenics.MOD_ID, "elemenix_holder"),
                    ElemenixHolder.class);

    long getStored(Elemenix type);

    boolean canExtract(Elemenix type);

    boolean canReceive(Elemenix type);

    void extract(Elemenix type, long amount);

    long receive(Elemenix type, long amount);

    default boolean hasRoom(Elemenix type) {
        return true;
    }
}
