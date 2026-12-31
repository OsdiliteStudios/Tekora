package net.osdilites.tekora.data;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.osdilites.tekora.Tekora;

public class TekoraComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Tekora.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Partners>> PARTNERS =
            COMPONENTS.register("partners", () -> DataComponentType.<Partners>builder()
                    .persistent(Partners.CODEC)
                    .networkSynchronized(Partners.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ManuscriptComponent>> MANUSCRIPT_ID =
            COMPONENTS.register("manuscript_id", () -> DataComponentType.<ManuscriptComponent>builder()
                    .persistent(ManuscriptComponent.CODEC)
                    .networkSynchronized(ManuscriptComponent.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<HolderDurability>> HOLDER_DURABILITY =
            COMPONENTS.register("holder_durability", () -> DataComponentType.<HolderDurability>builder()
                    .persistent(HolderDurability.CODEC)
                    .networkSynchronized(HolderDurability.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Solutes>> SOLUTES_LIST =
            COMPONENTS.register("solutes", () -> DataComponentType.<Solutes>builder()
                    .persistent(Solutes.CODEC)
                    .networkSynchronized(Solutes.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> TEMPERATURE =
            COMPONENTS.register("temperature", () -> DataComponentType.<Float>builder()
                    .persistent(Codec.FLOAT.orElse(300.0f))
                    .networkSynchronized(ByteBufCodecs.FLOAT)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FluidContent>> FLUID =
            COMPONENTS.register("fluid", () -> DataComponentType.<FluidContent>builder()
                    .persistent(FluidContent.CODEC)
                    .networkSynchronized(FluidContent.STREAM_CODEC)
                    .build());

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}
