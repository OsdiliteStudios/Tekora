package net.osdilites.tekora.recipes;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import javax.annotation.Nullable;

import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.StacksResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.data.SoluteKey;
import net.osdilites.tekora.data.Solutes;
import net.osdilites.tekora.data.TekoraComponents;
import net.osdilites.tekora.recipes.ingredient.Catalyst;
import net.osdilites.tekora.recipes.ingredient.Chemical;
import net.osdilites.tekora.recipes.ingredient.ChemicalIngredient;
import net.osdilites.tekora.recipes.ingredient.MaterialIngredient;
import net.osdilites.tekora.recipes.ingredient.SoluteIngredient;

public class ReactionRecipeHelpers {

    /* Pipeline
     * recipeInputs + initialStates -> fillStates* -> lnQ vs lnK -> modifyInventories (transaction)
     * 
     * *fillStates be called only when the active reaction recipe changes
     * **lnQ, lnK, and rateTicks from ReactionRecipe could possibly use a rewrite
     *
     * note, pipeline currently only considers solvents to be non-solids. 
     * irl solid solvents exist, though the current reactionRecipe schema uses 
     * only fluidIngredients for solvents, which is fine enough
     *
     */
    
    /// The output from comparing lnQ with lnK.
    public static class ReactionDirection {
        public static final int REVERSE = 1, EQUAL = 0, FORWARD = -1;
    }

    /// this is more so to communicate why a reaction craft "fails"
    public enum ReactionStatus {
        IDLE,    // any other reason to stop
        ACTIVE,
        STALLED, // no slots to insert into
        EMPTY,   // missing ingredient(s) for given direction
    }

    public enum ReactionSide {
        REACTANTS,
        PRODUCTS,
    }

    // initialize only once for each side of the chemical reaction.
    public static class ReactionMap {

        // I considered using a manual implementation of a hashmap 
        // using only primitives C++ style, but then I realized just how
        // much time that wastes only to save a few kilobytes. Maybe later

        private final Map<ChemicalIngredient, Integer> entryCoefficients;
        public final ReactionSide reactionSide;

        public ReactionMap(ReactionSide side) {
            this.entryCoefficients = new HashMap<>();
            this.reactionSide = side;
        }

        public boolean isReactants() {
            return reactionSide == ReactionSide.REACTANTS;
        }

        public void put(Chemical chem) {
            entryCoefficients.put(chem.chemical(), chem.coefficient());
        }

        public @Nullable Integer get(ChemicalIngredient key) {
            return entryCoefficients.get(key);
        }

        public Set<Entry<ChemicalIngredient, Integer>> entries() {
            return entryCoefficients.entrySet();
        }

        public Set<ChemicalIngredient> keys() {
            return entryCoefficients.keySet();
        }
        
        /// clearing entries should only be the case when the entity's recipes change 
        public void clear() {
            entryCoefficients.clear();
        }
    }

    /// structure supporting (hopefully) fast lookups and stores status of entity after each craft 
    /// instantiate this only once for the lifetime of the block entity supporting reaction recipes
    public static class ReactionState {

        // for if reaction recipe crafting is interrupted,
        // but the recipe doesn't immediately switch to another reaction recipe,
        // then track the last active recipe to avoid needless clearing of entries
        private int activeRecipeHash;
        private boolean hasReaction;

        private ReactionStatus status;
        private boolean hasAllReactants;
        private boolean hasAllProducts;

        // used for tracking partial production/consumption of materialIngredients
        private Map<ChemicalIngredient, Double> ingredientProgress;

        // mark when external change
        public boolean isDirty;

        public ReactionState() {
            this.ingredientProgress = new HashMap<>();
            this.status = ReactionStatus.EMPTY;
            this.hasReaction = false;
            this.isDirty = false;
        }

        public boolean hasAllReactants() {
            return this.hasAllReactants;
        }

        public boolean hasAllProducts() {
            return this.hasAllProducts;
        }

        public ReactionStatus getStatus() {
            return this.status;
        }

        public boolean matchesRecipe(ReactionRecipe recipe) {
            return this.activeRecipeHash == recipe.hashCode();
        }

        public void setRecipe(ReactionRecipe recipe) {
            this.activeRecipeHash = recipe.hashCode();
            this.hasReaction = true;
        }

        public boolean hasReaction() {
            return this.hasReaction;
        }

