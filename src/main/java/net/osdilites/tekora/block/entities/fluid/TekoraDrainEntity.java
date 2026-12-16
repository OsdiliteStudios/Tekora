package net.osdilites.tekora.block.entities.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.osdilites.tekora.block.entities.IHeatSensitive;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;
import net.osdilites.tekora.util.UtilFunctions;

public class TekoraDrainEntity extends BlockEntity implements IHeatSensitive, IFluidContainer {
    public static final float DRAIN_DURABILITY = 1000.0f;
    private final float chemResistance;
    private final float maxTemp; // in Minecraft temperature units
    private final float heatCapacity;
    private final float conductivity;
    private float durability;
    private float temperature;

    public TekoraDrainEntity(BlockPos worldPosition, BlockState blockState, float chemResistance, float maxTemp, float heatCapacity, float conductivity) {
        super(TekoraBlockEntities.DRAIN.get(), worldPosition, blockState);
        this.chemResistance = chemResistance;
        this.maxTemp = (float) UtilFunctions.fromMcTempToKelvins(maxTemp);
        this.durability = DRAIN_DURABILITY;
        this.heatCapacity = heatCapacity;
        this.conductivity = conductivity;
    }

    public TekoraDrainEntity(BlockPos worldPosition, BlockState blockState) {
        this(worldPosition, blockState, 0.8f, 12.0f, 1.0f, 1.0f);
    }

    @Override
    public float getHeatCapacity() {
        return this.heatCapacity;
    }

    @Override
    public float getConductivity() {
        return this.conductivity;
    }

    @Override
    public float getContactArea(Direction dir) {
        return dir.getAxis() == Direction.Axis.Y ? 1.0f : 0.6f;
    }

    @Override
    public float getTemperature() {
        return this.temperature;
    }

    @Override
    public int transferFluid(FluidResource resource) {
        return 0;
    }
}
