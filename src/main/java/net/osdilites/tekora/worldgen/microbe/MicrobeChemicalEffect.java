package net.osdilites.tekora.worldgen.microbe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.osdilites.tekora.util.DistributionPair;
import net.osdilites.tekora.data.SoluteKey;

public record MicrobeChemicalEffect(SoluteKey key, DistributionPair growth, DistributionPair decay) {
    public static final Codec<MicrobeChemicalEffect> CODEC = RecordCodecBuilder.create((
            instance) -> instance.group(
            SoluteKey.CODEC.fieldOf("chemical").forGetter(MicrobeChemicalEffect::key),
            DistributionPair.CODEC.fieldOf("growth").forGetter(MicrobeChemicalEffect::growth),
            DistributionPair.CODEC.fieldOf("decay").forGetter(MicrobeChemicalEffect::decay)
    ).apply(instance, MicrobeChemicalEffect::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MicrobeChemicalEffect> STREAM_CODEC = StreamCodec.composite(
            SoluteKey.STREAM_CODEC, MicrobeChemicalEffect::key,
            DistributionPair.STREAM_CODEC, MicrobeChemicalEffect::growth,
            DistributionPair.STREAM_CODEC, MicrobeChemicalEffect::decay,
            MicrobeChemicalEffect::new
    );
}
