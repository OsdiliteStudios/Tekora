package net.osdilites.tekora.worlddata.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.osdilites.tekora.worldgen.microbe.Microbe;

import java.util.Map;
import java.util.stream.Collectors;

public record TekoraBiomeData(Map<Microbe, Float> microbeMap, float humidity, float windSpeed, float windSpeedStdev, int windiestTime, float temperatureVariance, int hottestTime, int coldestTime, float heatTransfer) {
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
                    Codec.FLOAT.fieldOf("humidity").forGetter(TekoraBiomeData::humidity),
                    Codec.FLOAT.fieldOf("wind_speed").forGetter(TekoraBiomeData::windSpeed),
                    Codec.FLOAT.fieldOf("wind_speed_stdev").forGetter(TekoraBiomeData::windSpeedStdev),
                    Codec.INT.fieldOf("windiest_time").forGetter(TekoraBiomeData::windiestTime),
                    Codec.FLOAT.fieldOf("temperature_variance").forGetter(TekoraBiomeData::temperatureVariance),
                    Codec.INT.fieldOf("hottest_time").forGetter(TekoraBiomeData::hottestTime),
                    Codec.INT.fieldOf("coldest_time").forGetter(TekoraBiomeData::coldestTime),
                    Codec.FLOAT.fieldOf("heat_transfer").forGetter(TekoraBiomeData::heatTransfer)
    ).apply(instance, TekoraBiomeData::new));
}
