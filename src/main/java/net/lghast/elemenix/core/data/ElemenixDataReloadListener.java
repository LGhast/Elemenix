package net.lghast.elemenix.core.data;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class ElemenixDataReloadListener extends SimplePreparableReloadListener<Void> {
    @Override
    protected @NotNull Void prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        return null;
    }

    @Override
    protected void apply(Void unused, ResourceManager resourceManager, ProfilerFiller profiler) {
        ElemenixDataSource.setResourceManager(resourceManager);
        ElemenixDataSource.invalidate();
        if (Elemenics.started) {
            BaseResolver.clearCaches();
        }
    }
}
