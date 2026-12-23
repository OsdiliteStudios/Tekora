package net.osdilites.tekora.block.entities.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.osdilites.tekora.block.TekoraBlockStateProperties;
import net.osdilites.tekora.block.entities.IHeatSensitive;
import net.osdilites.tekora.fluid.ChemicalFluidType;
import net.osdilites.tekora.fluid.FluidHelpers;
import net.osdilites.tekora.util.UtilFunctions;
import net.osdilites.tekora.worlddata.biome.TekoraBiomeHelpers;
import net.osdilites.tekora.worlddata.dimension.TekoraDimensionHelpers;

public abstract class AbstractTekoraFluidHolderEntity extends BlockEntity implements IHeatSensitive {
    protected float durability;
    protected final float maxDurability;
    protected final float chemResistance;
    protected final boolean isPlastic;
    protected final float maxTemp;
    protected final float heatCapacity;
    protected final float conductivity;
    protected final float calibrationConst;

    protected float temperature;
    protected float fluidFlowRate;

    protected final int capacity;
    protected final FluidStacksResourceHandler tank;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return (int) switch (i) {
                case 0 -> temperature;
                case 1 -> durability;
                default -> 0;
            };
        }

        @Override
        public void set(int i, int i1) {
            switch (i) {
                case 0 -> temperature = i1;
                case 1 -> durability = i1;
            }
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public AbstractTekoraFluidHolderEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState, float chemResistance, boolean isPlastic, float maxTemp, float heatCapacity, float conductivity, float calibrationConst, int capacity) {
        super(type, worldPosition, blockState);
        this.chemResistance = chemResistance;
        this.isPlastic = isPlastic;
        this.maxTemp = (float) UtilFunctions.fromMcTempToKelvins(maxTemp);
        this.heatCapacity = heatCapacity;
        this.conductivity = conductivity;
        this.maxDurability = capacity;
        this.calibrationConst = calibrationConst;

        this.tank = new FluidStacksResourceHandler(1, capacity) {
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
        this.capacity = capacity;
    }

    @Override
    public float getHeatCapacity() {
        return heatCapacity;
    }

    @Override
    public float getConductivity() {
        return conductivity;
    }

    @Override
    public float getTemperature() {
        return temperature;
    }

    public void tick(Level level, BlockPos pos, BlockState blockState) {
        if (!level.isClientSide()) {
            FluidResource resource = tank.getResource(0);
            float degradationRate = resource.isEmpty() ? 0 : (resource.getFluidType() instanceof ChemicalFluidType type ? (float)(isPlastic ? type.getPolymerDegradationRate() : type.getMetalDegradationRate()) : 0.00001f); // todo, make a fluid container and use the values in that
            float externalTemp = TekoraBiomeHelpers.getBiomeTemperature(level, pos);
            float diff = externalTemp - maxTemp; // todo, we'll also use fluid temperature
            float tempInduced = diff > 0 ? (1 + 4 * diff) * diff : 1;
            durability -= degradationRate * tempInduced * 0.05f / chemResistance;
            temperature = (float)UtilFunctions.fromMcTempToKelvins(externalTemp);
            // todo, make boiling points and melting points transform a fluid

            int prev = blockState.getValue(TekoraBlockStateProperties.DISREPAIR);
            boolean playSound;
            if (durability <= (maxDurability / 4)) {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 3);
                playSound = prev != 3;
            } else if (durability <= (maxDurability / 2)) {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 2);
                playSound = prev != 2;
            } else if (durability <= (3 * maxDurability / 4)) {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 1);
                playSound = prev != 1;
            } else {
                blockState.setValue(TekoraBlockStateProperties.DISREPAIR, 0);
                playSound = prev != 0;
            }
            if (playSound) {
                level.playLocalSound(pos, isPlastic ? SoundEvents.WOOL_BREAK : SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 1, 1, false);
            }
            int amt = tank.getAmountAsInt(0);
            for (Direction dir : Direction.values()) {
                boolean skip = switch (dir) {
                    case UP -> !blockState.hasProperty(TekoraBlockStateProperties.UP_FLOW) || blockState.getValue(TekoraBlockStateProperties.UP_FLOW) == 0;
                    case DOWN -> !blockState.hasProperty(TekoraBlockStateProperties.DOWN_FLOW) || blockState.getValue(TekoraBlockStateProperties.DOWN_FLOW) == 0;
                    case NORTH -> !blockState.hasProperty(TekoraBlockStateProperties.NORTH_FLOW) || blockState.getValue(TekoraBlockStateProperties.NORTH_FLOW) == 0;
                    case SOUTH -> !blockState.hasProperty(TekoraBlockStateProperties.SOUTH_FLOW) || blockState.getValue(TekoraBlockStateProperties.SOUTH_FLOW) == 0;
                    case EAST -> !blockState.hasProperty(TekoraBlockStateProperties.EAST_FLOW) || blockState.getValue(TekoraBlockStateProperties.EAST_FLOW) == 0;
                    case WEST -> !blockState.hasProperty(TekoraBlockStateProperties.WEST_FLOW) || blockState.getValue(TekoraBlockStateProperties.WEST_FLOW) == 0;
                };
                if (skip) continue;

                int value = switch (dir) {
                    case UP -> blockState.getValue(TekoraBlockStateProperties.UP_FLOW);
                    case DOWN -> blockState.getValue(TekoraBlockStateProperties.DOWN_FLOW);
                    case NORTH -> blockState.getValue(TekoraBlockStateProperties.NORTH_FLOW);
                    case SOUTH -> blockState.getValue(TekoraBlockStateProperties.SOUTH_FLOW);
                    case EAST -> blockState.getValue(TekoraBlockStateProperties.EAST_FLOW);
                    case WEST -> blockState.getValue(TekoraBlockStateProperties.WEST_FLOW);
                };

                BlockPos newPos = new BlockPos(pos.getX() + dir.getStepX(), pos.getY() + dir.getStepY(), pos.getZ() + dir.getStepZ());
                ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, newPos, dir);
                if (handler != null) {
                    BlockState partnerState = level.getBlockState(newPos);
                    int recipValue = switch (dir) {
                        case UP -> partnerState.getValue(TekoraBlockStateProperties.DOWN_FLOW);
                        case DOWN -> partnerState.getValue(TekoraBlockStateProperties.UP_FLOW);
                        case NORTH -> partnerState.getValue(TekoraBlockStateProperties.SOUTH_FLOW);
                        case SOUTH -> partnerState.getValue(TekoraBlockStateProperties.NORTH_FLOW);
                        case EAST -> partnerState.getValue(TekoraBlockStateProperties.WEST_FLOW);
                        case WEST -> partnerState.getValue(TekoraBlockStateProperties.EAST_FLOW);
                    };
                    // 1 means in, 2 means out, 3 means depends on context
                    if (recipValue == value && value != 3) continue;

                    // this segment of the code handles behavior on fluid interactions when a pipe interacts with another one.
                    FluidResource byResource = handler.getResource(0);
                    int byAmt = handler.getAmountAsInt(0);
                    if (amt < this.capacity) {
                        try {
                            // todo, test the code
                            // concept:
                            // if value is 1 and recipValue is 2 or 3 -> This block gets fluid added on to it, and removed from the neighbor
                            // if value is 2 and recipValue is 1 or 3 -> This block gets fluid removed from it, and added to the neighbor
                            // if value is 3 and recipValue is 3 -> Whichever has less fluid in proportion to capacity gets fluid added to it,
                            //                                      unless it's affected by gravity where the gravitational pull may pull things down.
                            // if it's 3, we need to factor gravity assuming something is y
                            float g = TekoraDimensionHelpers.getGravity(level);
                            float currRatio = (float)amt / capacity;
                            float recipRatio = (float)byAmt / handler.getCapacityAsInt(0, byResource);
                            float gOffset = switch (dir) {
                                case UP -> g;
                                case DOWN -> -g;
                                default -> 0;
                            };
                            float exactAmt = transferRate() * Math.max(0, recipRatio - currRatio + gOffset) / (1 + (resource.getFluidType().getViscosity() / 1000.0f));

                            // the try statement below does the job of actually transferring fluids into the right containers
                            try (Transaction transaction = Transaction.openRoot()) {
                                int flag = 0;
                                if (value == 3 && recipValue == 3) {
                                    if (dir.getAxis() == Direction.Axis.Y) {
                                        if (dir == Direction.DOWN) {
                                            flag = 3;
                                        } else if (dir == Direction.UP) {
                                            flag = 2;
                                        }
                                    } else {
                                        if (currRatio > recipRatio) {
                                            flag = 3;
                                        } else if (recipRatio > currRatio) {
                                            flag = 2;
                                        }
                                    }
                                } else {
                                    if (value == 1) {
                                        flag = 2;
                                    } else if (value == 2) {
                                        flag = 3;
                                    }
                                }

                                if ((flag & 0b10) == 0b10) {
                                    int change = (int)exactAmt + (level.getRandom().nextFloat() <= (exactAmt % 1) ? 1 : 0);
                                    if ((flag & 0b01) == 0b01) {
                                        ResourceHandlerUtil.moveStacking(tank, handler, _ -> true, change, transaction);
                                    } else {
                                        ResourceHandlerUtil.moveStacking(handler, tank, _ -> true, change, transaction);
                                    }
                                }
                                transaction.commit();
                            }
                        } catch (Exception _) {
                        }
                    }

                    // this segment of the code then does the work of heat transfer
                    float c1 = (resource.getFluidType() instanceof ChemicalFluidType chemical ? (float)chemical.getSpecificHeat() : 4.18f) * amt;
                    float c2 = (byResource.getFluidType() instanceof ChemicalFluidType chemical ? (float)chemical.getSpecificHeat() : 4.18f) * byAmt;
                    float iniT1 = FluidHelpers.getTemperatureOrDefault(resource.toStack(amt));
                    float iniT2 = FluidHelpers.getTemperatureOrDefault(byResource.toStack(byAmt));
                    float k1 = resource.getFluidType() instanceof ChemicalFluidType chemical ? chemical.getConductivity() : 0.055f;
                    float k2 = byResource.getFluidType() instanceof ChemicalFluidType chemical ? chemical.getConductivity() : 0.055f;
                    float kEff = 2 * k1 * k2 / (k1 + k2);
                    float q = kEff * getContactArea(dir) * (iniT2 - iniT1) * 0.05f;

                    float change1 = q / (amt * c1);
                    float change2 = q / (byAmt * c2);

                    // todo, figure out how to update and save this type of data within a fluid resource
                    if (iniT1 > iniT2) {
                        // pseudocode:
                        // assign the temperature compound tag of resource to iniT1 - change1
                        // assign the temperature compound tag of byResource to iniT2 + change2
                    } else {
                        // pseudocode:
                        // assign the temperature compound tag of resource to iniT1 + change1
                        // assign the temperature compound tag of byResource to iniT2 - change2
                    }
                }
            }
            fluidFlowRate = (tank.getAmountAsInt(0) - amt) * 20.0f;
            setChanged();
            level.setBlockAndUpdate(pos, blockState);
        }
    }

    protected float transferRate() {
        return calibrationConst;
    }

    public boolean applyWrench(Direction dir) {
        if (level != null) {
            IntegerProperty property;
            IntegerProperty recipProperty;
            switch (dir) {
                case SOUTH -> {
                    property = TekoraBlockStateProperties.SOUTH_FLOW;
                    recipProperty = TekoraBlockStateProperties.NORTH_FLOW;
                }
                case UP -> {
                    property = TekoraBlockStateProperties.UP_FLOW;
                    recipProperty = TekoraBlockStateProperties.DOWN_FLOW;
                }
                case DOWN -> {
                    property = TekoraBlockStateProperties.DOWN_FLOW;
                    recipProperty = TekoraBlockStateProperties.UP_FLOW;
                }
                case EAST -> {
                    property = TekoraBlockStateProperties.EAST_FLOW;
                    recipProperty = TekoraBlockStateProperties.WEST_FLOW;
                }
                case WEST -> {
                    property = TekoraBlockStateProperties.WEST_FLOW;
                    recipProperty = TekoraBlockStateProperties.EAST_FLOW;
                }
                default -> {
                    property = TekoraBlockStateProperties.NORTH_FLOW;
                    recipProperty = TekoraBlockStateProperties.SOUTH_FLOW;
                }
            }
            BlockState state = getBlockState();
            BlockPos newPos = getBlockPos().relative(dir);
            BlockState neighbor = level.getBlockState(newPos);
            if (state.hasProperty(property) && (neighbor.hasProperty(recipProperty) || level.getCapability(Capabilities.Fluid.BLOCK, newPos, dir.getOpposite()) != null)) {
                state.setValue(property, (state.getValue(property) + 1) % 4);
                level.sendBlockUpdated(getBlockPos(), state, state, 3);
                return true;
            }
        }
        return false;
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

    public void effectEnvironment(ServerLevel level, BlockPos pos, BlockState state) {
        FluidType type = tank.getResource(0).getFluidType();
        if (type instanceof ChemicalFluidType chemicalType) {
            AreaEffectCloud cloud = new AreaEffectCloud(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);

        }
    }

    public FluidStack getFluid() {
        return tank.getResource(0).toStack(tank.getAmountAsInt(0));
    }

    public float getFluidFlowRate() {
        return fluidFlowRate;
    }
}
