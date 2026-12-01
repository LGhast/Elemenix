package net.lghast.elemenix.config;

import java.util.List;

public final class SyncedServerConfig {
    private static volatile MappingSnapshot mappingSnapshot = null;
    private static volatile int outletMaxOutput = -1;
    private static volatile int replicatorEnergixCost = -1;

    private SyncedServerConfig() {
    }

    public static void setMappings(List<String> mappings, List<String> unanalysable) {
        mappingSnapshot = new MappingSnapshot(mappings, unanalysable);
    }

    public static void setScalars(int outletMaxOutput, int replicatorEnergixCost) {
        SyncedServerConfig.outletMaxOutput = Math.max(0, outletMaxOutput);
        SyncedServerConfig.replicatorEnergixCost = Math.max(1, replicatorEnergixCost);
    }

    public static void clear() {
        mappingSnapshot = null;
        outletMaxOutput = -1;
        replicatorEnergixCost = -1;
    }

    public static MappingSnapshot snapshot() {
        return mappingSnapshot;
    }

    public static int outletMaxOutput() {
        return outletMaxOutput >= 0 ? outletMaxOutput : CommonConfig.OUTLET_MAX_OUTPUT_PER_TYPE.get();
    }

    public static int replicatorEnergixCost() {
        return replicatorEnergixCost > 0 ? replicatorEnergixCost : CommonConfig.REPLICATOR_REPLICATION_ENERGIX_COST.get();
    }

    public record MappingSnapshot(List<String> mappings, List<String> unanalysable) {
        public MappingSnapshot {
            mappings = List.copyOf(mappings);
            unanalysable = List.copyOf(unanalysable);
        }
    }
}
