package net.osdilites.tekora.block.entities.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.osdilites.tekora.block.entities.IHeatSensitive;

public class TekoraPumpEntity extends BlockEntity implements IHeatSensitive, IFluidContainer {
    public TekoraPumpEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    @Override
    public float getHeatCapacity() {
        return 0;
    }

    @Override
    public float getConductivity() {
        return 0;
    }

    @Override
    public float getContactArea(Direction dir) {
        return 0;
    }

    @Override
    public float getTemperature() {
        return 0;
    }

    @Override
    public int transferFluid(FluidResource resource) {
        return 0;
    }
}