        public void putProgressEntry(ChemicalIngredient key) {
            ingredientProgress.putIfAbsent(key, 0.0);
        }

        /// reactionRecipe matches() method must guarantee that at least one of the sides has all of the ingredients present
        public void updateHasAllFields(ReactionContext context, Set<ChemicalIngredient> presentIngredients) {
            ReactionMap reactantMap = context.reactantMap; 
            ReactionMap productMap = context.productMap;
            this.hasAllReactants = presentIngredients.containsAll(reactantMap.keys());
            this.hasAllProducts = presentIngredients.containsAll(productMap.keys());

            if (!this.hasAllProducts && !this.hasAllReactants) {
                String msg = "hasAllReactants and hasAllProducts cannot both be false";
                // okay, I relent
                Tekora.LOGGER.error(msg);
                context.state.status = ReactionStatus.EMPTY;
            }
        }

        public void clear() {
            this.hasAllProducts = false;
            this.hasAllReactants = false;
            this.hasReaction = false;
            // note, ingredientProg is not cleared here since it
            // is possible that a reaction crafter may run out of ingredients,
            // but not change to a different recipe.

            // it would be useful to players if partial material ingredients
            // are preserved between recipes that share the same materials.
            // u could implement a way to "hard clear" upon recipe switch
        }
    }

    /// Used to restrict which indices to check and output to 
    /// for entities that share output and input in the same handler.
    public record OutputBound(int minIndex, int maxIndex) { 
        /// Bounds are inclusive.
        public OutputBound(int minIndex, int maxIndex) {
            if (minIndex > maxIndex) 
                throw new IllegalArgumentException("min > max");

            this.minIndex = minIndex < 0 ? 0 : minIndex;
            this.maxIndex = maxIndex;
        }
        public boolean inBounds(int index) {
            return (minIndex <= index) && (index <= maxIndex);
        }
    }

    // to reduce the number of arguments that need to be passed
    public static class ReactionContext {
        public ReactionMap reactantMap;
        public ReactionMap productMap;
        public ReactionState state;
        
        public ItemStacksResourceHandler inventory;
        public FluidStacksResourceHandler tank;

        public @Nullable OutputBound itemBounds;
        public @Nullable OutputBound fluidBounds;

        private ReactionRecipe recipe;

        public ReactionContext(
            ReactionRecipe recipe,
            ItemStacksResourceHandler inventoryRef,
            FluidStacksResourceHandler tankRef
        ) {
            this.recipe = recipe;
            this.reactantMap = new ReactionMap(ReactionSide.REACTANTS);
            this.productMap = new ReactionMap(ReactionSide.PRODUCTS);
            this.state = new ReactionState();
            this.inventory = inventoryRef;
            this.tank = tankRef;
            this.itemBounds = new OutputBound(0, inventoryRef.size() - 1);
            this.fluidBounds = new OutputBound(0, tankRef.size() - 1);
        }
        
        public ReactionContext(
            ReactionRecipe recipe,
            ReactionMap reactantMap,
            ReactionMap productMap,
            ReactionState state,
            ItemStacksResourceHandler inventoryRef,
            FluidStacksResourceHandler tankRef,
            @Nullable OutputBound inventoryBounds,
            @Nullable OutputBound tankBounds
        ) {
            this.recipe = recipe;
            this.reactantMap = reactantMap;
            this.productMap = productMap;
            this.state = state;
            this.inventory = inventoryRef;
            this.tank = tankRef;
            // do not pass in handlers with 0 size to this constructor.
            this.itemBounds = inventoryBounds != null ? inventoryBounds : new OutputBound(0, inventoryRef.size() - 1);
            this.fluidBounds = tankBounds != null ? tankBounds : new OutputBound(0, tankRef.size() - 1);
        }
    }



    // INITIALIZING



