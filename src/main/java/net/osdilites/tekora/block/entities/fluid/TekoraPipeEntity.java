package net.osdilites.tekora.block.entities.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.osdilites.tekora.block.TekoraBlockStateProperties;
import net.osdilites.tekora.block.entities.IHeatSensitive;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;
import net.osdilites.tekora.data.PipeDurability;
import net.osdilites.tekora.data.TekoraComponents;
import net.osdilites.tekora.fluid.ChemicalFluidType;
import net.osdilites.tekora.util.UtilFunctions;

public class TekoraPipeEntity extends BlockEntity implements IHeatSensitive, IFluidContainer {
    public static final float PIPE_DURABILITY = 500.0f;
    private float durability;
    private final float chemResistance;
    private final boolean isPlastic;
    private final float maxTemp;
    private final float heatCapacity;
    private final float conductivity;

    private final int TANK_CAPACITY = 250;
    private final FluidStacksResourceHandler tank = new FluidStacksResourceHandler(1, TANK_CAPACITY) {
        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            setChanged();
            Level lvl = getLevel();
            if (lvl != null && !lvl.isClientSide()) {
                lvl.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return true;
        }
        // todo, for this value allow fluids to "mix", the "mixing" process may trigger a chemical reaction so keep that in mind on every tick.
    };

    // boolean structure
    // [isEast, isWest, isAbove, isBelow, isNorth, isSouth]
    private final BlockEntity[] neighbors = new BlockEntity[6];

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
            FluidResource resource = tank.getResource(0);
            float degradationRate = resource.isEmpty() ? 0 : (resource.getFluidType() instanceof ChemicalFluidType type ? (float)(isPlastic ? type.getPolymerDegradationRate() : type.getMetalDegradationRate()) : 0.00001f); // todo, make a fluid container and use the values in that
            float diff = (float)(UtilFunctions.getBiomeTemperature(level, pos)) - maxTemp; // todo, we'll also use fluid temperature
            float tempInduced = diff > 0 ? (1 + diff + 4 * diff * diff) : 1;
            durability -= degradationRate * tempInduced * 0.05f / chemResistance;
            temp = resource.getFluidType().getTemperature(); // todo, make this into like a map so we can store temperature alongside a fluid
            // todo, make boiling points and melting points transform a fluid

            if (durability <= 125.0f) {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 3);
            } else if (durability <= 250.0f) {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 2);
            } else if (durability <= 375.0f) {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 1);
            } else {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 0);
            }
            for (BlockEntity entity : neighbors) {
                // todo, make entity work with potentially modded pipes.
                if (entity instanceof IFluidContainer container) {
                    int transferred = container.transferFluid(resource);
                    if (transferred > 0) {
                        tank.set(0, resource, tank.getAmountAsInt(0) - transferred);
                    }
                }
            }
            setChanged();
            level.setBlockAndUpdate(pos, blockState);
        }
    }

    public int transferFluid(FluidResource resource) {
        int amt = tank.getAmountAsInt(0);
        if (amt < TANK_CAPACITY) {
            try {
                // todo, come up with a better equation for this
                int added = 4000 / resource.getFluidType().getViscosity();
                tank.set(0, resource, amt + added);
                return added;
            } catch (Exception _) {
                return 0;
            }
        }
        return 0;
    }

    public void addNeighbor(Direction dir, BlockEntity entity) {
        switch (dir) {
            case SOUTH -> neighbors[0] = entity;
            case NORTH -> neighbors[1] = entity;
            case DOWN -> neighbors[2] = entity;
            case UP -> neighbors[3] = entity;
            case WEST -> neighbors[4] = entity;
            case EAST -> neighbors[5] = entity;
        }
    }

    public void removeNeighbor(Direction dir) {
        switch (dir) {
            case SOUTH -> neighbors[0] = null;
            case NORTH -> neighbors[1] = null;
            case DOWN -> neighbors[2] = null;
            case UP -> neighbors[3] = null;
            case WEST -> neighbors[4] = null;
            case EAST -> neighbors[5] = null;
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putChild("modcraft.tank", tank);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("modcraft.tank").ifPresent(tank::deserialize);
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
