package net.lghast.elemenix.client.misc;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.util.ModUtils;
import net.lghast.elemenix.core.data.ElemenixDataSource;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.core.recipe.RecipeHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

@OnlyIn(Dist.CLIENT)
public class ClientElemenixPrecompute {
    private static final Logger LOGGER = LogManager.getLogger();

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Elemenix-Client-Precompute");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY + 1);
        return thread;
    });

    private static final AtomicBoolean WARM_UP_SCHEDULED = new AtomicBoolean(false);
    private static final AtomicBoolean RESCHEDULE = new AtomicBoolean(false);

    public static void start() {
        Level level = ModUtils.getClientLevel();
        if (level == null || !Elemenics.started) {
            return;
        }

        if (!RecipeHelper.areRecipesLoaded(level)) {
            return;
        }

        if (!ElemenixDataSource.hasNetworkData()) {
            Minecraft minecraft = Minecraft.getInstance();
            ElemenixDataSource.setFallbackResourceManager(minecraft.getResourceManager());
        }

        if (!WARM_UP_SCHEDULED.compareAndSet(false, true)) {
            RESCHEDULE.set(true);
            return;
        }
        EXECUTOR.execute(() -> {
            try {
                warmUp();
            } finally {
                WARM_UP_SCHEDULED.set(false);
                if (RESCHEDULE.compareAndSet(true, false)) {
                    Minecraft minecraft = Minecraft.getInstance();
                    minecraft.execute(ClientElemenixPrecompute::start);
                }
            }
        });
    }

    private static void warmUp() {
        try {
            BaseResolver.initialize();
        } catch (Throwable t) {
            LOGGER.error("Client-side elemenix precomputation failed", t);
        }
    }
}
