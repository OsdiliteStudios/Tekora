package net.osdilites.tekora.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;
import net.osdilites.tekora.block.entities.fluid.TekoraDrainEntity;

public class DrainMenu extends TekoraItemMenu {
    public final TekoraDrainEntity blockEntity;

    public DrainMenu(int containerId, Inventory inventory, BlockEntity blockEntity, ItemStacksResourceHandler handler, ContainerData data) {
        super(TekoraMenus.DRAIN_MENU.get(), containerId, inventory, data);
        this.blockEntity = (TekoraDrainEntity) blockEntity;

        addSlot(new ResourceHandlerSlot(handler, handler::set, 0, 92, 36) {
            @Override
            public boolean mayPlace(ItemStack itemStack) {
                // todo figure out what to put in place of ItemAccess
                return itemStack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forHandlerIndex(handler, 0)) != null;
            }
        });

        addDataSlots(data);
    }

    public DrainMenu(int containerId, Inventory inventory, FriendlyByteBuf buf) {
        this(containerId, inventory, inventory.player.level().getBlockEntity(buf.readBlockPos()), new ItemStacksResourceHandler(1), new SimpleContainerData(1));
    }

    @Override
    protected int teInventorySlotCount() {
        return 1;
    }

    @Override
    public boolean stillValid(Player player) {
        for (Block block : TekoraBlockEntities.DRAIN.get().getValidBlocks()) {
            if (stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, block)) {
                return true;
            }
        }
        return false;
    }
}
