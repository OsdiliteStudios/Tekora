package net.osdilites.tekora.block.entities.fluid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.block.TekoraBlockStateProperties;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;
import org.jspecify.annotations.Nullable;

public class TekoraPipe extends AbstractTekoraFluidHolder {

    public static final MapCodec<TekoraPipe> CODEC = simpleCodec(TekoraPipe::new);

    private static final VoxelShape CENTER = Block.box(5, 5, 5, 11, 11, 11);

    private static final VoxelShape EAST = Shapes.or(
            Block.box(8, 6, 6, 16, 10, 10),
            Block.box(14, 5, 5, 16, 11, 11)
    );

    private static final VoxelShape WEST = Shapes.or(
            Block.box(0, 6, 6, 8, 10, 10),
            Block.box(0, 5, 5, 2, 11, 11)
    );

    private static final VoxelShape NORTH = Shapes.or(
            Block.box(6, 6, 0, 10, 10, 8),
            Block.box(5, 5, 0, 11, 11, 2)
    );

    private static final VoxelShape SOUTH = Shapes.or(
            Block.box(6, 6, 8, 10, 10, 16),
            Block.box(5, 5, 14, 11, 11, 16)
    );

    private static final VoxelShape BELOW = Shapes.or(
            Block.box(6, 0, 6, 10, 8, 10),
            Block.box(5, 0, 5, 11, 2, 11)
    );

    private static final VoxelShape ABOVE = Shapes.or(
            Block.box(6, 8, 6, 10, 16, 10),
            Block.box(5, 14, 5, 11, 16, 11)
    );

    private static final VoxelShape[] SHAPES = shapes();

    private static VoxelShape[] shapes() {
        VoxelShape[] shapes = new VoxelShape[64];
        for (int a = 0; a < 2; a++) {
            VoxelShape joined = a == 0 ? CENTER : EAST;
            for (int b = 0; b < 2; b++) {
                VoxelShape joined1 = b == 0 ? joined : Shapes.or(joined, WEST);
                for (int c = 0; c < 2; c++) {
                    VoxelShape joined2 = c == 0 ? joined1 : Shapes.or(joined1, BELOW);
                    for (int d = 0; d < 2; d++) {
                        VoxelShape joined3 = d == 0 ? joined2 : Shapes.or(joined2, ABOVE);
                        for (int e = 0; e < 2; e++) {
                            VoxelShape joined4 = e == 0 ? joined3 : Shapes.or(joined3, NORTH);
                            for (int f = 0; f < 2; f++) {
                                int val = f + (e << 1) + (d << 2) + (c << 3) + (b << 4) + (a << 5);
                                shapes[val] = f == 0 ? joined4 : Shapes.or(joined4, SOUTH);
                            }
                        }
                    }
                }
            }
        }
        // boolean structure
        // [isEast, isWest, isAbove, isBelow, isNorth, isSouth]
        return shapes;
    }

    private TekoraPipe(Properties properties) {
        super(properties.noOcclusion().requiresCorrectToolForDrops(), 0.8f, false, 12.0f, 1.0f, 1.0f, 1.0f);
        registerDefaultState(defaultBlockState().setValue(EAST_FLOW, 0).setValue(WEST_FLOW, 0)
                .setValue(NORTH_FLOW, 0).setValue(SOUTH_FLOW, 0)
                .setValue(UP_FLOW, 0).setValue(DOWN_FLOW, 0));
    }

    public TekoraPipe(String name, float chemResistance, boolean isPlastic, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK.waxed().exposed()).noOcclusion().requiresCorrectToolForDrops()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Tekora.MODID, name))),
                chemResistance, isPlastic, maxTemp, heatCapacity, conductivity, calibrationConst);
        registerDefaultState(defaultBlockState().setValue(EAST_FLOW, 0).setValue(WEST_FLOW, 0)
                .setValue(NORTH_FLOW, 0).setValue(SOUTH_FLOW, 0)
                .setValue(UP_FLOW, 0).setValue(DOWN_FLOW, 0));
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
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(EAST_FLOW, 0).setValue(WEST_FLOW, 0)
                .setValue(NORTH_FLOW, 0).setValue(SOUTH_FLOW, 0)
                .setValue(UP_FLOW, 0).setValue(DOWN_FLOW, 0);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int connection = 0;
        if (state.hasProperty(EAST_FLOW) && state.getValue(EAST_FLOW) > 0) {
            connection |= 0b100000;
        }
        if (state.hasProperty(WEST_FLOW) && state.getValue(WEST_FLOW) > 0) {
            connection |= 0b010000;
        }
        if (state.hasProperty(UP_FLOW) && state.getValue(UP_FLOW) > 0) {
            connection |= 0b001000;
        }
        if (state.hasProperty(DOWN_FLOW) && state.getValue(DOWN_FLOW) > 0) {
            connection |= 0b000100;
        }
        if (state.hasProperty(NORTH_FLOW) && state.getValue(NORTH_FLOW) > 0) {
            connection |= 0b000010;
        }
        if (state.hasProperty(SOUTH_FLOW) && state.getValue(SOUTH_FLOW) > 0) {
            connection |= 0b000001;
        }
        return SHAPES[connection];
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new TekoraPipeEntity(blockPos, blockState, chemResistance, isPlastic, maxTemp, heatCapacity, conductivity, this.calibrationConst);
    }

    @Override
    public @org.jetbrains.annotations.Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        return createTickerHelper(type, TekoraBlockEntities.PIPE.get(), (lvl, pos, state, block) -> block.tick(lvl, pos, state));
    }
}
