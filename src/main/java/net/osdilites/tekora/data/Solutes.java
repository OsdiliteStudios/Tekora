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

    private boolean isLetterOrDigit(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
    }

    public void modifyTooltip(List<Component> tooltip) {
        for (var entry : dataMap.entrySet()) {
            int charge = entry.getKey().charge();
            String formula = entry.getKey().formula();
            StringBuilder newFormula = new StringBuilder();
            for (char c : formula.toCharArray()) {
                if (c >= '0' && c <= '9') {
                    newFormula.append(switch (c) {
                        case '1' -> '\u2081';
                        case '2' -> '\u2082';
                        case '3' -> '\u2083';
                        case '4' -> '\u2084';
                        case '5' -> '\u2085';
                        case '6' -> '\u2086';
                        case '7' -> '\u2087';
                        case '8' -> '\u2088';
                        case '9' -> '\u2089';
                        default -> '\u2080';
                    });
                } else {
                    newFormula.append(c);
                }
            }
            if (charge != 0) {
                StringBuilder num = new StringBuilder(charge > 0 ? "\u207A" : "\u207B");
                charge = Math.abs(charge);
                if (charge > 1) {
                    while (charge > 0) {
                        int temp = charge % 10;
                        num.insert(0, switch(temp) {
                            case 1 -> '\u00B9';
                            case 2 -> '\u00B2';
                            case 3 -> '\u00B3';
                            case 4 -> '\u2074';
                            case 5 -> '\u2075';
                            case 6 -> '\u2076';
                            case 7 -> '\u2077';
                            case 8 -> '\u2078';
                            case 9 -> '\u2079';
                            default -> '\u2070';
                        });
                        charge /= 10;
                    }
                }
                boolean alphaNum = formula.length() >= 2 && isLetterOrDigit(formula.charAt(1));
                if (formula.length() > 2 || alphaNum) {
                    newFormula.insert(0, '(');
                    newFormula.append(')');
                }
                newFormula.append(num);
            }
            tooltip.add(Component.translatable("tekora.tooltip.data.chemical", newFormula.toString(), entry.getValue()));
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