    private static <S, T extends DataComponentHolder & Resource> 
    void populateReactionSetFromHandler(StacksResourceHandler<S, T> handler, ReactionMap map, Set<ChemicalIngredient> presentIng) {
        for (int slot = 0; slot < handler.size(); ++slot) {
            T resource = handler.getResource(slot);
            int amount = handler.getAmountAsInt(slot);
            if (resource.isEmpty()) continue;
            
            Object resourceStack;
            boolean isItem;
            if (resource instanceof ItemResource itemResource) {
                resourceStack = itemResource.toStack(amount);
                isItem = true;
            } else if (resource instanceof FluidResource fluidResource) {
                resourceStack = fluidResource.toStack(amount);
                isItem = false;
            } else {
                String format = "Unsupported resource in %s, resource is of type %s";
                String msg = String.format(format, handler.toString(), resource.getClass().getName());
                throw new IllegalStateException(msg);
            }
            
            boolean validMaterial = false;
            // this iterates over the recipe's usually few required material ingredients,
            // so should in theory not be a big deal performance wise
            for (var entry : map.entries()) {
                ChemicalIngredient ingredient = entry.getKey();
                if (resourceStack instanceof ItemStack itemStack) {
                    validMaterial = ingredient.test(itemStack);
                } else if (resourceStack instanceof FluidStack fluidStack) {
                    validMaterial = ingredient.test(fluidStack);
                }
                if (!validMaterial) { continue; }
                presentIng.add(ingredient);
                break;
            }

            // NOTE, a material ingredient CAN also hold solutes,
            // as is the case of a solvent being consumed as an ingredient

            if (!resource.has(TekoraComponents.SOLUTES_LIST)) continue;
            Solutes soluteMap = resource.get(TekoraComponents.SOLUTES_LIST);
            for (var solute : soluteMap.dataMap().entrySet()) {
                // TODO, if other states get annexed, determine what it is based off the fluid resource properties
                // a new private method can be created to determine state based off resource properties and context
                String soluteState;
                if (!isItem) {
                    soluteState = SoluteIngredient.SOLVATED;
                    // ???
                } else {
                    soluteState = SoluteIngredient.SOLID;
                    // if the solute is an item, do I have to force it into existence as an item if outputted?
                }

                // note, there's also the case of solutes being in bucket/bottle items, which is not covered here
                ChemicalIngredient chemIng = ChemicalIngredient.of(solute.getKey(), soluteState);
                Integer coeff = map.get(chemIng);
                if (coeff == null) continue;
                presentIng.add(chemIng);
            }
        }
    }

    private static void updateReactionStateFromHandler(ReactionContext context) {
        Set<ChemicalIngredient> presentIngredients = new HashSet<>();

        populateReactionSetFromHandler(context.inventory, context.reactantMap, presentIngredients);
        populateReactionSetFromHandler(context.tank, context.reactantMap, presentIngredients);
        
        populateReactionSetFromHandler(context.inventory, context.productMap, presentIngredients);
        populateReactionSetFromHandler(context.tank, context.productMap, presentIngredients);

        // only need to know which side of the reaction has all of the ingredients

        // note, if extraction only happens if prog is <= 0, then this may not be necessary
        // (a recipe not matching due to item missing in handler will not run anyways)
        presentIngredients.addAll(context.state.ingredientProgress.keySet());      
        context.state.updateHasAllFields(context, presentIngredients);
    }


    /** 
     * Initializes the ReactionState object referenced by the ReactionContext argument with
     * information from the given recipe.
     * note, only call this fill method when the recipe changes 
     * @param recipe the recipe to fill state from.
     * @param solventVolume is volume of the fluid in tank
     * @param context is object to write ReactionMap and ReactionState info to
     */
    public static void fillReactionState(double solventVolume, ReactionContext context) {
        // these are references, not copies.
        ReactionRecipe recipe = context.recipe;

        List<Chemical> reactantChemicals = recipe.reactants();
        List<Chemical> productChemicals = recipe.products();

        if (reactantChemicals.isEmpty() || productChemicals.isEmpty()) {
            throw new IllegalStateException("recipeChemicals shouldn't be empty");
        }

        if (!context.state.matchesRecipe(recipe)) {
            // clear the map objects since they are reused across recipe changes
            context.reactantMap.clear();
            context.productMap.clear();
        }

        // default initialize state's entries; totals for each are computed on another pass thru handlers
        // progress entries are only used to track "decimal" amts of material, since only int counts for items/fluids allowed 
        reactantChemicals.forEach(chem -> {
            context.reactantMap.put(chem);
            ChemicalIngredient ing = chem.chemical();
            if (ing.isMaterial()) context.state.putProgressEntry(ing);
        });
        productChemicals.forEach(chem -> {
            context.productMap.put(chem);
            ChemicalIngredient ing = chem.chemical();
            if (ing.isMaterial()) context.state.putProgressEntry(ing);
        });

        updateReactionStateFromHandler(context);
        context.state.setRecipe(recipe);

        // note, reaction recipe only has one solvent field.
    }



