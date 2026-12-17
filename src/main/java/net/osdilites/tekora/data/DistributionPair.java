package net.osdilites.tekora.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record DistributionPair(String response, float multiplier, float anchor, float adjuster) {
    public static final Codec<DistributionPair> CODEC = RecordCodecBuilder.create((
            instance) -> instance.group(
            Codec.STRING.fieldOf("response").forGetter(DistributionPair::response),
            Codec.FLOAT.fieldOf("multiplier").forGetter(DistributionPair::multiplier),
            Codec.FLOAT.fieldOf("anchor").forGetter(DistributionPair::anchor),
            Codec.FLOAT.fieldOf("adjuster").forGetter(DistributionPair::adjuster)
    ).apply(instance, DistributionPair::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DistributionPair> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, DistributionPair::response,
            ByteBufCodecs.FLOAT, DistributionPair::multiplier,
            ByteBufCodecs.FLOAT, DistributionPair::anchor,
            ByteBufCodecs.FLOAT, DistributionPair::adjuster,
            DistributionPair::new
    );
}
