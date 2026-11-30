package net.osdilites.tekora.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record Solutes(@NotNull Map<SoluteKey, Double> dataMap) {
    // TODO, optimize serialization?

    // unbounded map can't be serialized to a string to send to client, so have an intermediate record instead
    private record SoluteEntry(SoluteKey key, Double amt) {
        public static final Codec<SoluteEntry> CODEC = RecordCodecBuilder.create((
            instance) -> instance.group(
                SoluteKey.CODEC.fieldOf("key").forGetter(SoluteEntry::key),
                Codec.DOUBLE.fieldOf("amt").forGetter(SoluteEntry::amt)
            ).apply(instance, SoluteEntry::new)); 
    }

    public static final Codec<Solutes> CODEC = RecordCodecBuilder.create((
            instance) -> instance.group(
            // Codec.unboundedMap(SoluteKey.CODEC, Codec.DOUBLE).fieldOf("solutes").forGetter(Solutes::dataMap)
            SoluteEntry.CODEC.listOf().xmap(
                (entries) -> entries.stream().collect(Collectors.toMap(SoluteEntry::key, SoluteEntry::amt)), 
                (map) -> map.entrySet().stream().map((e) -> new SoluteEntry(e.getKey(), e.getValue())).toList()
            ).fieldOf("solutes").forGetter(Solutes::dataMap)
    ).apply(instance, Solutes::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Solutes> STREAM_CODEC =
            ByteBufCodecs.map(HashMap::new, SoluteKey.STREAM_CODEC, ByteBufCodecs.DOUBLE)
                    .map(Solutes::new, (Solutes s) -> (s.dataMap instanceof HashMap<SoluteKey,Double> ret ? ret : new HashMap<>(s.dataMap)));

    public Solutes removeKey(SoluteKey key) {
        dataMap.remove(key);
        return this;
    }

    public double overallCharge() {
        double charge = 0;
        for (SoluteKey key : dataMap.keySet()) {
            charge += key.charge() * dataMap.getOrDefault(key, 0.0);
        }
        return charge;
    }

    public Solutes addKey(SoluteKey key, double coeff) {
        dataMap.put(key, dataMap.containsKey(key) ? (dataMap.get(key) + coeff) : coeff);
        return this;
    }

    public void modifyKey(SoluteKey key, double coeff) {
        if (dataMap.containsKey(key)) {
            dataMap.put(key, coeff);
        }
    }

    public double getKey(SoluteKey key) {
        return dataMap.getOrDefault(key, 0.0d);
    }

    public static Solutes create() {
        return new Solutes(new HashMap<>());
    }

    public void modifyTooltip(List<Component> tooltip) {
        for (var entry : dataMap.entrySet()) {
            tooltip.add(Component.translatable("tekora.tooltip.data.chemical", entry.getKey().formula(), entry.getKey().charge(), entry.getValue()));
        }
    }

    public boolean hasAllKeys(Map<SoluteKey, Double> otherMap) {
        for (var key : otherMap.keySet()) {
            if (!this.dataMap.containsKey(key)) return false;
        }
        return true;
    }

    /// is other a subset of *this* set?
    public boolean hasAllKeys(Solutes other) {
        return this.dataMap().keySet().containsAll(other.dataMap().keySet());
    }
}
