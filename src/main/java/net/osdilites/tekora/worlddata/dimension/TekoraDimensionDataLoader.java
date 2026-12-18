package net.osdilites.tekora.worlddata.dimension;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.resource.ListenerKey;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.data.SoluteKey;

import java.util.HashMap;
import java.util.Map;

public class TekoraDimensionDataLoader extends SimpleJsonResourceReloadListener<TekoraDimensionData> {
    public static final TekoraDimensionDataLoader INSTANCE = new TekoraDimensionDataLoader();
    private final Map<Identifier, TekoraDimensionData> values = new HashMap<>();

    private static final TekoraDimensionData DEFAULT = new TekoraDimensionData(TekoraDimensionData.EARTH_ATMOSPHERE, SoluteKey.WATER, 1.01325f, 9.80665f, 1.0f, 24000);
    private static final TekoraDimensionData NETHER_DEFAULT = new TekoraDimensionData(TekoraDimensionData.NETHER_ATMOSPHERE, SoluteKey.WATER, 2.0f, 9.80665f, 1.0f, 0);
    private static final TekoraDimensionData END_DEFAULT = new TekoraDimensionData(TekoraDimensionData.END_ATMOSPHERE, SoluteKey.VACUUM, 0.5f, 9.80665f, 1.0f, 0);


    public static final Identifier ID = Identifier.fromNamespaceAndPath(Tekora.MODID, "dimension_data");
    public static final ListenerKey<TekoraDimensionDataLoader> LISTENER_KEY = ListenerKey.create(ID);

    private TekoraDimensionDataLoader() {
        super(TekoraDimensionData.CODEC, FileToIdConverter.json("dimension_data"));
    }

    @Override
    protected void apply(Map<Identifier, TekoraDimensionData> preparations, ResourceManager manager, ProfilerFiller profiler) {
        values.clear();
        values.putAll(preparations);
    }

    public static TekoraDimensionData get(Level level) {
        if (!(level instanceof ServerLevel serverLevel))
            return DEFAULT;

        Identifier id = level.dimension().identifier();
        TekoraDimensionDataLoader loader = serverLevel.getServer()
                .getServerResources()
                .managers()
                .getListener(LISTENER_KEY);

        return loader.values.getOrDefault(id, switch (id.toString()) {
            case "minecraft:the_nether" -> NETHER_DEFAULT;
            case "minecraft:the_end" -> END_DEFAULT;
            default -> DEFAULT;
        });
    }
}
