package net.lghast.elemenix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.config.ClientConfig;
import net.lghast.elemenix.register.content.ModEffects;
import net.lghast.elemenix.register.system.ModAttachments;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {
    @WrapOperation(
            method = "renderHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"),
            expect = 2
    )
    private void elemenix$semiphasmHand(ModelPart part, PoseStack poseStack, VertexConsumer consumer,
                                        int packedLight, int packedOverlay, Operation<Void> original,
                                        @Local(argsOnly = true) AbstractClientPlayer player,
                                        @Local(argsOnly = true) MultiBufferSource buffer) {
        if (ClientConfig.SEMIPHASM_TRANSLUCENCY.get()
                && (player.hasEffect(ModEffects.SEMIPHASM) || player.getData(ModAttachments.SEMIPHASM))) {
            part.render(poseStack, buffer.getBuffer(RenderType.entityTranslucent(player.getSkin().texture())),
                    packedLight, packedOverlay, (0x80 << 24) | (Palette.SOUL & 0xFFFFFF));
        } else {
            original.call(part, poseStack, consumer, packedLight, packedOverlay);
        }
    }
}
