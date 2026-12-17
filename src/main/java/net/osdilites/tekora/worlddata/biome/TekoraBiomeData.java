package net.osdilites.tekora.worlddata.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.osdilites.tekora.data.Microbe;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public record TekoraBiomeData(Map<Microbe, Float> microbeMap, float humidity) {
    private record MicrobeEntry(Microbe microbe, float percentage) {
        public static final Codec<MicrobeEntry> CODEC = RecordCodecBuilder.create((
                instance) -> instance.group(
                Microbe.CODEC.fieldOf("microbe").forGetter(MicrobeEntry::microbe),
                Codec.FLOAT.fieldOf("percentage").forGetter(MicrobeEntry::percentage)
        ).apply(instance, MicrobeEntry::new));
    }

    public static final Codec<TekoraBiomeData> CODEC = RecordCodecBuilder.create(
            (instance) -> instance.group(
                MicrobeEntry.CODEC.listOf().xmap(
                        (entries) -> entries.stream().collect(Collectors.toMap(MicrobeEntry::microbe, MicrobeEntry::percentage)),
                        (map) -> map.entrySet().stream().map((e) -> new MicrobeEntry(e.getKey(), e.getValue())).toList()
                ).fieldOf("solutes").forGetter(TekoraBiomeData::microbeMap),
                Codec.FLOAT.fieldOf("humidity").forGetter(TekoraBiomeData::humidity)
    ).apply(instance, TekoraBiomeData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TekoraBiomeData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, Microbe.STREAM_CODEC, ByteBufCodecs.FLOAT), TekoraBiomeData::microbeMap,
            ByteBufCodecs.FLOAT, TekoraBiomeData::humidity,
            TekoraBiomeData::new
    );
}
