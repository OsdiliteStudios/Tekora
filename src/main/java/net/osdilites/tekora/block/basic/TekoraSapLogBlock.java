package net.osdilites.tekora.block.basic;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.osdilites.tekora.Tekora;

// sap. LaTeX is sap?
public class TekoraSapLogBlock extends RotatedPillarBlock {
    public static final BooleanProperty EXTRACTABLE = BooleanProperty.create("sappeable");
    
    public TekoraSapLogBlock(String pName) {
        super(BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LOG)
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Tekora.MODID, pName)))
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(EXTRACTABLE);
    }
}
