package net.osdilites.tekora.block.entities.fluid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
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

public class TekoraPump extends AbstractTekoraFluidHolder {
    protected static final IntegerProperty EAST_FLOW = TekoraBlockStateProperties.EAST_FLOW;
    protected static final IntegerProperty WEST_FLOW = TekoraBlockStateProperties.WEST_FLOW;
    protected static final IntegerProperty NORTH_FLOW = TekoraBlockStateProperties.NORTH_FLOW;
    protected static final IntegerProperty SOUTH_FLOW = TekoraBlockStateProperties.SOUTH_FLOW;
    protected static final IntegerProperty UP_FLOW = TekoraBlockStateProperties.UP_FLOW;

    public static final MapCodec<TekoraPump> CODEC = simpleCodec(TekoraPump::new);

    private TekoraPump(Properties properties) {
        super(properties.noOcclusion().requiresCorrectToolForDrops());
        registerDefaultState(defaultBlockState().setValue(EAST_FLOW, 0).setValue(WEST_FLOW, 0)
                .setValue(NORTH_FLOW, 0).setValue(SOUTH_FLOW, 0)
                .setValue(UP_FLOW, 0));
    }

    public TekoraPump(String name, float chemResistance, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK.waxed().exposed()).noOcclusion().requiresCorrectToolForDrops()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Tekora.MODID, name))),
                chemResistance, false, maxTemp, heatCapacity, conductivity, calibrationConst);
        registerDefaultState(defaultBlockState().setValue(EAST_FLOW, 0).setValue(WEST_FLOW, 0)
                .setValue(NORTH_FLOW, 0).setValue(SOUTH_FLOW, 0)
                .setValue(UP_FLOW, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(EAST_FLOW);
        builder.add(WEST_FLOW);
        builder.add(NORTH_FLOW);
        builder.add(SOUTH_FLOW);
        builder.add(UP_FLOW);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new TekoraPumpEntity(blockPos, blockState, this.chemResistance, this.maxTemp, this.heatCapacity, this.conductivity, this.calibrationConst);
    }
}
