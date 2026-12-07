package net.osdilites.tekora.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.references.BlockItemId;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.block.TekoraBlocks;

import java.util.concurrent.CompletableFuture;

public class TekoraBlockTagProvider extends BlockTagsProvider {
    public TekoraBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Tekora.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(TekoraBlocks.getKey(TekoraBlocks.STEEL_SHAFT.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.MECH_TOP.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.CUTTER.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.CRUSHER.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.MIXER.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.PRESS.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.PRINTER.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.KILN_FURNACE.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.BASIN.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.DEPOT.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.HAND_CRANK.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.TIN_ORE.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.SILVER_ORE.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.ZINC_ORE.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.SILVER_ORE.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.LEAD_ORE.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.PLATINUM_ORE.get()));

        tag(BlockTags.MINEABLE_WITH_AXE).add(TekoraBlocks.getKey(TekoraBlocks.HAND_CRANK.get()));

        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(TekoraBlocks.getKey(TekoraBlocks.STEEL_SHAFT.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.MECH_TOP.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.CUTTER.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.CRUSHER.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.MIXER.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.PRESS.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.PRINTER.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.KILN_FURNACE.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.BASIN.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.DEPOT.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.HAND_CRANK.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.TIN_ORE.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.ZINC_ORE.get()));

        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(TekoraBlocks.getKey(TekoraBlocks.LEAD_ORE.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.NICKEL_ORE.get()))
                .add(TekoraBlocks.getKey(TekoraBlocks.SILVER_ORE.get()));

        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(TekoraBlocks.getKey(TekoraBlocks.PLATINUM_ORE.get()));

        tag(BlockTags.LEAVES)
                .add(TekoraBlocks.getKey(TekoraBlocks.RUBBER_LEAVES.get()));
        tag(BlockTags.LOGS)
                .add(TekoraBlocks.getKey(TekoraBlocks.RUBBER_LOG.get()));
        tag(BlockTags.JUNGLE_LOGS)
                .add(TekoraBlocks.getKey(TekoraBlocks.RUBBER_LOG.get()));
        tag(BlockTags.OVERWORLD_NATURAL_LOGS)
                .add(TekoraBlocks.getKey(TekoraBlocks.RUBBER_LOG.get()));
        tag(BlockTags.FLOWER_POTS)
                .add(TekoraBlocks.getKey(TekoraBlocks.POTTED_RUBBER_SAPLING.get()));
    }
}
