
package net.osdilites.tekora.block.entities.crafters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.Transaction.Lifecycle;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.block.TekoraBlocks;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;
import net.osdilites.tekora.block.entities.mechanical.AbstractDeployingMachineEntity;
import net.osdilites.tekora.block.entities.mechanical.AbstractModularMachineEntity;
import net.osdilites.tekora.data.SoluteKey;
import net.osdilites.tekora.fluid.ChemicalFluidType;
import net.osdilites.tekora.fluid.FluidHelpers;
import net.osdilites.tekora.menu.BasinMenu;
import net.osdilites.tekora.recipes.ReactionRecipe;
import net.osdilites.tekora.recipes.ReactionRecipeHelpers;
import net.osdilites.tekora.recipes.TekoraMechanicalRecipe;
import net.osdilites.tekora.recipes.TekoraRecipes;
import net.osdilites.tekora.recipes.ReactionRecipeHelpers.OutputBound;
import net.osdilites.tekora.recipes.ReactionRecipeHelpers.ReactionContext;
import net.osdilites.tekora.recipes.ReactionRecipeHelpers.ReactionMap;
import net.osdilites.tekora.recipes.ReactionRecipeHelpers.ReactionSide;
import net.osdilites.tekora.recipes.ReactionRecipeHelpers.ReactionState;
import net.osdilites.tekora.recipes.ingredient.ChemicalIngredient;
import net.osdilites.tekora.recipes.inputs.ReactionRecipeInput;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class BasinEntity extends AbstractModularCraftEntity {
    private final int TANK_CAPACITY = 1000;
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

    // variables for chemical reaction recipes
    private boolean hasRxn = false;
    private double lnK = 0;
    private double lnQ = 0;
    // private final Map<Integer, float[]> itemReactants = new HashMap<>();
    // private final Map<Integer, float[]> fluidReactants = new HashMap<>();
    // private final Map<Integer, float[]> itemProducts = new HashMap<>();
    // private final Map<Integer, float[]> fluidProducts = new HashMap<>();

    private final ReactionMap reactants = new ReactionMap(ReactionSide.REACTANTS);
    private final ReactionMap products = new ReactionMap(ReactionSide.PRODUCTS);
    private final ReactionState state = new ReactionState();

    public BasinEntity(BlockPos pPos, BlockState pState) {
        super(TekoraBlockEntities.BASIN.get(), pPos, pState, 4.815f);
    }

    public final int FLUID_INPUT_SLOT = 0;
    public final int FLUID_OUTPUT_SLOT = 1;

    // meaning of each index in the inventory
    // 0 = fluid container input
    // 1 = fluid container output
    // 2-10 = items...
    protected ItemStacksResourceHandler makeInventory() {
        return new ItemStacksResourceHandler(11) {
            @Override
            protected void onContentsChanged(int index, ItemStack previousContents) {
                super.onContentsChanged(index, previousContents);
                BasinEntity.this.setChanged();
                if(level != null && !level.isClientSide()) {
                    // Note: fillTank and emptyTank can lead to another call to onContentsChanged,
                    // but only the second call can change the item in the slot, delete or leave alone
                    // if (index == 0) {
                    //     fillTank();
                    // } else if (index == 1) {
                    //     emptyTank();
                    // }
                    level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
                }
            }

            @Override
            protected int getCapacity(int index, ItemResource resource) {
                return resource.getMaxStackSize();
            }
        };
    }

    // for non-reaction recipes.
    private double craftItem(ReactionRecipe recipe) {
        try (Transaction transaction = Transaction.openRoot()) {
            ItemAccess access = ItemAccess.forHandlerIndex(inventory, 2);

            // temporary segment
            // {
            //     // like allPresent() in reactionRecipe
            //     var products = recipe.getProducts();
            //     if (access.getResource().isEmpty()) return 0;

            //     ChemicalIngredient key = ChemicalIngredient.of(access.getResource().getItem());
            //     ItemResource output = access.getResource();
            //     boolean inRecipe = true;
            //     for (var chemProd : products) {
            //         ChemicalIngredient prodKey = chemProd.chemical();
            //         System.out.println(prodKey);
            //         System.out.println(key);
            //         if (prodKey.equals(key) && prodKey.isMaterial()) {
            //             inRecipe = true;
            //             // argghhh. what the hell?
            //             // output = Optional.of(ItemResource.of(TekoraItems.SODIUM_CHLORIDE.get()));
            //             break;
            //         }
            //     }
            //     if (!inRecipe) return 0;
            //     // inventory.extract(inventory.getResource(0), 1, transaction);
            //     inventory.set(2, output, access.getAmount() + 1);
            // }

            transaction.commit();
        }
        return 0;
    }

    protected boolean fluidCanCraft() {
        return true; // todo, make the recipe consume fluid
    }

    protected double crafting(Level level, AbstractModularMachineEntity ent, String type, double velocity, double torque) {
        // todo, use handler to check if a recipe containing them exists.
        // note, it is possible to hardcode mole behavior

        if (ent instanceof AbstractDeployingMachineEntity deployer) {
            // todo, add applying and printing recipes here
            // possible idea, maybe this creates ink water and allows maps to be copied
            return 0;
        }
        
        // yummy test code
        // FluidResource resourceT = tank.getResource(0);
        // Map<SoluteKey, Double> dataT = new HashMap<SoluteKey, Double>();
        // dataT.put(SoluteKey.BISULFATE, 20000.0);
        // dataT.put(SoluteKey.OXIDE, 20000.0);
        // dataT.put(SoluteKey.HYDROXIDE, 20000.0);
        // if (!resourceT.isEmpty() && resourceT.get(TekoraComponents.SOLUTES_LIST) == null) {
        //     FluidResource wat = resourceT.with(TekoraComponents.SOLUTES_LIST, new Solutes(dataT));
        //     tank.set(0, wat, tank.getAmountAsInt(0));
        // }

        if (type.equals(TekoraMechanicalRecipe.MIXER)) {
            // the following code below reads the ingredients in inventory/tank
            HashMap<ChemicalIngredient, Double> ingredients = new HashMap<>();
            HashMap<SoluteKey, Double> liquidSolutes = new HashMap<>();
            float volume = ReactionRecipeInput.fromReadingHandlersGetVolume(ingredients, liquidSolutes, inventory, tank);

            ReactionRecipeInput input = new ReactionRecipeInput(ingredients, torque); // todo, replace torque with an actual more legit form of energy
            Optional<RecipeHolder<ReactionRecipe>> recipe = TekoraRecipes.getFirstRecipe((ServerLevel)level, TekoraRecipes.REACTION_TYPE.get(), input);

            // TODO, fix this: solutes that are not part of the reaction may end up matching a recipe
            // other than the intended one. example: HYDROXIDE, BISULFATE, and OXIDE can match 2 recipes,
            // even though other conditions make only 1 recipe work
            // TODO, a canReact() method that takes recipe and action, 
            // and checks if recipe can actually run (see 1st part of modifyCrafterInventory impl)
            
            // the volume check is to sloppily prevent a solute map update from
            // crashing due to empty fluid resource in tank.
            if (recipe.isEmpty() || volume <= 0.f) {
                this.hasRxn = false;
                reactants.clear();
                products.clear();
                state.clear();
                return 0;
            }

            ReactionRecipe accessedRec = recipe.get().value();

            ReactionContext context = new ReactionContext(
                accessedRec, reactants, products, state, inventory, tank, 
                new OutputBound(2, 10),
                null
            );

            // something to debug, if you switch recipes fast enough, does it still register as present?
            if (!this.hasRxn) {
                // description: use this to develop a map of indices containing reactants/products including those with solutes
                ReactionRecipeHelpers.fillReactionState(volume, context);
                this.hasRxn = true;
            }
            this.lnQ = accessedRec.getLnQ(liquidSolutes, volume);
            this.lnK = accessedRec.getLnK(temperature);

            // disabled realistic rate law checking for now
            float rate = 2.1f; //accessedRec.getRateTicks(liquidSolutes, temperature, (float)torque);
            if (rate == 0) {
                return 0;
            }
            if (rate != 0) {
                // lnQ > lnK => 1 indicates reverse reaction.
                int action = Double.compare(lnQ, lnK);

                // this code has not been tested enough
                // todo, test this piece of code more
                String format = "volume %s\naction %s\nstatus %s\nlnQ %s\nlnK %s\n";
                Tekora.LOGGER.debug(String.format(format, volume, action, state.getStatus(), lnQ, lnK));

                ReactionRecipeHelpers.modifyCrafterHandlers(context, action, rate);

                // note, do not call level.sendBlockUpdated here, as it is already called when the 
                // transactions are committed in the modify helper.

                // TODO: before adding onto basin entity's reaction recipe or modifying
                // reaction recipe's "helpers," create *unit tests* that tests if an
                // exact output of a reaction occurs given specific input conditions.
                // these cases must cover different types of ingredients, overflow cases,
                // and insufficient resource cases. should also test if recipe swapping
                // breaks anything. unit tests should inspect inventory and tank directly,
                // not the internal state of reaction data

                return torque; // todo, make this return viscosity rather than torque
            }
        }

        // todo, include misc test cases here
        return 0; // generally returns torque
    }

    @Override
    public Component getDisplayName() {
        Level level = getLevel();
        if (level != null) {
            Block block = level.getBlockState(getBlockPos().above()).getBlock();
            if (block.equals(TekoraBlocks.CRUSHER.get())) {
                return Component.translatable("blockfunc.tekora.macerator");
            } else if (block.equals(TekoraBlocks.PRESS.get())) {
                return Component.translatable("blockfunc.tekora.compressor");
            } else if (block.equals(TekoraBlocks.PRINTER.get())) {
                return Component.translatable("blockfunc.tekora.printer");
            } else if (block.equals(TekoraBlocks.MIXER.get())) {
                return Component.translatable("blockfunc.tekora.mixer");
            } else {
                return Component.translatable("block.tekora.basin");
            }
        }
        return Component.translatable("block.tekora.basin");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new BasinMenu(pContainerId, pPlayerInventory, this, inventory, data);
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

    // FLUID HANDLING
    public FluidStacksResourceHandler getFluidTank(@Nullable Direction direction) {
        return this.tank;
    }

    public FluidStack getFluid() {
        return tank.getResource(0).toStack(tank.getAmountAsInt(0));
    }

    /**
     * method moved to {@link net.osdilites.tekora.fluid.FluidHelpers}
     * */
    @Deprecated
    private void fillTank() {
        try(Transaction transaction = Transaction.openRoot()) {
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inventory, FLUID_INPUT_SLOT);
            var itemCapability = itemAccess.getCapability(Capabilities.Fluid.ITEM);

            int fluidMoved = ResourceHandlerUtil.move(itemCapability, tank,
                    fluidResource -> tank.getResource(0).isEmpty() || tank.getResource(0).is(fluidResource.getFluidType()),
                    FluidType.BUCKET_VOLUME, transaction);

            Item item = itemAccess.getResource().getItem();

            // enables sound effects to be played whenever the player puts the bucket in
            if (level != null) {
                if (item instanceof BucketItem bucket) {
                    SoundEvent soundEvent = bucket.getContent().getFluidType().getSound(null, level, getBlockPos(), SoundActions.BUCKET_EMPTY);
                    if (soundEvent == null) {
                        // todo, make the sound dependent on fluidtype in the future
                        soundEvent = bucket.getContent().is(FluidTags.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
                    }
                    level.playSound(null, getBlockPos(), soundEvent, SoundSource.BLOCKS, 1.0f, 1.0f);
                } else if (item instanceof BottleItem) {
                    level.playSound(null, getBlockPos(), SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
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

    /**
     * method moved to {@link net.osdilites.tekora.fluid.FluidHelpers}
     * */
    @Deprecated
    private void emptyTank() {
        int amt = tank.getAmountAsInt(0);
        if (amt < ChemicalFluidType.BOTTLE_VOLUME) return;

        try(Transaction transaction = Transaction.openRoot()) {
            // FluidResource fluid = tank.getResource(0);

            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inventory, FLUID_OUTPUT_SLOT);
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
                    SoundEvent soundEvent = tank.getResource(0).getFluidType().getSound(null, level, getBlockPos(), SoundActions.BUCKET_EMPTY);
                    if (soundEvent == null) {
                        // todo, make the sound dependent on fluidtype in the future
                        soundEvent = tank.getResource(0).is(FluidTags.LAVA) ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL;
                    }
                    level.playSound(null, getBlockPos(), soundEvent, SoundSource.BLOCKS, 1.0f, 1.0f);
                } else if (fluidMoved == ChemicalFluidType.BOTTLE_VOLUME) {
                    level.playSound(null, getBlockPos(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);
                }
            }
        }
    }

    /// Answers: "Can fluid be transferred to the item in this basin's inventory slot?"
    private boolean hasFluidCapability(int index) {
        return !inventory.getResource(index).isEmpty()
                && ItemAccess.forHandlerIndex(inventory, index).getCapability(Capabilities.Fluid.ITEM) != null;
    }

    private boolean hasFluidItemStackInSlot() {
        return hasFluidCapability(FLUID_INPUT_SLOT)
                && ItemAccess.forHandlerIndex(inventory, FLUID_INPUT_SLOT).getCapability(Capabilities.Fluid.ITEM).getAmountAsInt(0) != 0;
    }

    @Override
    public void tick(Level pLevel, BlockPos pPos, BlockState pState) {
        super.tick(pLevel, pPos, pState);

        // prevent an open transaction on the same thread from calling fill or empty across ticks?
        if (Transaction.getLifecycle() != Lifecycle.NONE) return;

        // while this is not really that efficient, it avoids some of the tricky
        // problems with putting fill and empty logic in onContentsChanged:
        // because items can change in-slot during a transaction, unwanted calls are triggered
        if (hasFluidItemStackInSlot()) {
            FluidHelpers.fillTank(inventory, tank, pLevel, pPos, FLUID_INPUT_SLOT);
        } else if (hasFluidCapability(FLUID_OUTPUT_SLOT)) {
            FluidHelpers.emptyTank(inventory, tank, pLevel, pPos, FLUID_OUTPUT_SLOT);
        }
    }

    // todo, modify the two methods below in accordance with the JSON files
    private void extractFluidForCrafting() {
        try(Transaction transaction = Transaction.openRoot()) {
            tank.extract(tank.getResource(0), 1000, transaction);
            transaction.commit();
        }
    }

    public double getLnK() {
        return lnK;
    }

    public double getLnQ() {
        return lnQ;
    }

    public boolean hasReaction() {
        return hasRxn;
    }

    public int getTankCapacity() {
        return TANK_CAPACITY;
    }
}
