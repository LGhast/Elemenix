package net.lghast.elemenix.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.config.ClientConfig;
import net.lghast.elemenix.register.content.ModEffects;
import net.lghast.elemenix.register.system.ModAttachments;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @ModifyConstant(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            constant = @Constant(intValue = -1)
    )
    private int elemenix$semiphasmRenderColor(int color, @Local(argsOnly = true) LivingEntity entity) {
        if (color == -1 && this.elemenix$hasSemiphasm(entity)) {
            return (0x80 << 24) | (Palette.SOUL & 0xFFFFFF);
        }
        return color;
    }

    @Inject(method = "getRenderType", at = @At("RETURN"), cancellable = true)
    private void elemenix$semiphasmRenderType(LivingEntity entity, boolean bodyVisible,
                                               boolean translucent, boolean glowing,
                                               CallbackInfoReturnable<RenderType> cir) {
        if (bodyVisible && this.elemenix$hasSemiphasm(entity)) {
            cir.setReturnValue(RenderType.entityTranslucent(this.elemenix$getTextureLocation(entity)));
        }
    }

    @Unique
    private boolean elemenix$hasSemiphasm(LivingEntity entity) {
        return ClientConfig.SEMIPHASM_TRANSLUCENCY.get()
                && (entity.hasEffect(ModEffects.SEMIPHASM) || entity.getData(ModAttachments.SEMIPHASM));
    }

    @Unique
    @SuppressWarnings("unchecked")
    private ResourceLocation elemenix$getTextureLocation(LivingEntity entity) {
        return ((EntityRenderer<LivingEntity>) (Object) this).getTextureLocation(entity);
    }
}
