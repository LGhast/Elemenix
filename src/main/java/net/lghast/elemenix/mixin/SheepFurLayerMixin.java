package net.lghast.elemenix.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.lghast.elemenix.config.ClientConfig;
import net.lghast.elemenix.register.content.ModEffects;
import net.lghast.elemenix.register.system.ModAttachments;
import net.minecraft.client.model.SheepFurModel;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.SheepFurLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SheepFurLayer.class)
public class SheepFurLayerMixin {
    @Final
    @Shadow
    private SheepFurModel<Sheep> model;

    @Inject(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/Sheep;FFFFFF)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void elemenix$semiphasmWool(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            Sheep sheep,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        if (sheep.isSheared() || sheep.isInvisible() || !ClientConfig.SEMIPHASM_TRANSLUCENCY.get()
                || !(sheep.hasEffect(ModEffects.SEMIPHASM) || sheep.getData(ModAttachments.SEMIPHASM))) {
            return;
        }

        int color;
        if (sheep.hasCustomName() && "jeb_".equals(sheep.getName().getString())) {
            int k = sheep.tickCount / 25 + sheep.getId();
            int l = DyeColor.values().length;
            int i1 = k % l;
            int j1 = (k + 1) % l;
            float f = ((float)(sheep.tickCount % 25) + partialTicks) / 25.0F;
            int k1 = Sheep.getColor(DyeColor.byId(i1));
            int l1 = Sheep.getColor(DyeColor.byId(j1));
            color = FastColor.ARGB32.lerp(f, k1, l1);
        } else {
            color = Sheep.getColor(sheep.getColor());
        }

        SheepModel<Sheep> parentModel = ((SheepFurLayer) (Object) this).getParentModel();
        parentModel.copyPropertiesTo(this.model);
        this.model.prepareMobModel(sheep, limbSwing, limbSwingAmount, partialTicks);
        this.model.setupAnim(sheep, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        ResourceLocation furLocation = ResourceLocation.withDefaultNamespace("textures/entity/sheep/sheep_fur.png");
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(furLocation));
        this.model.renderToBuffer(
                poseStack,
                consumer,
                packedLight,
                LivingEntityRenderer.getOverlayCoords(sheep, 0.0F),
                (color & 0xFFFFFF) | (0x80 << 24)
        );
        ci.cancel();
    }
}