    // CRAFTING



    /**
     * Returns resource whose solute is changed.
     * @param withFunc should be given (res, solutes) -> resource.with(...) 
     * @return the new resource with modified solutes map, since resources are immutable
    */
    private static <T extends DataComponentHolder & Resource> 
    T withNewSolutes(T original, SoluteKey key, double change, BiFunction<T, Solutes, T> withFunc) {
        Map<SoluteKey, Double> updatedMap;
        var type = TekoraComponents.SOLUTES_LIST;
        if (original.has(type)) {
            Solutes solutes = original.get(type);
            updatedMap = new HashMap<>(solutes.dataMap());
        } else {
            updatedMap = new HashMap<>();
        }
        double next = updatedMap.getOrDefault(key, 0.0) + change;
        if (next <= 0) {
            // todo, may have to return the amount still due, to prevent "underflows" from being valid input,
            // or to consume an identical solute in another item/fluid 
            updatedMap.remove(key);
        } else {
            updatedMap.put(key, next);
        }
        Solutes nextSolutes = new Solutes(Map.copyOf(updatedMap));
        return withFunc.apply(original, nextSolutes);
    }

    // note, these get only the first resource that an ingredient accepts, so if there is
    // a material ingredient with more than one matching resource, these will not work.
    // assume that ingredients are 1-to-1 w/ resources if this still works

    private static Optional<ItemResource> getItemResource(MaterialIngredient materialIng) {
        if (!materialIng.isItem()) return Optional.empty();
        Ingredient ingredient = materialIng.asItem();
        return Optional.of(ItemResource.of(ingredient.getValues().get(0)));
    }

    private static Optional<FluidResource> getFluidResource(MaterialIngredient materialIng) {
        if (!materialIng.isFluid()) return Optional.empty();
        FluidIngredient ingredient = materialIng.asFluid();
        return Optional.of(FluidResource.of(ingredient.fluids().get(0)));
    }



    private static <S, T extends DataComponentHolder & Resource> 
    int findResourceInHandler(StacksResourceHandler<S, T> handler, ChemicalIngredient chemIng) {
        for (int index = 0; index < handler.size(); ++index) {
            T currResource = handler.getResource(index);
            int count = handler.getAmountAsInt(index);

            if (currResource.isEmpty()) { continue; }

            // instanceof necessary with how test functions are parameterized
            boolean isMatchingMaterial = 
                currResource instanceof ItemResource itemResource 
                && chemIng.test(itemResource.toStack(count)) ||
                currResource instanceof FluidResource fluidResource
                && chemIng.test(fluidResource.toStack(count));

            if (chemIng.isMaterial() && isMatchingMaterial) {
                return index;
            } else if (chemIng.isSolute() && currResource.has(TekoraComponents.SOLUTES_LIST)) {
                Solutes soluteMap = currResource.get(TekoraComponents.SOLUTES_LIST);
                for (var solute : soluteMap.dataMap().entrySet()) {
                    if (chemIng.test(solute.getKey())) return index;
                }
            }
        }
        // not found!
        return -1;
    }


    
    private enum TransactionAction { 
        CANCEL, 
        IGNORE, 
        GOOD,
    }



    private static class SolventContext {
        public int slot;
        public FluidResource resource;
    }

    // the solvent ingredient must be gotten from the recipe itself.
    private static SolventContext solventInfoFromTank(FluidStacksResourceHandler tank, FluidIngredient solventIng) {
        // find valid solvent slot
        SolventContext solvent = new SolventContext();
        solvent.slot = -1;
        solvent.resource = FluidResource.EMPTY;
        for (int slot = 0; slot < tank.size(); ++slot) {
            FluidResource resource = tank.getResource(slot);
            boolean matchingSolvent = solventIng.test(resource.toStack(1));
            if (!resource.isEmpty() && matchingSolvent) {
                solvent.resource = resource;
                solvent.slot = slot;
                break;
            }
        }
        return solvent;
    }

    
    // this exists because of someone's petty nitpick with function arguments
    private static class ExtractContext<S, T extends DataComponentHolder & Resource> { 
        // required for generic extract function
        BiFunction<T, Solutes, T> withFunc;
        StacksResourceHandler<S, T> handler;

        SolventContext solventContext;
        // to subtract from material progress
        Map<ChemicalIngredient, Double> reactionProg;

