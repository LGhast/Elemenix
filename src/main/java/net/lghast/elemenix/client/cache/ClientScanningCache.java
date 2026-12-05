package net.lghast.elemenix.client.cache;

import net.minecraft.core.BlockPos;

public class ClientScanningCache {
    private static BlockPos pos;
    private static boolean hasParseable;

    public static void update(BlockPos pos, boolean hasParseable) {
        ClientScanningCache.pos = pos;
        ClientScanningCache.hasParseable = hasParseable;
    }

    public static Boolean getParseableState(BlockPos pos) {
        return (ClientScanningCache.pos != null && ClientScanningCache.pos.equals(pos)) ? hasParseable : null;
    }
}
