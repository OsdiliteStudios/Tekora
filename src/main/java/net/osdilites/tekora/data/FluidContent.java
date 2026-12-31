package net.osdilites.tekora.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.fluids.FluidStack;

public record FluidContent(FluidStack stack) {
    public static final Codec<FluidContent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FluidStack.CODEC.fieldOf("fluid").forGetter(FluidContent::stack)
    ).apply(instance, FluidContent::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidContent> STREAM_CODEC = StreamCodec.composite(
            FluidStack.STREAM_CODEC, FluidContent::stack,
            FluidContent::new
    );
}