        public ExtractContext(StacksResourceHandler<S, T> handler, BiFunction<T, Solutes, T> withFunc) { 
            this.handler = handler;
            this.withFunc = withFunc;
        }
        public ExtractContext<S, T> with(SolventContext solventContext, Map<ChemicalIngredient, Double> reactionProg) {
            this.solventContext = solventContext;
            this.reactionProg = reactionProg;
            return this;
        }
    }



    // whatever the calling function provides as a slot, the resource MUST be there.
    // otherwise, have to reevaluate invariants.
    private static <S, T extends DataComponentHolder & Resource>
    TransactionAction attemptExtract(
        ExtractContext<S, T> context,
        ChemicalIngredient chemIng,
        double amtConsumed,
        int slot,
        Transaction simTransaction
    ) {
        if (slot < 0) {
            // check findResourceInHandler
            Tekora.LOGGER.error("really? can't find?", new IllegalStateException());
            return TransactionAction.CANCEL;
        }
        if (amtConsumed < 0.0) throw new IllegalArgumentException("amtConsumed < 0.0");

        StacksResourceHandler<S, T> handler = context.handler;
        SolventContext solventInfo = context.solventContext;
        BiFunction<T, Solutes, T> withFunc = context.withFunc;
        Map<ChemicalIngredient, Double> reactionProg = context.reactionProg;

        T resource = handler.getResource(slot);
        int count = handler.getAmountAsInt(slot);

        // repeated note, only materials need reactionProg 
        boolean hasPartialAmt = reactionProg.get(chemIng) != null && chemIng.isMaterial();

        if (ResourceHandlerUtil.isEmpty(resource, count) && !hasPartialAmt) {
            // check findResourceInHandler
            Tekora.LOGGER.error("resource is empty despite valid slot index", new IllegalStateException());
            return TransactionAction.CANCEL;
        }

        if (chemIng.isSolute()) {
            var solIng = chemIng.asSoluteIngredient();

            // the resource should contain solutes component to decrement; invariant violated otherwise
            if (!resource.has(TekoraComponents.SOLUTES_LIST)) {
                Tekora.LOGGER.error("no solutes? " + resource.toString());
                return TransactionAction.CANCEL;
            }

            T newResource = withNewSolutes(resource, solIng.value(), -amtConsumed, withFunc);

            // replacement
            int extracted = handler.extract(slot, resource, count, simTransaction);
            int inserted = handler.insert(slot, newResource, count, simTransaction);
            
            // update the reference for inserts later, in case checking
            // of solutes in the solvent has to be done for the solvent explicitly
            if (newResource instanceof FluidResource fluidRes && solventInfo.slot == slot) {
                solventInfo.resource = fluidRes;
            }

            if (extracted != inserted) {
                Tekora.LOGGER.error("cannot replace solute item");
                return TransactionAction.CANCEL;
            }
            
        } else if (chemIng.isMaterial()) {
            // ...reliant on parent function maintaining invariant that
            // handler matches with found ingredient

            MaterialIngredient matIng = chemIng.asMaterial();

            /* uncomment below block if there's ever a mysterious error relating to extracting material ingredients
            boolean matchesIngredient = false;
            if (matIng.isItem()) {
                ItemResource itemResource = (ItemResource) resource;
                matchesIngredient = matIng.asItem().test(itemResource.toStack(count));
            } else if (matIng.isFluid()) {
                FluidResource fluidResource = (FluidResource) resource;
                matchesIngredient = matIng.asFluid().test(fluidResource.toStack(count));
            } else {
                Tekora.LOGGER.error("attemptExtract(): material and handler do not match", new IllegalStateException());
                return TransactionAction.CANCEL;
            }

            // check findResourceInHandler
            if (!matchesIngredient) {
                Tekora.LOGGER.error("attemptExtract(): matchesIngredient false, provided slot is wrong");
                return TransactionAction.CANCEL;
            }
            // */

            // the "fractional" amount of the material
            double currProg = reactionProg.getOrDefault(chemIng, 0.0);
            double nextProg = currProg - amtConsumed;

            // negative nextProg -> extract at least 1 whole item/unit out 
            if (nextProg > 0) {
                reactionProg.put(chemIng, nextProg);
                return TransactionAction.GOOD;
            }

            // round to the "most negative" integer
            int amtDue = Math.abs((int)Math.floor(nextProg));

            // note, if this material is also a solvent, it should not be reduced to zero (for now).
            int solventCount = handler.getAmountAsInt(solventInfo.slot);
            if (solventInfo.slot == slot && solventCount - amtDue <= 1) {
                // redundant check if above checks are complete
                if (matIng.isFluid() && matIng.asFluid().test(solventInfo.resource.toStack(count)))
                Tekora.LOGGER.debug("solvated ingredients must force solventVolume to be above 0");
                return TransactionAction.CANCEL;
            }

            for (int extractSlot = slot; extractSlot < handler.size(); ++extractSlot) {
                int extracted = handler.extract(extractSlot, resource, amtDue, simTransaction);
                amtDue -= extracted;
                if (amtDue == 0) { 
                    break;
                } else if (amtDue < 0) {
                    Tekora.LOGGER.error("overextracted on slot %s: %s", extractSlot, amtDue);
                    break;
                }
            }
            if (amtDue > 0) {
                Tekora.LOGGER.debug("cannot replace extract, mat item");
                return TransactionAction.CANCEL;
            }
            // next prog is not positive. newProg should be positive. -2.75 - (-3.0) = .25
            double newProg = nextProg - Math.floor(nextProg);
            if (newProg < 0.0) throw new IllegalStateException("newProg < 0.0");
            reactionProg.put(chemIng, newProg);
        }
        
        return TransactionAction.GOOD;
    }



