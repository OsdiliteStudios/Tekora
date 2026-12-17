package net.osdilites.tekora.worlddata.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.osdilites.tekora.data.SoluteKey;

import java.util.Map;

public record TekoraDimensionData(Map<SoluteKey, Float> atmosphere, SoluteKey humidityCompound, float pressure, float heatTransfer, float gravity) {
    public static final Codec<TekoraDimensionData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(SoluteKey.CODEC, Codec.FLOAT)
                    .optionalFieldOf("atmosphere", Map.of()).forGetter(TekoraDimensionData::atmosphere),
            SoluteKey.CODEC.optionalFieldOf("humidity_compound", SoluteKey.WATER).forGetter(TekoraDimensionData::humidityCompound),
            Codec.FLOAT.optionalFieldOf("pressure", 1.01325f).forGetter(TekoraDimensionData::pressure),
            Codec.FLOAT.optionalFieldOf("heat_transfer", 0.01f).forGetter(TekoraDimensionData::heatTransfer),
            Codec.FLOAT.optionalFieldOf("gravity", 9.80665f).forGetter(TekoraDimensionData::gravity)
    ).apply(instance, TekoraDimensionData::new));

    public static final Map<SoluteKey, Float> EARTH_ATMOSPHERE = Map.of(
            SoluteKey.NITROGEN, 0.780772638f,
            SoluteKey.OXYGEN, 0.209500000f,
            SoluteKey.ARGON, 0.009300000f,
            SoluteKey.CO2, 0.000400000f,
            SoluteKey.NEON, 0.000018182f,
            SoluteKey.HELIUM, 0.000005240f,
            SoluteKey.METHANE, 0.000001920f,
            SoluteKey.KRYPTON, 0.000001140f,
            SoluteKey.HYDROGEN, 0.000000550f,
            SoluteKey.N2O, 0.000000330f
    );

    public static final Map<SoluteKey, Float> NETHER_ATMOSPHERE = Map.of(
            SoluteKey.NITROGEN, 0.6900f,
            SoluteKey.OXYGEN, 0.1800f,
            SoluteKey.CO2, 0.0500f,
            SoluteKey.WATER, 0.0250f,
            SoluteKey.ARGON, 0.0250f,
            SoluteKey.SO2, 0.0150f,
            SoluteKey.H2S, 0.0080f,
            SoluteKey.METHANE, 0.0050f,
            SoluteKey.KRYPTON, 0.0015f,
            SoluteKey.XENON, 0.0005f
    );

    public static final Map<SoluteKey, Float> END_ATMOSPHERE = Map.of(
            SoluteKey.NITROGEN, 0.7000f,
            SoluteKey.OXYGEN, 0.1800f,
            SoluteKey.ARGON, 0f,
            SoluteKey.CO2, 0.0400f,
            SoluteKey.WATER, 0.0200f,
            SoluteKey.HELIUM, 0.0150f,
            SoluteKey.HYDROGEN, 0.0100f,
            SoluteKey.METHANE, 0.0050f,
            SoluteKey.AMMONIA, 0.0050f,
            SoluteKey.NEON, 0.0050f
    );
}
