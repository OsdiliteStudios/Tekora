package net.osdilites.tekora.block.entities.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.osdilites.tekora.block.entities.IHeatSensitive;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;
import net.osdilites.tekora.data.HolderDurability;
import net.osdilites.tekora.data.TekoraComponents;

public class TekoraPipeEntity extends AbstractTekoraFluidHolderEntity implements IHeatSensitive {
    public static final float PIPE_DURABILITY = 500.0f;

    public TekoraPipeEntity(BlockPos worldPosition, BlockState blockState, float chemResistance, boolean isPlastic, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        super(TekoraBlockEntities.PIPE.get(), worldPosition, blockState, chemResistance, isPlastic, maxTemp, heatCapacity, conductivity, calibrationConst,250);
    }

    public TekoraPipeEntity(BlockPos worldPosition, BlockState blockState) {
        this(worldPosition, blockState, 0.8f, false, 12.0f, 1.0f, 1.0f, 1.0f);
    }

    @Deprecated
    public int transferFluid(FluidResource resource) {
        return 0;
    }

    @Deprecated
    public void addNeighbor(Direction dir, BlockEntity entity) {
    }

    @Deprecated
    public void removeNeighbor(Direction dir) {
    }

    public float getDurability() {
        return durability;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(TekoraComponents.HOLDER_DURABILITY.get(), new HolderDurability((int)durability));
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.durability = components.has(TekoraComponents.HOLDER_DURABILITY) ? components.get(TekoraComponents.HOLDER_DURABILITY).durability() : PIPE_DURABILITY;
    }

    @Override
    public float getContactArea(Direction dir) {
        return 0.140625f;
    }

    @Override
    protected float transferRate() {
        return super.transferRate() * 0.375f; // todo, we might change model size in the future, but this should be cross area divided by length
    }
}