    private static TransactionAction attemptInsertSolute(
        ChemicalIngredient chemIng,
        SolventContext solventData,
        ReactionContext dat,
        double amtProduced,
        Transaction simTransaction
    ) {
        SoluteIngredient soluteIng = chemIng.asSoluteIngredient();
        int solventSlot = solventData.slot;
        // please make sure that this is updated by the other insert function,
        // or else the transaction gets canceled or inserting is ignored
        FluidResource solventResource = solventData.resource;

        switch (soluteIng.state()) {
            case SoluteIngredient.SOLVATED:
                if (solventSlot < 0) {
                    // no solvent checking expected of the caller; this is a normal case
                    Tekora.LOGGER.debug("can't find solvent slot");
                    return TransactionAction.CANCEL;
                }
                
                FluidResource newResource = withNewSolutes(solventResource, soluteIng.value(), amtProduced,
                    (res, sol) -> res.with(TekoraComponents.SOLUTES_LIST, sol));
                int currCount = dat.tank.getAmountAsInt(solventSlot);
                // replacement
                int extracted = dat.tank.extract(solventSlot, solventResource, currCount, simTransaction);
                int inserted = dat.tank.insert(solventSlot, newResource, currCount, simTransaction);
                // update the reference for next, directly in the solvent context object
                solventData.resource = newResource;
                if (extracted != inserted) {
                    return TransactionAction.CANCEL;
                }
                break;
            // solutes inside a solid are a thing. called alloys. hmm...
            case SoluteIngredient.SOLID:
                // Note ignore for now
                // probably involves replacing items with datacomponent,
                // or outputting into a fluid, like precipitates 
                break;
            default:
                // todo, cases for other states?
                break;
        }
        return TransactionAction.GOOD;
    }



    private static <S, T extends DataComponentHolder & Resource>
    int insertResource(
        T resource,
        int initialAmt, 
        StacksResourceHandler<S, T> handler, 
        @Nullable OutputBound bound, 
        Transaction simTransaction
    ) {
        int amtRemaining = initialAmt;
        int inserted = 0;
        final int firstItemOutputSlot = bound == null ? 0 : bound.minIndex();
        final int lastItemOutputSlot = bound == null ? handler.size() - 1 : bound.maxIndex(); 
        for (int slot = firstItemOutputSlot; slot <= lastItemOutputSlot; ++slot) {
            inserted += handler.insert(slot, resource, amtRemaining, simTransaction);
            amtRemaining -= inserted;
            if (amtRemaining <= 0) {
                break;
                // otherwise, attempt an insert in the next slot
            }
        }
        return inserted;
    }



