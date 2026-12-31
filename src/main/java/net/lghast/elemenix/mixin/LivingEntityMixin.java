package net.lghast.elemenix.mixin;

import net.lghast.elemenix.config.CommonConfig;
import net.lghast.elemenix.register.content.ModEffects;
import net.lghast.elemenix.register.system.ModAttachments;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow
    public abstract boolean hasEffect(Holder<MobEffect> effect);

    @Inject(method = "isInWall", at = @At("HEAD"), cancellable = true)
    private void elemenix$semiphasmIsInWall(CallbackInfoReturnable<Boolean> cir) {
        if (CommonConfig.SEMIPHASM_SUFFOCATION_IMMUNITY.get() && this.hasEffect(ModEffects.SEMIPHASM)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "hasEffect(Lnet/minecraft/core/Holder;)Z", at = @At("HEAD"), cancellable = true)
    private void elemenix$semiphasmHasEffect(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
        if (CommonConfig.SEMIPHASM_SLOW_FALLING.get()
                && effect.is(MobEffects.SLOW_FALLING.unwrapKey().orElseThrow())
                && this.hasEffect(ModEffects.SEMIPHASM)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void elemenix$syncSemiphasm(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide) {
            return;
        }

        boolean active = self.hasEffect(ModEffects.SEMIPHASM);
        Boolean synced = self.getExistingDataOrNull(ModAttachments.SEMIPHASM);
        if (synced == null) {
            if (active) {
                self.setData(ModAttachments.SEMIPHASM, true);
            }
        } else if (synced != active) {
            self.setData(ModAttachments.SEMIPHASM, active);
        }
    }
}
