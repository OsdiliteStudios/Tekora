package net.osdilites.tekora.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.osdilites.tekora.data.TekoraComponents;

public class FluidHelpers {
    public static float getTemperatureOrDefault(FluidStack stack) {
        if (stack.has(TekoraComponents.TEMPERATURE)) {
            Float val = stack.get(TekoraComponents.TEMPERATURE);
            if (val != null) {
                return val;
            }
        }
        float norm = stack.getFluid().getFluidType().getTemperature(stack);
        stack.set(TekoraComponents.TEMPERATURE, norm);
        return norm;
    }

    public static void addHeat(FluidStack stack, float heat) {
        float volume = stack.amount();
        float spcHeat = stack.getFluid().getFluidType() instanceof ChemicalFluidType chemical ? (float)chemical.getSpecificHeat() : 4.18f;
        float curTemp = getTemperatureOrDefault(stack) + heat / (volume * spcHeat);
        stack.set(TekoraComponents.TEMPERATURE, curTemp);
    }

    public static void fillTank(ItemStacksResourceHandler inventory, FluidStacksResourceHandler tank, Level level, BlockPos pos, int inputSlot) {
        try(Transaction transaction = Transaction.openRoot()) {
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inventory, inputSlot);
            var itemCapability = itemAccess.getCapability(Capabilities.Fluid.ITEM);

            int fluidMoved = ResourceHandlerUtil.move(itemCapability, tank,
                    fluidResource -> tank.getResource(0).isEmpty() || tank.getResource(0).is(fluidResource.getFluidType()),
                    FluidType.BUCKET_VOLUME, transaction);

            Item item = itemAccess.getResource().getItem();

            // enables sound effects to be played whenever the player puts the bucket in
            if (level != null) {
                if (item instanceof BucketItem bucket) {
                    SoundEvent soundEvent = bucket.getContent().getFluidType().getSound(null, level, pos, SoundActions.BUCKET_EMPTY);
                    if (soundEvent == null) {
                        // todo, make the sound dependent on fluidtype in the future
                        soundEvent = bucket.getContent().is(FluidTags.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
                    }
                    level.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0f, 1.0f);
                } else if (item instanceof BottleItem) {
                    level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
                }
            }

            // case fallthrough is intentional
            switch(fluidMoved) {
                case ChemicalFluidType.BUCKET_VOLUME:
                    if (item instanceof BucketItem bucket) {
                        // note, possible incompatibility here if multiple types of buckets exist
                        // in such circumstance, it is possible to use multiple if statements or stuff assuming we're using Tekora buckets
                        itemAccess.exchange(ItemResource.of(Items.BUCKET), itemAccess.getAmount(), transaction);
                    }
                case ChemicalFluidType.BOTTLE_VOLUME:
                    transaction.commit();
                    break;
                default:
            }
        }
    }

    public static void emptyTank(ItemStacksResourceHandler inventory, FluidStacksResourceHandler tank, Level level, BlockPos pos, int outputSlot) {
        int amt = tank.getAmountAsInt(0);
        if (amt < ChemicalFluidType.BOTTLE_VOLUME) return;

        try(Transaction transaction = Transaction.openRoot()) {
            // FluidResource fluid = tank.getResource(0);

            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inventory, outputSlot);
            var itemCapability = itemAccess.getCapability(Capabilities.Fluid.ITEM);

            // todo, expand upon this mechanism by which a tank could be emptied.
            // TODO, consider if the code here is compatible for both items and machines (pipes?)

            int fluidMoved = ResourceHandlerUtil.move(tank, itemCapability,
                    fluidResource -> itemCapability.getResource(0).isEmpty() || itemCapability.getResource(0).is(fluidResource.getFluidType()),
                    FluidType.BUCKET_VOLUME, transaction);

            // case fallthrough is intentional
            switch(fluidMoved) {
                case ChemicalFluidType.BOTTLE_VOLUME:
                case ChemicalFluidType.BUCKET_VOLUME:
                    transaction.commit();
                    break;
                default:
            }
            // enables sound effect to be played after the player takes the fluid out
            if (level != null && fluidMoved > 0) {
                // todo, figure out a way to enhance the if statements for future consistency
                if (fluidMoved == ChemicalFluidType.BUCKET_VOLUME) {
                    SoundEvent soundEvent = tank.getResource(0).getFluidType().getSound(null, level, pos, SoundActions.BUCKET_EMPTY);
                    if (soundEvent == null) {
                        // todo, make the sound dependent on fluidtype in the future
                        soundEvent = tank.getResource(0).is(FluidTags.LAVA) ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL;
                    }
                    level.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0f, 1.0f);
                } else if (fluidMoved == ChemicalFluidType.BOTTLE_VOLUME) {
                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);
                }
            }
        }
    }
}
