package net.lghast.elemenix.client.screen.transformer;

import net.lghast.elemenix.common.system.transformer.GerminatingPage;
import net.lghast.elemenix.common.system.transformer.ImitforgingPage;
import net.lghast.elemenix.common.system.transformer.MineralizingPage;
import net.lghast.elemenix.common.system.transformer.SoultractingPage;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Map;

public final class TransformerPageRenderers {
    private static final Map<ResourceLocation, TransformerPageRenderer> RENDERERS = Map.of(
            MineralizingPage.ID, new MineralizingPageRenderer(),
            ImitforgingPage.ID, new ImitforgingPageRenderer(),
            GerminatingPage.ID, new GerminatingPageRenderer(),
            SoultractingPage.ID, new SoultractingPageRenderer()
    );

    private TransformerPageRenderers() {
    }

    @Nullable
    public static TransformerPageRenderer get(ResourceLocation id) {
        return RENDERERS.get(id);
    }
}
