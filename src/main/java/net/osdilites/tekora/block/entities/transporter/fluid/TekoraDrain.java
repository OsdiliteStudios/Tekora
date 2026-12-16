package net.osdilites.tekora.block.entities.transporter.fluid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.block.TekoraBlockStateProperties;
import org.jspecify.annotations.Nullable;

public class TekoraDrain extends BaseEntityBlock {
    protected static final IntegerProperty EAST_FLOW = TekoraBlockStateProperties.EAST_FLOW;
    protected static final IntegerProperty WEST_FLOW = TekoraBlockStateProperties.WEST_FLOW;
    protected static final IntegerProperty NORTH_FLOW = TekoraBlockStateProperties.NORTH_FLOW;
    protected static final IntegerProperty SOUTH_FLOW = TekoraBlockStateProperties.SOUTH_FLOW;
    protected static final IntegerProperty UP_FLOW = TekoraBlockStateProperties.UP_FLOW;
    protected static final IntegerProperty DOWN_FLOW = TekoraBlockStateProperties.DOWN_FLOW;
    protected static final IntegerProperty DISREPAIR = TekoraBlockStateProperties.DISREPAIR;

    public static final MapCodec<TekoraDrain> CODEC = simpleCodec(TekoraDrain::new);

    private final float chemResistance;
    private final float maxTemp; // in Minecraft temperature units
    private final float heatCapacity;
    private final float conductivity;

    private TekoraDrain(Properties properties) {
        super(properties);
        this.chemResistance = 0.8f;
        this.maxTemp = 12.0f;
        this.heatCapacity = 1.0f;
        this.conductivity = 1.0f;
    }

    public TekoraDrain(String name, float chemResistance, float maxTemp, float heatCapacity, float conductivity) {
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK.waxed().exposed()).noOcclusion().requiresCorrectToolForDrops()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Tekora.MODID, name))));
        registerDefaultState(defaultBlockState().setValue(EAST_FLOW, 0).setValue(WEST_FLOW, 0)
                .setValue(NORTH_FLOW, 0).setValue(SOUTH_FLOW, 0)
                .setValue(UP_FLOW, 0).setValue(DOWN_FLOW, 0)
                .setValue(DISREPAIR, 0));
        this.chemResistance = chemResistance;
        this.maxTemp = maxTemp;
        this.heatCapacity = heatCapacity;
        this.conductivity = conductivity;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(EAST_FLOW);
        builder.add(WEST_FLOW);
        builder.add(NORTH_FLOW);
        builder.add(SOUTH_FLOW);
        builder.add(UP_FLOW);
        builder.add(DOWN_FLOW);
        builder.add(DISREPAIR);
    }


    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new TekoraDrainEntity(blockPos, blockState, this.chemResistance, this.maxTemp, this.heatCapacity, this.conductivity);
    }
}
