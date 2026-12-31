package net.lghast.elemenix.register.system;

import com.mojang.serialization.Codec;
import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.system.attachment.RegistrarCollection;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Elemenics.MOD_ID);

    public static final Supplier<AttachmentType<RegistrarCollection>> REGISTRAR_COLLECTION = ATTACHMENTS.register(
            "registrar_collection",
            () -> AttachmentType.builder(RegistrarCollection::empty)
                    .serialize(RegistrarCollection.CODEC)
                    .copyOnDeath()
                    .build()
    );

    public static final Supplier<AttachmentType<Boolean>> PREDECESSORS_BEQUEST_GRANTED = ATTACHMENTS.register(
            "predecessors_bequest_granted",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .copyOnDeath()
                    .build()
    );

    public static final Supplier<AttachmentType<Boolean>> SEMIPHASM = ATTACHMENTS.register(
            "semiphasm",
            () -> AttachmentType.builder(() -> false)
                    .sync(ByteBufCodecs.BOOL)
                    .build()
    );

    public static void register(IEventBus eventBus) {
        ATTACHMENTS.register(eventBus);
    }
}
