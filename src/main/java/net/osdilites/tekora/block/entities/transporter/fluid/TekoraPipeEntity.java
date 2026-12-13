package net.osdilites.tekora.block.entities.transporter.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.osdilites.tekora.block.TekoraBlockStateProperties;
import net.osdilites.tekora.block.entities.IHeatSensitive;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;
import net.osdilites.tekora.data.PipeDurability;
import net.osdilites.tekora.data.TekoraComponents;
import net.osdilites.tekora.util.UtilFunctions;

public class TekoraPipeEntity extends BlockEntity implements IHeatSensitive {
    public static final float PIPE_DURABILITY = 500.0f;
    private float durability;
    private final float chemResistance;
    private final boolean isPlastic;
    private final float maxTemp;
    private final float heatCapacity;
    private final float conductivity;

    private float temp;
    public TekoraPipeEntity(BlockPos worldPosition, BlockState blockState, float chemResistance, boolean isPlastic, float maxTemp, float heatCapacity, float conductivity) {
        super(TekoraBlockEntities.PIPE.get(), worldPosition, blockState);
        this.chemResistance = chemResistance;
        this.isPlastic = isPlastic;
        this.maxTemp = (float)UtilFunctions.fromMcTempToKelvins(maxTemp);
        this.durability = PIPE_DURABILITY;
        this.heatCapacity = heatCapacity;
        this.conductivity = conductivity;
    }

    public TekoraPipeEntity(BlockPos worldPosition, BlockState blockState) {
        this(worldPosition, blockState, 0.8f, false, 12.0f, 1.0f, 1.0f);
    }

    public void tick(Level level, BlockPos pos, BlockState blockState) {
        if (!level.isClientSide()) {
            float degradationRate = 0; // todo, make a fluid container and use the values in that
            float diff = (float)UtilFunctions.getBiomeTemperature(level, pos) - maxTemp; // todo, we'll also use fluid temperature
            float tempInduced = diff > 0 ? (1 + diff + 4 * diff * diff) : 1;
            durability -= degradationRate * chemResistance * tempInduced * 0.05f;

            if (durability <= 125.0f) {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 3);
            } else if (durability <= 250.0f) {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 2);
            } else if (durability <= 375.0f) {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 1);
            } else {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 0);
            }
            setChanged();
            level.setBlockAndUpdate(pos, blockState);
        }
    }

    public float getDurability() {
        return durability;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(TekoraComponents.PIPE_DURABILITY.get(), new PipeDurability((int)durability));
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.durability = components.has(TekoraComponents.PIPE_DURABILITY) ? components.get(TekoraComponents.PIPE_DURABILITY).durability() : PIPE_DURABILITY;
    }

    @Override
    public float getContactArea(Direction dir) {
        return 0.140625f;
    }

    @Override
    public float getTemperature() {
        return temp;
    }

    @Override
    public float getHeatCapacity() {
        return heatCapacity;
    }

    @Override
    public float getConductivity() {
        return conductivity;
    }
}
