package net.osdilites.tekora.block.basic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.block.TekoraBlockStateProperties;
import net.osdilites.tekora.item.TekoraItems;
import net.neoforged.neoforge.common.CommonHooks;

// thank you once again Kaupenjoe! He's HIM.
public class TekoraSapLogBlock extends RotatedPillarBlock {
    protected static final BooleanProperty EXTRACTABLE = TekoraBlockStateProperties.EXTRACTABLE;
    
    public TekoraSapLogBlock(String pName) {
        super(BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LOG)
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Tekora.MODID, pName)))
        );
        this.registerDefaultState(stateDefinition.any().setValue(EXTRACTABLE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(EXTRACTABLE);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(EXTRACTABLE);
    }

    // todo, check if the log is connected to a rubber log, jungle log, or any dirt/grass block before "leaking"
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean extractable = state.getValue(EXTRACTABLE);
        boolean canLeak = CommonHooks.canCropGrow(level, pos, state, random.nextInt(5) == 0);
        if (!extractable && canLeak) {
            BlockState newState = state.setValue(EXTRACTABLE, true);
            level.setBlock(pos, newState, Block.UPDATE_CLIENTS);
            CommonHooks.fireCropGrowPost(level, pos, state);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(newState));
        }
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(TekoraItems.RAW_LATEX.get());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        Boolean extractable = state.getValue(EXTRACTABLE);
        if (extractable) {
            int randomCount = 2 + level.getRandom().nextInt(2);
            Block.popResource(level, pos, new ItemStack(TekoraItems.RAW_LATEX.get(), randomCount));
            BlockState newState = state.setValue(EXTRACTABLE, false);
            level.setBlock(pos, newState, Block.UPDATE_CLIENTS);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }
}
