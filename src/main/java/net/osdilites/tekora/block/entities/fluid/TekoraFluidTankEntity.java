package net.osdilites.tekora.block.entities.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;

public class TekoraFluidTankEntity extends AbstractTekoraFluidHolderEntity {
    public TekoraFluidTankEntity(BlockPos worldPosition, BlockState blockState, float chemResistance, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        super(TekoraBlockEntities.FLUID_TANK.get(), worldPosition, blockState, chemResistance, false, maxTemp, heatCapacity, conductivity, calibrationConst, 1000);
    }

    public TekoraFluidTankEntity(BlockPos worldPosition, BlockState blockState) {
        this(worldPosition, blockState, 0.8f, 12.0f, 1.0f, 1.0f, 1.0f);
    }

    @Override
    public float getContactArea(Direction dir) {
        return 1.0f;
    }
}