    private static TransactionAction attemptInsertMaterial(
        ChemicalIngredient chemIng,
        SolventContext solventContext,
        Map<ChemicalIngredient, Double> reactionProg,
        ReactionContext dat,
        double amtProduced,
        Transaction simTransaction
    ) {
        MaterialIngredient matIng = chemIng.asMaterial();

        if (amtProduced < 0.0) throw new IllegalArgumentException("amtProduced < 0");

        // the "fractional" amount of the material
        double currProg = reactionProg.getOrDefault(chemIng, 0.0);
        double nextProg = currProg + amtProduced;

        if (nextProg < 1.0) { 
            reactionProg.put(chemIng, nextProg);
            return TransactionAction.GOOD; 
        }

        int amt = (int)Math.floor(nextProg);
        int inserted;
        if (matIng.isFluid()) {
            FluidResource resource = getFluidResource(matIng).orElse(null);
            if (resource == null) {
                Tekora.LOGGER.error("can't find output resource from material");
                return TransactionAction.CANCEL;
            };
            if (resource.is(solventContext.resource.getFluid())) {
                resource = resource.with(
                    TekoraComponents.SOLUTES_LIST, 
                    solventContext.resource.get(TekoraComponents.SOLUTES_LIST))
                ;
            }
            inserted = insertResource(resource, amt, dat.tank, dat.fluidBounds, simTransaction);
        } else  {
            ItemResource resource = getItemResource(matIng).orElse(null);
            if (resource == null) {
                Tekora.LOGGER.error("can't find output resource from material");
                return TransactionAction.CANCEL;
            };
            inserted = insertResource(resource, amt, dat.inventory, dat.itemBounds, simTransaction);
        }

        if (inserted != amt) {
            Tekora.LOGGER.debug("failed to insert material");
            return TransactionAction.IGNORE;
        }

        double newProg = nextProg - Math.floor(nextProg);
        reactionProg.put(chemIng, newProg);
        return TransactionAction.GOOD;
    }



    private static boolean simulateReactionStep(
        ReactionContext dat, 
        int direction, 
        double rateTicks, 
        Map<ChemicalIngredient, Double> reactionProg,
        Transaction transaction
    ) {        
        ReactionMap inputState, outputState;
        boolean inputHasAll = false;
        switch (direction) {
            case ReactionDirection.FORWARD:
                inputState = dat.reactantMap;
                inputHasAll = dat.state.hasAllReactants();
                outputState = dat.productMap;
                break;
            case ReactionDirection.REVERSE:
                inputState = dat.productMap;
                inputHasAll = dat.state.hasAllProducts();
                outputState = dat.reactantMap;
                break;
            case ReactionDirection.EQUAL:
            default:
                dat.state.status = ReactionStatus.IDLE;
                Tekora.LOGGER.debug("directionless");
                return false;
        }
        if (!inputHasAll) {
            String format = "not all present for input side\nreactant : %s | products : %s\n";
            Tekora.LOGGER.debug(String.format(format, dat.state.hasAllReactants(), dat.state.hasAllProducts()));
            dat.state.status = ReactionStatus.EMPTY;
            return false;
        }

        // nahh what if I did a funny thing where I brought back lookup sets but only
        // had them for this function. I'd iterate through handlers once,
        // checking each slot to see if they are an ingredient for the input
        // side of the reaction, and saving their slot index in a map
        // so I won't have to iterate through checked slots multiple times
        // It'd still be O(nm), but with lower constant, and this is a micro-optimization
        // (thus profiling should be done to ensure this change is actually significant)

        SolventContext solventContext = solventInfoFromTank(dat.tank, dat.recipe.solvent());

        try (Transaction simTransaction = Transaction.open(transaction)) {
            
            boolean isExtractedAll = true;
            for (var entry : inputState.entries()) {
                ChemicalIngredient chemIng = entry.getKey();
                double coefficient = entry.getValue();
                double amtConsumed = coefficient * rateTicks;

                int inventoryIdx = findResourceInHandler(dat.inventory, chemIng);
                int tankIdx = findResourceInHandler(dat.tank, chemIng);
                boolean presentInInventory = inventoryIdx != -1;
                boolean presentInTank = tankIdx != -1;

                Tekora.LOGGER.debug(String.format("inv | tank : %s | %s\n", presentInInventory, presentInTank));

                TransactionAction action;

                if (presentInInventory) {
                    var args = new ExtractContext<>(dat.inventory, (res, sol) -> res.with(TekoraComponents.SOLUTES_LIST, sol));
                    action = attemptExtract(args.with(solventContext, reactionProg), chemIng, amtConsumed, inventoryIdx, simTransaction);
                } else if (presentInTank) {
                    var args = new ExtractContext<>(dat.tank, (res, sol) -> res.with(TekoraComponents.SOLUTES_LIST, sol));
                    action = attemptExtract(args.with(solventContext, reactionProg), chemIng, amtConsumed, tankIdx, simTransaction);
                } else {
                    // this can happen normally.
                    Tekora.LOGGER.debug(chemIng.toString() + " can't be found in both handlers.");
                    isExtractedAll = false;
                    break;
                }

                if (action == TransactionAction.CANCEL) {
                    isExtractedAll = false;
                    break;
                } else if (action == TransactionAction.IGNORE) {
                    continue;
                }
            }

            if (!isExtractedAll) { 
                dat.state.status = ReactionStatus.EMPTY;
                // expected since there isn't enough of a resource present in the handlers
                Tekora.LOGGER.debug("cannot extract all inputs");
                simTransaction.close();
                return false; 
            }

            for (var entry : outputState.entries()) {
                ChemicalIngredient chemIng = entry.getKey();
                double coefficient = entry.getValue();
                double amtProduced = coefficient * rateTicks;

                TransactionAction action;
                if (chemIng.isSolute()) {
                    // solvated solutes virtually never deal with overflow.
                    action = attemptInsertSolute(chemIng, solventContext, dat, amtProduced, simTransaction);
                } else if (chemIng.isMaterial()) {
                    action = attemptInsertMaterial(chemIng, solventContext, reactionProg, dat, amtProduced, simTransaction);
                } else {
                    // this shouldn't happen.
                    Tekora.LOGGER.error(chemIng.toString() + " is neither solute nor material.");
                    dat.state.status = ReactionStatus.STALLED;
                    return false;
                }

                if (action == TransactionAction.CANCEL) {
                    // note, could instead consider having some sort of "overflow" behavior
                    // that depends on the block entity implementing reaction recipes
                    dat.state.status = ReactionStatus.STALLED;
                    Tekora.LOGGER.debug("reaction stalled");
                    return false;
                } else if (action == TransactionAction.IGNORE) {
                    continue;
                }
            }
            // success, mark this as worth updating/saving
            dat.state.isDirty = true;
            simTransaction.commit();
        }

        dat.state.status = ReactionStatus.ACTIVE;
        return true;
    }


