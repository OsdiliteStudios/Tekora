package net.osdilites.tekora.worlddata.biome;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.resource.ListenerKey;
import net.osdilites.tekora.Tekora;

import java.util.HashMap;
import java.util.Map;

public class TekoraBiomeDataLoader extends SimpleJsonResourceReloadListener<TekoraBiomeData> {
    public static final TekoraBiomeDataLoader INSTANCE = new TekoraBiomeDataLoader();
    private final Map<Identifier, TekoraBiomeData> values = new HashMap<>();

    private static final TekoraBiomeData DEFAULT = new TekoraBiomeData(Map.of(), 0.0f, 0.0f, 0.0f, 0, 0.0f, 0, 0, 0.01f);

    public static final Identifier ID = Identifier.fromNamespaceAndPath(Tekora.MODID, "biome_data");
    public static final ListenerKey<TekoraBiomeDataLoader> LISTENER_KEY = ListenerKey.create(ID);

    private TekoraBiomeDataLoader() {
        super(TekoraBiomeData.CODEC, FileToIdConverter.json("biome_data"));
    }

    @Override
    protected void apply(Map<Identifier, TekoraBiomeData> preparations, ResourceManager manager, ProfilerFiller profiler) {
        values.clear();
        values.putAll(preparations);
    }

    public static TekoraBiomeData get(Level level) {
        if (!(level instanceof ServerLevel serverLevel))
            return DEFAULT;

        Identifier id = level.dimension().identifier();
        TekoraBiomeDataLoader loader = serverLevel.getServer()
                .getServerResources()
                .managers()
                .getListener(LISTENER_KEY);

        return loader.values.getOrDefault(id, DEFAULT);
    }
}
