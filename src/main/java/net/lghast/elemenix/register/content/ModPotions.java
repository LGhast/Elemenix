package net.lghast.elemenix.register.content;

import net.lghast.elemenix.Elemenics;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModPotions {
    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(Registries.POTION, Elemenics.MOD_ID);

    public static final DeferredHolder<Potion, Potion> PHASMA =
            POTIONS.register("phasma", () -> new Potion("phasma",
                    new MobEffectInstance(ModEffects.SEMIPHASM, 3600)));

    public static final DeferredHolder<Potion, Potion> PHASMA_LONG =
            POTIONS.register("phasma_long", () -> new Potion("phasma_long",
                    new MobEffectInstance(ModEffects.SEMIPHASM, 9600)));

    public static void register(IEventBus eventBus) {
        POTIONS.register(eventBus);
    }
}