    /**
     * Attempts a craft based on the ReactionMap for both item and fluid handlers, 
     * mutating the ReactionState's data on call. Handlers are not modified if the 
     * underlying transaction fails.  
     * Additional information can be found by checking ReactionState's status field.  
     * @param dat The ReactionContext to use for this transaction. 
        This must be initialized with recipe data before calling this function.
     * @param direction The direction of the reaction from comparing lnQ with lnK.
     * @param rateTicks How much of the output will be produced this tick.
     * @return Whether the transaction succeeded.
     */
    public static boolean modifyCrafterHandlers(ReactionContext dat, int direction, double rateTicks) {
        boolean success;
        try (Transaction transaction = Transaction.openRoot()) {
            var progSnapshot = dat.state.ingredientProgress.entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey(), e -> e.getValue()));
            success = simulateReactionStep(dat, direction, rateTicks, progSnapshot, transaction);

            if (success) {
                transaction.commit();
                dat.state.ingredientProgress = progSnapshot;
            } else {
                transaction.close();
            }
        }
        // this should update regardless of whether the transaction succeeded, since 
        // new valid inputs (refilling) could be added between transactions. 
        updateReactionStateFromHandler(dat);
        return success;
    }

    /// Returns the activation energy reduced if a catalyst is present in the handler, or 0.0 otherwise.
    public static <S, T extends DataComponentHolder & Resource> 
    double getHeterogenousCatalystReduction(ReactionRecipe recipe, StacksResourceHandler<S, T> handler) {
        Catalyst catalyst = recipe.catalyst();
        int slot = findResourceInHandler(handler, catalyst.catalyst());
        return slot != -1 ? catalyst.energyRed() : 0.0;
    }

    /// Returns the first ingredient present on both sides of the reaction, or null otherwise.
    public static Optional<ChemicalIngredient> getHomogenousCatalyst(ReactionContext context) {
        // finding the homogenous catalyst is essentially finding the intersection of 2 sets,
        // except this is limited to just one catalyst (for now)
        var prodKeys = context.productMap.keys();
        for (ChemicalIngredient chemIng : context.reactantMap.keys()) {
            if (prodKeys.contains(chemIng)) {
                return Optional.of(chemIng);
            }
        }
        return Optional.empty();
    }

    // */
}
