package net.osdilites.tekora.block.entities.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;
import net.osdilites.tekora.fluid.FluidHelpers;
import net.osdilites.tekora.menu.DrainMenu;
import org.jspecify.annotations.Nullable;

public class TekoraDrainEntity extends AbstractTekoraFluidHolderEntity implements MenuProvider {
    public final ItemStacksResourceHandler inventory = new ItemStacksResourceHandler(1) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            TekoraDrainEntity.this.setChanged();
            if(level != null && !level.isClientSide()) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        protected int getCapacity(int index, ItemResource resource) {
            return resource.getMaxStackSize();
        }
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
    public void tick(Level pLevel, BlockPos pPos, BlockState pState) {
        super.tick(pLevel, pPos, pState);

        // prevent an open transaction on the same thread from calling fill or empty across ticks?
        if (Transaction.getLifecycle() != Transaction.Lifecycle.NONE) return;

        // while this is not really that efficient, it avoids some of the tricky
        // problems with putting fill and empty logic in onContentsChanged:
        // because items can change in-slot during a transaction, unwanted calls are triggered
        if (hasFluidItemStackInSlot()) {
            FluidHelpers.fillTank(inventory, tank, pLevel, pPos, 0);
        } else if (hasFluidCapability()) {
            FluidHelpers.emptyTank(inventory, tank, pLevel, pPos, 0);
        }
    }

    private boolean hasFluidItemStackInSlot() {
        return hasFluidCapability()
                && ItemAccess.forHandlerIndex(inventory, 0).getCapability(Capabilities.Fluid.ITEM).getAmountAsInt(0) > 0;
    }
    private boolean hasFluidCapability() {
        return !inventory.getResource(0).isEmpty()
                && ItemAccess.forHandlerIndex(inventory, 0).getCapability(Capabilities.Fluid.ITEM) != null;
    }

    public ItemStack fillWithFluid(Player player, ItemStack inItem) {
        try(Transaction transaction = Transaction.openRoot()) {
            int cnt = inItem.getCount();
            ItemAccess access = ItemAccess.forHandlerIndex(PlayerInventoryWrapper.of(player), EquipmentSlot.MAINHAND.getIndex());
            ResourceHandler<FluidResource> original = inItem.getCapability(Capabilities.Fluid.ITEM, access);

            if (original != null) {
                FluidResource fluidRscr = original.getResource(0);
                FluidResource contentRscr = tank.getResource(0);
                if (fluidRscr.getFluidType().equals(contentRscr.getFluidType())) {
                    int destAmt = tank.getAmountAsInt(0);
                    int orgAmt = original.getAmountAsInt(0);
                    if (destAmt + orgAmt <= 1000) {
                        original.extract(fluidRscr, orgAmt, transaction);
                        tank.set(0, fluidRscr, destAmt + orgAmt);
                        Item remain = switch (orgAmt) {
                            // todo, find or create corresponding instance variables for the values for synchronization sake.
                            case 1000 -> Items.BUCKET;
                            case 333 -> Items.GLASS_BOTTLE;
                            default -> null;
                        };
                        if (remain != null) {
                            return new ItemStack(remain, cnt-1);
                        }
                    }
                }
            }

        }
        return inItem;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new DrainMenu(i, inventory, this, this.inventory, this.data);
    }
}
