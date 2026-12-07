package net.osdilites.tekora.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.osdilites.tekora.block.TekoraBlocks;
import net.osdilites.tekora.util.UtilFunctions;

import java.util.concurrent.CompletableFuture;

public class TekoraDatamapProvider extends DataMapProvider {
    protected TekoraDatamapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        // todo, add content as needed

        this.builder(NeoForgeDataMaps.COMPOSTABLES)
            .add(UtilFunctions.getBlockAsItemKey(TekoraBlocks.RUBBER_LEAVES.get()), 
                new Compostable(0.3f), false)
            .add(UtilFunctions.getBlockAsItemKey(TekoraBlocks.RUBBER_SAPLING.get()),
                new Compostable(0.3f), false);
    }
}
