package net.osdilites.tekora.block.entities.fluid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.block.TekoraBlockStateProperties;
import org.jspecify.annotations.Nullable;

public class TekoraDrain extends AbstractTekoraFluidHolder {
    protected static final IntegerProperty DOWN_FLOW = TekoraBlockStateProperties.DOWN_FLOW;

    public static final MapCodec<TekoraDrain> CODEC = simpleCodec(TekoraDrain::new);

    private final float chemResistance;
    private final float maxTemp; // in Minecraft temperature units
    private final float heatCapacity;
    private final float conductivity;

    private TekoraDrain(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(DOWN_FLOW, 0));
        this.chemResistance = 0.8f;
        this.maxTemp = 12.0f;
        this.heatCapacity = 1.0f;
        this.conductivity = 1.0f;
    }

    public TekoraDrain(String name, float chemResistance, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK.waxed().exposed()).noOcclusion().requiresCorrectToolForDrops()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Tekora.MODID, name))),
                chemResistance, false, maxTemp, heatCapacity, conductivity, calibrationConst);
        registerDefaultState(defaultBlockState().setValue(DOWN_FLOW, 0));
        this.chemResistance = chemResistance;
        this.maxTemp = maxTemp;
        this.heatCapacity = heatCapacity;
        this.conductivity = conductivity;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof TekoraDrainEntity drain) {
                player.openMenu(new SimpleMenuProvider(drain, drain.getDisplayName()), pos);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        // todo, test if right clicking with a bucket would fill the drain up.
        if (!level.isClientSide()) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof TekoraDrainEntity drain) {
                ItemStack newStack = drain.fillWithFluid(player, itemStack);
                player.setItemInHand(hand, newStack);
            }
        }

        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DOWN_FLOW);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new TekoraDrainEntity(blockPos, blockState, this.chemResistance, this.maxTemp, this.heatCapacity, this.conductivity, this.calibrationConst);
    }
}
