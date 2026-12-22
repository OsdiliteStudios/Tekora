package net.osdilites.tekora.block.entities.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.osdilites.tekora.block.TekoraBlockStateProperties;
import org.jspecify.annotations.Nullable;
import net.osdilites.tekora.item.typical.WrenchItem;

public abstract class AbstractTekoraFluidHolder extends BaseEntityBlock {
    // these variables are for subclasses, making the code easier to communicate and thus not registered in the abstract holder
    protected static final IntegerProperty EAST_FLOW = TekoraBlockStateProperties.EAST_FLOW;
    protected static final IntegerProperty WEST_FLOW = TekoraBlockStateProperties.WEST_FLOW;
    protected static final IntegerProperty NORTH_FLOW = TekoraBlockStateProperties.NORTH_FLOW;
    protected static final IntegerProperty SOUTH_FLOW = TekoraBlockStateProperties.SOUTH_FLOW;
    protected static final IntegerProperty UP_FLOW = TekoraBlockStateProperties.UP_FLOW;
    protected static final IntegerProperty DOWN_FLOW = TekoraBlockStateProperties.DOWN_FLOW;

    // property that is registered in the abstract holder.
    protected static final IntegerProperty DISREPAIR = TekoraBlockStateProperties.DISREPAIR;

    protected final float chemResistance;
    protected final boolean isPlastic;
    protected final float maxTemp; // in Minecraft temperature units
    protected final float heatCapacity;
    protected final float conductivity;
    protected final float calibrationConst;

    // here's the chemical coefficients for each metal
    //Copper 0.8
    //Steel 1.5
    //Brass 0.7
    //Aluminum 1.0
    //Titanium 0.1
    protected AbstractTekoraFluidHolder(Properties properties) {
        this(properties, 0.8f, false, 12.0f, 1.0f, 1.0f, 1.0f);
    }

    protected AbstractTekoraFluidHolder(Properties properties, float chemResistance, boolean isPlastic, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(DISREPAIR, 3));
        this.chemResistance = chemResistance;
        this.isPlastic = isPlastic;
        this.maxTemp = maxTemp;
        this.heatCapacity = heatCapacity;
        this.conductivity = conductivity;
        this.calibrationConst = calibrationConst;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DISREPAIR);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(DISREPAIR, 3);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        changeState(level, state, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (level instanceof Level world) changeState(world, state, pos);
    }

    protected void changeState(Level level, BlockState state, BlockPos pos) {
        BlockState nState = state;
        if (state.hasProperty(DOWN_FLOW)) {
            BlockState belowState = level.getBlockState(pos.below());
            nState = nState.setValue(DOWN_FLOW, belowState.hasProperty(UP_FLOW) ? 3 : 0);
        }
        if (state.hasProperty(UP_FLOW)) {
            BlockState aboveState = level.getBlockState(pos.above());
            nState = nState.setValue(UP_FLOW, aboveState.hasProperty(DOWN_FLOW) ? 3 : 0);
        }
        if (state.hasProperty(NORTH_FLOW)) {
            BlockState northState = level.getBlockState(pos.north());
            nState = nState.setValue(NORTH_FLOW, northState.hasProperty(SOUTH_FLOW) ? 3 : 0);
        }
        if (state.hasProperty(SOUTH_FLOW)) {
            BlockState southState = level.getBlockState(pos.south());
            nState = nState.setValue(SOUTH_FLOW, southState.hasProperty(NORTH_FLOW) ? 3 : 0);
        }
        if (state.hasProperty(EAST_FLOW)) {
            BlockState eastState = level.getBlockState(pos.east());
            nState = nState.setValue(EAST_FLOW, eastState.hasProperty(WEST_FLOW) ? 3 : 0);
        }
        if (state.hasProperty(WEST_FLOW)) {
            BlockState westState = level.getBlockState(pos.west());
            nState = nState.setValue(WEST_FLOW, westState.hasProperty(EAST_FLOW) ? 3 : 0);
        }

        if (!state.equals(nState)) {
            level.setBlock(pos, nState, 3);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (itemStack.getItem() instanceof WrenchItem && level.getBlockEntity(pos) instanceof AbstractTekoraFluidHolderEntity holder) {
            boolean interaction = holder.applyWrench(hitResult.getDirection().getOpposite()); // todo, make sure the direction works
            if (interaction) {
                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.CONSUME;
            }
        }
        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
        // todo test the code out
        if (level instanceof ServerLevel srvLvl) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof AbstractTekoraFluidHolderEntity holder) {
                holder.effectEnvironment(srvLvl, pos, state);
            }
        }
        super.destroy(level, pos, state);
    }
}
