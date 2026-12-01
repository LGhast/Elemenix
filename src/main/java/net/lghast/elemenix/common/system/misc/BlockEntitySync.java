package net.lghast.elemenix.common.system.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class BlockEntitySync {
    private BlockEntitySync() {
    }

    public static void syncToClient(BlockEntity blockEntity) {
        if (blockEntity.isRemoved()) {
            return;
        }
        Level level = blockEntity.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = blockEntity.getBlockPos();
        if (!hasTrackingPlayer(serverLevel, pos)) {
            return;
        }
        level.sendBlockUpdated(pos, blockEntity.getBlockState(), blockEntity.getBlockState(), Block.UPDATE_CLIENTS);
    }

    private static boolean hasTrackingPlayer(ServerLevel level, BlockPos pos) {
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        int serverViewDistance = level.getServer().getPlayerList().getViewDistance();
        for (ServerPlayer player : level.players()) {
            int viewDistance = Math.min(Math.max(2, player.requestedViewDistance()), serverViewDistance) + 1;
            if (Math.abs(player.chunkPosition().x - chunkX) <= viewDistance
                    && Math.abs(player.chunkPosition().z - chunkZ) <= viewDistance) {
                return true;
            }
        }
        return false;
    }
}
