package net.osdilites.tekora.block.entities.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;

public class TekoraDrainEntity extends AbstractTekoraFluidHolderEntity {
    public static final float DRAIN_DURABILITY = 1000.0f;

    public TekoraDrainEntity(BlockPos worldPosition, BlockState blockState, float chemResistance, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        super(TekoraBlockEntities.DRAIN.get(), worldPosition, blockState, chemResistance, false, maxTemp, heatCapacity, conductivity, calibrationConst,800);
        this.durability = DRAIN_DURABILITY;
    }

    public TekoraDrainEntity(BlockPos worldPosition, BlockState blockState) {
        this(worldPosition, blockState, 0.8f, 12.0f, 1.0f, 1.0f, 1.0f);
    }

    @Override
    public float getContactArea(Direction dir) {
        return dir.getAxis() == Direction.Axis.Y ? 1.0f : 0.6f;
    }
}
