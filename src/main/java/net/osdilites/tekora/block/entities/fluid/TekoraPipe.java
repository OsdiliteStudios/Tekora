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

public class TekoraPipe extends BaseEntityBlock {
    protected static final IntegerProperty EAST_FLOW = TekoraBlockStateProperties.EAST_FLOW;
    protected static final IntegerProperty WEST_FLOW = TekoraBlockStateProperties.WEST_FLOW;
    protected static final IntegerProperty NORTH_FLOW = TekoraBlockStateProperties.NORTH_FLOW;
    protected static final IntegerProperty SOUTH_FLOW = TekoraBlockStateProperties.SOUTH_FLOW;
    protected static final IntegerProperty UP_FLOW = TekoraBlockStateProperties.UP_FLOW;
    protected static final IntegerProperty DOWN_FLOW = TekoraBlockStateProperties.DOWN_FLOW;

    protected static final IntegerProperty DISREPAIR = TekoraBlockStateProperties.DISREPAIR;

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

    private final float chemResistance;
    private final boolean isPlastic;
    private final float maxTemp; // in Minecraft temperature units
    private final float heatCapacity;
    private final float conductivity;

    private TekoraPipe(Properties properties) {
        super(properties.noOcclusion().requiresCorrectToolForDrops());
        registerDefaultState(defaultBlockState().setValue(EAST_FLOW, 0).setValue(WEST_FLOW, 0)
                .setValue(NORTH_FLOW, 0).setValue(SOUTH_FLOW, 0)
                .setValue(UP_FLOW, 0).setValue(DOWN_FLOW, 0)
                .setValue(DISREPAIR, 0));
        this.chemResistance = 0.8f;
        this.isPlastic = false;
        this.maxTemp = 12.0f;
        this.heatCapacity = 1.0f;
        this.conductivity = 1.0f;
    }

    // here's the chemical coefficients for each metal
    //Copper 0.8
    //Steel 1.5
    //Brass 0.7
    //Aluminum 1.0
    //Titanium 0.1

    public TekoraPipe(String name, float chemResistance, boolean isPlastic, float maxTemp, float heatCapacity, float conductivity) {
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK.waxed().exposed()).noOcclusion().requiresCorrectToolForDrops()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Tekora.MODID, name))));
        registerDefaultState(defaultBlockState().setValue(EAST_FLOW, 0).setValue(WEST_FLOW, 0)
                .setValue(NORTH_FLOW, 0).setValue(SOUTH_FLOW, 0)
                .setValue(UP_FLOW, 0).setValue(DOWN_FLOW, 0)
                .setValue(DISREPAIR, 0));
        this.chemResistance = chemResistance;
        this.isPlastic = isPlastic;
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
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        changeState(level, state, pos);
    }

    @Override
    public void onNeighborChange(BlockState state, LevelReader level, BlockPos pos, BlockPos neighbor) {
        super.onNeighborChange(state, level, pos, neighbor);
        if (level instanceof Level world) changeState(world, state, pos);
    }

    private void changeState(Level level, BlockState state, BlockPos pos) {
        BlockEntity entity = level.getBlockEntity(pos);

        // boolean structure
        // [isEast, isWest, isAbove, isBelow, isNorth, isSouth]
        if (entity instanceof TekoraPipeEntity pipe) {
            BlockState newState = state;

            BlockState belowState = level.getBlockState(pos.below());
            if (belowState.is(this) && belowState.hasProperty(UP_FLOW) && level.getBlockEntity(pos.below()) instanceof TekoraPipeEntity testPipe) {
                newState = newState.setValue(DOWN_FLOW, 3);
                testPipe.addNeighbor(Direction.UP, pipe);
                pipe.addNeighbor(Direction.DOWN, testPipe);
            } else {
                newState = newState.setValue(DOWN_FLOW, 0);
                pipe.removeNeighbor(Direction.DOWN);
            }

            BlockState aboveState = level.getBlockState(pos.above());
            if (aboveState.is(this) && aboveState.hasProperty(DOWN_FLOW) && level.getBlockEntity(pos.above()) instanceof TekoraPipeEntity testPipe) {
                newState = newState.setValue(UP_FLOW, 3);
                testPipe.addNeighbor(Direction.DOWN, pipe);
                pipe.addNeighbor(Direction.UP, testPipe);
            } else {
                newState = newState.setValue(UP_FLOW, 0);
                pipe.removeNeighbor(Direction.UP);
            }

            BlockState northState = level.getBlockState(pos.north());
            if (northState.is(this) && northState.hasProperty(SOUTH_FLOW) && level.getBlockEntity(pos.north()) instanceof TekoraPipeEntity testPipe) {
                newState = newState.setValue(NORTH_FLOW, 3);
                testPipe.addNeighbor(Direction.SOUTH, pipe);
                pipe.addNeighbor(Direction.NORTH, testPipe);
            } else {
                newState = newState.setValue(NORTH_FLOW, 0);
                pipe.removeNeighbor(Direction.NORTH);
            }

            BlockState southState = level.getBlockState(pos.south());
            if (southState.is(this) && southState.hasProperty(NORTH_FLOW) && level.getBlockEntity(pos.south()) instanceof TekoraPipeEntity testPipe) {
                newState = newState.setValue(SOUTH_FLOW, 3);
                testPipe.addNeighbor(Direction.NORTH, pipe);
                pipe.addNeighbor(Direction.SOUTH, testPipe);
            } else {
                newState = newState.setValue(SOUTH_FLOW, 0);
                pipe.removeNeighbor(Direction.SOUTH);
            }

            BlockState eastState = level.getBlockState(pos.east());
            if (eastState.is(this) && eastState.hasProperty(WEST_FLOW) && level.getBlockEntity(pos.east()) instanceof TekoraPipeEntity testPipe) {
                newState = newState.setValue(EAST_FLOW, 3);
                testPipe.addNeighbor(Direction.WEST, pipe);
                pipe.addNeighbor(Direction.EAST, testPipe);
            } else {
                newState = newState.setValue(EAST_FLOW, 0);
                pipe.removeNeighbor(Direction.EAST);
            }

            BlockState westState = level.getBlockState(pos.west());
            if (westState.is(this) && westState.hasProperty(EAST_FLOW) && level.getBlockEntity(pos.west()) instanceof TekoraPipeEntity testPipe) {
                newState = newState.setValue(WEST_FLOW, 3);
                testPipe.addNeighbor(Direction.EAST, pipe);
                pipe.addNeighbor(Direction.WEST, testPipe);
            } else {
                newState = newState.setValue(WEST_FLOW, 0);
                pipe.removeNeighbor(Direction.WEST);
            }
            level.setBlock(pos, newState, 3);
        }
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(EAST_FLOW, 0).setValue(WEST_FLOW, 0)
                .setValue(NORTH_FLOW, 0).setValue(SOUTH_FLOW, 0)
                .setValue(UP_FLOW, 0).setValue(DOWN_FLOW, 0)
                .setValue(DISREPAIR, 0);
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
    public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
        super.destroy(level, pos, state);
        // todo, make it so that if fluid exists in the block entity, that would cause a lingering effect based on the effects of the fluid
        // todo, make it so the durability gets stored as an nbt value.
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new TekoraPipeEntity(blockPos, blockState, chemResistance, isPlastic, maxTemp, heatCapacity, conductivity);
    }

    @Override
    public @org.jetbrains.annotations.Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        return createTickerHelper(type, TekoraBlockEntities.PIPE.get(), (lvl, pos, state, block) -> block.tick(lvl, pos, state));
    }
}
