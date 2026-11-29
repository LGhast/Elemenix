package net.lghast.elemenix.common.system.transfer;

import net.lghast.elemenix.core.Elemenix;

/**
 * Uniform view of a block entity's elemenix storage for the transfer network.
 * Sources allow {@link #extract};
 * targets allow {@link #receive}.
 */
public interface ElemenixHolder {
    long getStored(Elemenix type);

    boolean canExtract(Elemenix type);

    boolean canReceive(Elemenix type);

    void extract(Elemenix type, long amount);

    long receive(Elemenix type, long amount);

    default boolean hasRoom(Elemenix type) {
        return true;
    }
}
