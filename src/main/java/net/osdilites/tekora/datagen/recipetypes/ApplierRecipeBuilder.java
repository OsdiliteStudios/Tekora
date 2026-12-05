package net.osdilites.tekora.datagen.recipetypes;

import net.minecraft.core.Holder;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.osdilites.tekora.recipes.ApplyingRecipe;

public class ApplierRecipeBuilder extends AbstractTekoraRecipeBuilder {
    private final RecipeCategory category;
    private final Ingredient ingredient;
    private final ItemStackTemplate result;
    private final double cutTorque;
    private final double ratedVelocity;
    private final Ingredient deployed;
    private final boolean isConsumed;

    protected ApplierRecipeBuilder(RecipeCategory category, Ingredient ingredient, Ingredient deployed, ItemStackTemplate result, double cutTorque, double ratedVelocity, boolean consumeDeployed) {
        this.category = category;
        this.ingredient = ingredient;
        this.deployed = deployed;
        this.result = result;
        this.cutTorque = cutTorque;
        this.ratedVelocity = ratedVelocity;
        this.isConsumed = consumeDeployed;
    }

    public static ApplierRecipeBuilder applyingBuilder(RecipeCategory category, Ingredient ingredient, Ingredient deployed, Item result, double cutTorque, double ratedVelocity, boolean consumeDeployed) {
        return new ApplierRecipeBuilder(category, ingredient, deployed, new ItemStackTemplate(result), cutTorque, ratedVelocity, consumeDeployed);
    }

    public static ApplierRecipeBuilder applyingBuilder(RecipeCategory category, Ingredient ingredient, Ingredient deployed, Holder<Item> result, double cutTorque, double ratedVelocity, boolean consumeDeployed) {
        return new ApplierRecipeBuilder(category, ingredient, deployed, new ItemStackTemplate(result), cutTorque, ratedVelocity, consumeDeployed);
    }

    @Override
    public ResourceKey<Recipe<?>> defaultId() {
        return RecipeBuilder.getDefaultRecipeId(result);
    }

    @Override 
    public void save(RecipeOutput output, ResourceKey<Recipe<?>> id) {
        ApplyingRecipe recipe = new ApplyingRecipe(ingredient, deployed, result, cutTorque, ratedVelocity, isConsumed);
        output.accept(id, recipe, this.advancementBuilder.build(output, id, this.category));
    }

    public void save(RecipeOutput output) {
        save(output, defaultId());
    }
}
