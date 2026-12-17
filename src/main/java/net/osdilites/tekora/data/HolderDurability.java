package net.osdilites.tekora.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record HolderDurability(int durability) {
    public static final Codec<HolderDurability> CODEC = RecordCodecBuilder.create((
            instance) -> instance.group(
            Codec.INT.fieldOf("durability").forGetter(HolderDurability::durability)
    ).apply(instance, HolderDurability::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, HolderDurability> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, HolderDurability::durability,
            HolderDurability::new
    );
}
