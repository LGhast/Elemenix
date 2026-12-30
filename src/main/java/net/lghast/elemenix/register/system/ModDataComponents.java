package net.lghast.elemenix.register.system;

import com.mojang.serialization.Codec;
import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.system.datacomponent.*;
import net.lghast.elemenix.common.system.datacomponent.ImitforgedAppearance;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Elemenics.MOD_ID);

    public static final Codec<ElemenicStorage> ELEMENIC_STORAGE_CODEC = ElemenicStorage.CODEC;

    public static final Codec<ItemMemories> MEMORY_DATA_CODEC = ItemMemories.CODEC;

    public static final Codec<Waxed> WAXED_CODEC = Waxed.CODEC;

    public static final Codec<UuidData> ANALYZER_UUID_CODEC = UuidData.CODEC;

    public static final Codec<UuidData> BOX_UUID_CODEC = UuidData.CODEC;

    public static final Codec<Style> STYLE_CODEC = Style.CODEC;

    public static final Codec<RemoteStorageBinding> REMOTE_STORAGE_BINDING_CODEC = RemoteStorageBinding.CODEC;

    public static final StreamCodec<RegistryFriendlyByteBuf, ElemenicStorage> ELEMENIC_STORAGE_STREAM_CODEC =
            StreamCodec.of(
                    (buf, storage) -> {
                        long[] elemenix = storage.elemenix();
                        for (int i = 0; i < 6; i++) {
                            buf.writeLong(elemenix[i]);
                        }
                    },
                    buf -> {
                        long[] array = new long[6];
                        for (int i = 0; i < 6; i++) {
                            array[i] = buf.readLong();
                        }
                        return new ElemenicStorage(array);
                    }
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemMemories> MEMORY_DATA_STREAM_CODEC =
            StreamCodec.composite(
                    ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()),
                    ItemMemories::memories,
                    ItemMemories::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, Waxed> WAXED_STREAM_CODEC =
            Waxed.STREAM_CODEC;

    public static final StreamCodec<RegistryFriendlyByteBuf, Style> STYLE_STREAM_CODEC =
            Style.STREAM_CODEC;

    public static final StreamCodec<RegistryFriendlyByteBuf, RemoteStorageBinding> REMOTE_STORAGE_BINDING_STREAM_CODEC =
            RemoteStorageBinding.STREAM_CODEC;

    public static final StreamCodec<RegistryFriendlyByteBuf, UuidData> ANALYZER_UUID_STREAM_CODEC =
            UuidData.STREAM_CODEC;

    public static final StreamCodec<RegistryFriendlyByteBuf, UuidData> BOX_UUID_STREAM_CODEC =
            UuidData.STREAM_CODEC;

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ElemenicStorage>> ELEMENIC_STORAGE =
            DATA_COMPONENTS.registerComponentType("elemenic_storage", builder ->
                    builder.persistent(ELEMENIC_STORAGE_CODEC)
                            .networkSynchronized(ELEMENIC_STORAGE_STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemMemories>> ITEM_MEMORIES =
            DATA_COMPONENTS.registerComponentType("memory_data", builder ->
                    builder.persistent(MEMORY_DATA_CODEC)
                            .networkSynchronized(MEMORY_DATA_STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PotionMemories>> POTION_MEMORIES =
            DATA_COMPONENTS.registerComponentType("potion_memory_data", builder ->
                    builder.persistent(PotionMemories.CODEC)
                            .networkSynchronized(PotionMemories.STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Waxed>> WAXED =
            DATA_COMPONENTS.registerComponentType("waxed", builder ->
                    builder.persistent(WAXED_CODEC)
                            .networkSynchronized(WAXED_STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UuidData>> ANALYZER_UUID =
            DATA_COMPONENTS.registerComponentType("analyzer_uuid", builder ->
                    builder.persistent(ANALYZER_UUID_CODEC)
                            .networkSynchronized(ANALYZER_UUID_STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UuidData>> BOX_UUID =
            DATA_COMPONENTS.registerComponentType("box_uuid", builder ->
                    builder.persistent(BOX_UUID_CODEC)
                            .networkSynchronized(BOX_UUID_STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Style>> STYLE =
            DATA_COMPONENTS.registerComponentType("style", builder ->
                    builder.persistent(STYLE_CODEC)
                            .networkSynchronized(STYLE_STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<RemoteStorageBinding>> REMOTE_STORAGE_BINDING =
            DATA_COMPONENTS.registerComponentType("remote_storage_binding", builder ->
                    builder.persistent(REMOTE_STORAGE_BINDING_CODEC)
                            .networkSynchronized(REMOTE_STORAGE_BINDING_STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> IMITFORGED_ORIGIN =
            DATA_COMPONENTS.registerComponentType("imitforged_origin", builder ->
                    builder.persistent(ResourceLocation.CODEC)
                            .networkSynchronized(ResourceLocation.STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ImitforgedAppearance>> IMITFORGED_APPEARANCE =
            DATA_COMPONENTS.registerComponentType("imitforged_appearance", builder ->
                    builder.persistent(ImitforgedAppearance.CODEC)
                            .networkSynchronized(ImitforgedAppearance.STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ComparatorCriterion>> COMPARATOR_CRITERION =
            DATA_COMPONENTS.registerComponentType("comparator_criterion", builder ->
                    builder.persistent(ComparatorCriterion.CODEC)
                            .networkSynchronized(ComparatorCriterion.STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MemorizerSlotLock>> STYLE_LOCK =
            DATA_COMPONENTS.registerComponentType("style_lock", builder ->
                    builder.persistent(MemorizerSlotLock.CODEC)
                            .networkSynchronized(MemorizerSlotLock.STREAM_CODEC)
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, Unit> UNIT_STREAM_CODEC = StreamCodec.unit(Unit.INSTANCE);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> DEVELOPER_MODE =
            DATA_COMPONENTS.registerComponentType("developer_mode", builder ->
                    builder.persistent(Unit.CODEC)
                            .networkSynchronized(UNIT_STREAM_CODEC)
            );

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}