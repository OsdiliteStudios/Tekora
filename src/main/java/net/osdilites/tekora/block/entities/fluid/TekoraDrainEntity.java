package net.osdilites.tekora.block.entities.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;
import net.osdilites.tekora.block.entities.thermal.StoveFurnaceEntity;
import net.osdilites.tekora.menu.DrainMenu;
import org.jspecify.annotations.Nullable;

public class TekoraDrainEntity extends AbstractTekoraFluidHolderEntity implements MenuProvider {
    public final ItemStacksResourceHandler inventory = new ItemStacksResourceHandler(1) {
    };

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

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new DrainMenu(i, inventory, this, this.inventory, this.data);
    }
}
