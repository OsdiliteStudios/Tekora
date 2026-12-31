package net.osdilites.tekora.worldgen.microbe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.osdilites.tekora.util.DistributionPair;

import java.util.List;

public record Microbe(String name, List<MicrobeChemicalEffect> effects, DistributionPair temperature, DistributionPair brightness, float maxGrowthRate, float maxDecayRate) {
    public static final Codec<Microbe> CODEC = RecordCodecBuilder.create((
            instance) -> instance.group(
            Codec.STRING.fieldOf("name").forGetter(Microbe::name),
            Codec.list(MicrobeChemicalEffect.CODEC).fieldOf("effects").forGetter(Microbe::effects),
            DistributionPair.CODEC.fieldOf("temperature").forGetter(Microbe::temperature),
            DistributionPair.CODEC.fieldOf("brightness").forGetter(Microbe::brightness),
            Codec.FLOAT.fieldOf("max_growth_rate").forGetter(Microbe::maxGrowthRate),
            Codec.FLOAT.fieldOf("max_decay_rate").forGetter(Microbe::maxDecayRate)
    ).apply(instance, Microbe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Microbe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Microbe::name,
            MicrobeChemicalEffect.STREAM_CODEC.apply(ByteBufCodecs.list()), Microbe::effects,
            DistributionPair.STREAM_CODEC, Microbe::temperature,
            DistributionPair.STREAM_CODEC, Microbe::brightness,
            ByteBufCodecs.FLOAT, Microbe::maxGrowthRate,
            ByteBufCodecs.FLOAT, Microbe::maxDecayRate,
            Microbe::new
    );
}
