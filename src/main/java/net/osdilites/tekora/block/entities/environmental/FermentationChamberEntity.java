package net.osdilites.tekora.block.entities.environmental;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.osdilites.tekora.block.entities.IHeatSensitive;

public class FermentationChamberEntity extends BlockEntity implements IHeatSensitive {
    private float temperature;
    public FermentationChamberEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    @Override
    public float getHeatCapacity() {
        return 0; // todo, define heat capacity
    }

    @Override
    public float getConductivity() {
        return 0; // todo, define conductivity
    }

    @Override
    public float getContactArea(Direction dir) {
        return 1.0f;
    }

    @Override
    public float getTemperature() {
        return temperature;
    }
}
