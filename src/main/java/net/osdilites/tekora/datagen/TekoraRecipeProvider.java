package net.osdilites.tekora.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.block.TekoraBlocks;
import net.osdilites.tekora.data.SoluteKey;
import net.osdilites.tekora.datagen.recipetypes.ApplierRecipeBuilder;
import net.osdilites.tekora.datagen.recipetypes.PrintingRecipeBuilder;
import net.osdilites.tekora.datagen.recipetypes.ReactionRecipeBuilder;
import net.osdilites.tekora.datagen.tags.TekoraTags;
import net.osdilites.tekora.item.TekoraItems;
import net.osdilites.tekora.recipes.ingredient.Catalyst;
import net.osdilites.tekora.recipes.ingredient.Chemical;
import net.osdilites.tekora.recipes.ingredient.ChemicalIngredient;
import net.osdilites.tekora.recipes.ingredient.SoluteIngredient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class TekoraRecipeProvider extends RecipeProvider {
    private static long reactionId = 1;
    public TekoraRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
            super(packOutput, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput recipeOutput) {
            return new TekoraRecipeProvider(provider, recipeOutput);
        }

        @Override
        public String getName() {
            return "Tekora Recipes";
        }
    }

    @Override
    protected void buildRecipes() {
        // todo, make it so that the Wrench can be used as an upgrader machineType item.
        shaped(RecipeCategory.TOOLS, TekoraItems.WRENCH.get())
                .pattern("P P")
                .pattern(" S ")
                .pattern(" S ")
                .define('P', TekoraItems.STEEL_PLATE.get())
                .define('S', Items.STICK)
                .unlockedBy("has_steel_plate", has(TekoraItems.STEEL_PLATE.get()))
                .save(output);

        shaped(RecipeCategory.MISC, TekoraBlocks.DEPOT.get())
                .pattern("ICI")
                .pattern("ICI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('C', Blocks.COBBLESTONE.asItem())
                .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
                .save(output);

        shaped(RecipeCategory.MISC, TekoraBlocks.BASIN.get())
                .pattern("C C")
                .pattern("ICI")
                .define('I', TekoraTags.Items.PLATES_STEEL)
                .define('C', Blocks.COBBLESTONE.asItem())
                .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
                .save(output);

        shaped(RecipeCategory.TOOLS, TekoraBlocks.STEEL_BLOCK.get())
                .pattern("PPP")
                .pattern("PPP")
                .pattern("PPP")
                .define('P', TekoraItems.STEEL_INGOT.get())
                .unlockedBy("has_steel_ingot", has(TekoraItems.STEEL_INGOT.get()))
                .save(output);



        buildAxeLogStrippingRecipes();
        // todo, waxing and axe scraping (copper) recipes

        // bypass turning some blocks into paths first, for "convenience"
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.MISC, 
                Ingredient.of(Items.DIRT, Items.MYCELIUM, Items.PODZOL, Items.GRASS_BLOCK, Items.DIRT_PATH), 
                tag(ItemTags.HOES), 
                Items.FARMLAND, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/to_farmland");
        // cracked?
        new ApplierRecipeBuilder(RecipeCategory.BREWING, 
                Ingredient.of(Items.NETHER_WART_BLOCK), 
                tag(ItemTags.HOES), 
                new ItemStackTemplate(Items.NETHER_WART, 9), 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/to_path");

        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.MISC, 
                Ingredient.of(Items.ROOTED_DIRT, Items.COARSE_DIRT), 
                tag(ItemTags.HOES), 
                Items.DIRT, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/to_dirt");
        
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.MISC, 
                Ingredient.of(Items.GRASS_BLOCK, Items.MYCELIUM, Items.PODZOL), 
                tag(ItemTags.SHOVELS), 
                Items.DIRT_PATH, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/to_dirt_path");
        
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.MISC, 
                Ingredient.of(Items.SNOW), 
                tag(ItemTags.SHOVELS), 
                Items.SNOWBALL, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/snow_to_snowball");
        
        new ApplierRecipeBuilder(RecipeCategory.MISC, 
                Ingredient.of(Items.SNOW_BLOCK), 
                tag(ItemTags.SHOVELS), 
                new ItemStackTemplate(Items.SNOWBALL, 4), 
                1.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/snow_to_snowballs");
        
        new ApplierRecipeBuilder(RecipeCategory.MISC, 
                Ingredient.of(Items.CLAY), 
                tag(ItemTags.SHOVELS), 
                new ItemStackTemplate(Items.CLAY_BALL, 4), 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/clay");
        // op, make fletcher villagers unemployable
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.MISC, 
                Ingredient.of(Items.GRAVEL), 
                tag(ItemTags.SHOVELS), 
                Items.FLINT, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/gravel");

        new ApplierRecipeBuilder(RecipeCategory.MISC, 
                tag(ItemTags.WOOL), 
                Ingredient.of(Items.SHEARS), 
                new ItemStackTemplate(Items.STRING, 4), 
                4.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/wool_to_string");
        // slightly more melon slices than player breaking on average
        new ApplierRecipeBuilder(RecipeCategory.MISC, 
                Ingredient.of(Items.MELON), 
                tag(ItemTags.AXES), 
                new ItemStackTemplate(Items.MELON_SLICE, 6), 
                4.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/melon");
        // double efficiency at the cost of durability
        new ApplierRecipeBuilder(RecipeCategory.MISC, 
                tag(ItemTags.PLANKS), 
                tag(ItemTags.AXES), 
                new ItemStackTemplate(Items.STICK, 4), 
                4.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/planks");
        
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.MISC, 
                Ingredient.of(Items.BAMBOO), 
                tag(ItemTags.AXES), 
                Items.STICK, 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/bamboo");
        // extract string out of cobwebs at the cost of durability
        new ApplierRecipeBuilder(RecipeCategory.MISC, 
                Ingredient.of(Items.COBWEB), 
                Ingredient.of(Items.SHEARS), 
                new ItemStackTemplate(Items.STRING, 4), 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/cobweb_to_string");
        
        // non-tool recipes

        new ApplierRecipeBuilder(RecipeCategory.MISC,
                Ingredient.of(Items.SUGAR_CANE), 
                Ingredient.of(Items.SUGAR_CANE), 
                new ItemStackTemplate(Items.PAPER, 2), 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/paper");
        
        new ApplierRecipeBuilder(RecipeCategory.BREWING,
                Ingredient.of(Items.GLASS), 
                Ingredient.of(Items.GLASS), 
                new ItemStackTemplate(Items.GLASS_BOTTLE, 2), 
                6.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/glass_bottle");

        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.REDSTONE, 
                tag(ItemTags.STONE_CRAFTING_MATERIALS), 
                Ingredient.of(Items.STICK), 
                Items.LEVER, 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/lever");
        // an alternate way to craft tripwire hooks with stone instead planks? yes
        new ApplierRecipeBuilder(RecipeCategory.REDSTONE, 
                Ingredient.of(Items.LEVER), 
                Ingredient.of(Items.IRON_INGOT), 
                new ItemStackTemplate(Items.TRIPWIRE_HOOK, 2), 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/hook");

        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.BUILDING_BLOCKS, 
                Ingredient.of(Items.CARVED_PUMPKIN), 
                Ingredient.of(Items.TORCH), 
                Items.JACK_O_LANTERN, 
                1.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/jack");

        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.BUILDING_BLOCKS, 
                Ingredient.of(Items.DIORITE), 
                Ingredient.of(Items.QUARTZ), 
                Items.GRANITE, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/granite");

        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.BUILDING_BLOCKS, 
                Ingredient.of(Items.COBBLESTONE), 
                Ingredient.of(Items.QUARTZ), 
                Items.DIORITE, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/diorite");
        
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.BUILDING_BLOCKS, 
                Ingredient.of(Items.DIORITE), 
                Ingredient.of(Items.COBBLESTONE), 
                Items.ANDESITE, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/andesite");
        // the other way?
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.BUILDING_BLOCKS, 
                Ingredient.of(Items.COBBLESTONE), 
                Ingredient.of(Items.DIORITE), 
                Items.ANDESITE, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/andesite_reverse");
        
        new ApplierRecipeBuilder(RecipeCategory.DECORATIONS, 
                Ingredient.of(Items.STICK), 
                Ingredient.of(Items.COAL), 
                new ItemStackTemplate(Items.TORCH, 6), 
                1.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/torch");

        new ApplierRecipeBuilder(RecipeCategory.DECORATIONS, 
                Ingredient.of(Items.POPPED_CHORUS_FRUIT), 
                Ingredient.of(Items.BLAZE_ROD), 
                new ItemStackTemplate(Items.END_ROD, 4), 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/end_rod");
        
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.DECORATIONS, 
                Ingredient.of(Items.STRING), 
                Ingredient.of(Items.HONEYCOMB), 
                Items.CANDLE, 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/candle");
        
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.DECORATIONS, 
                Ingredient.of(Items.ITEM_FRAME), 
                Ingredient.of(Items.GLOW_INK_SAC), 
                Items.GLOW_ITEM_FRAME, 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/glow_frame");
        
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.BUILDING_BLOCKS, 
                Ingredient.of(Items.MUD), 
                Ingredient.of(Items.WHEAT), 
                Items.PACKED_MUD, 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/packed_mud");
        
        new ApplierRecipeBuilder(RecipeCategory.REDSTONE, 
                Ingredient.of(Items.STICK), 
                Ingredient.of(Items.REDSTONE), 
                new ItemStackTemplate(Items.REDSTONE_TORCH, 6), 
                1.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/redstone_torch");

        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.REDSTONE, 
                Ingredient.of(Items.PISTON), 
                Ingredient.of(Items.SLIME_BALL), 
                Items.STICKY_PISTON, 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/sticky_piston");
        
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.BUILDING_BLOCKS, 
                Ingredient.of(Items.CHEST), 
                Ingredient.of(Items.TRIPWIRE_HOOK), 
                Items.TRAPPED_CHEST, 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/trapped_chest");
        
        // cba to do transportation category

        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.BUILDING_BLOCKS, 
                tag(ItemTags.METAL_NUGGETS), 
                Ingredient.of(Items.PAPER), 
                Items.NAME_TAG, 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/name_tag");
        
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.BUILDING_BLOCKS, 
                Ingredient.of(Items.LEATHER), 
                Ingredient.of(Items.STRING), 
                Items.BUNDLE, 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/bundle");
        
        ApplierRecipeBuilder.applyingBuilder(RecipeCategory.BREWING, 
                Ingredient.of(Items.BLAZE_POWDER), 
                Ingredient.of(Items.SLIME_BALL), 
                Items.MAGMA_CREAM, 
                2.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/magma_cream");
        


        buildBannerPrintingRecipes();

        PrintingRecipeBuilder.printingBuilder(RecipeCategory.MISC, Ingredient.of(Items.NAME_TAG), Items.NAME_TAG, 4.0, 0.2)
                .unlockedBy("has_name_tag", has(Items.NAME_TAG))
                .save(output, "tekora:printing/name_tag");

        PrintingRecipeBuilder.printingBuilder(RecipeCategory.MISC, Ingredient.of(Items.BOOK), Items.WRITTEN_BOOK, 4.0, 0.2)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(output, "tekora:printing/print_book");

        PrintingRecipeBuilder.printingBuilder(RecipeCategory.MISC, Ingredient.of(Items.WRITABLE_BOOK), Items.WRITTEN_BOOK, 4.0, 0.2)
                .unlockedBy("has_writable_book", has(Items.WRITABLE_BOOK))
                .save(output, "tekora:printing/copy_book");
        


        shapeless(RecipeCategory.MISC, TekoraItems.CINNABAR_SHARD.get(), 4)
                .requires(Items.CINNABAR)
                .unlockedBy("has_cinnabar", has(Items.CINNABAR))
                .save(output);

        shaped(RecipeCategory.MISC, Items.CINNABAR)
                .pattern("CC")
                .pattern("CC")
                .define('C', TekoraItems.CINNABAR_SHARD.get())
                .unlockedBy("has_cinnabar", has(Items.CINNABAR))
                .save(output);

        shaped(RecipeCategory.MISC, TekoraBlocks.FIRE_BRICKS.get())
                .pattern("BB")
                .pattern("BB")
                .define('B', TekoraItems.FIRE_BRICK.get())
                .unlockedBy("has_fire_brick", has(TekoraItems.FIRE_BRICK.get()))
                .save(output);

        shapeless(RecipeCategory.MISC, TekoraItems.FIRE_CLAY_BALL.get(), 2)
                .requires(Items.CLAY_BALL)
                .requires(TekoraItems.BAUXITE.get())
                .unlockedBy("has_bauxite", has(TekoraItems.BAUXITE.get()))
                .save(output);
        

        smeltingResultFromBase(TekoraItems.FIRE_BRICK.get(), TekoraItems.FIRE_CLAY_BALL.get());
        smeltingResultFromBase(TekoraItems.ALUMINUM_OXIDE.get(), TekoraItems.BAUXITE.get());
        smeltingResultFromBase(TekoraItems.RUBBER.get(), TekoraItems.RUBBER_SAP.get());

        ReactionRecipeBuilder.createReactionRecipe(getReactionId(),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.MAGNESIUM, SoluteIngredient.SOLVATED), 1, 1),
                        new Chemical(ChemicalIngredient.of(SoluteKey.CARBONATE, SoluteIngredient.SOLVATED), 1, 1)),
                List.of(new Chemical(ChemicalIngredient.of(TekoraItems.MAGNESIUM_CARBONATE.get()), 1, 1)),
                new Catalyst(ChemicalIngredient.of(SoluteKey.SULFATE, SoluteIngredient.SOLVATED), 10000),
                FluidIngredient.of(Fluids.WATER),
                30540, 260.7, 2.51E8, 75540).save(output);

        ReactionRecipeBuilder.createReactionRecipe(getReactionId(),
                List.of(new Chemical(ChemicalIngredient.of(TekoraItems.SODIUM_CHLORIDE.get()), 1, 1)),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.SODIUM, SoluteIngredient.SOLVATED), 1, 1),
                        new Chemical(ChemicalIngredient.of(SoluteKey.CHLORIDE, SoluteIngredient.SOLVATED), 1, 1)),
                Catalyst.NULL_CATALYST,
                FluidIngredient.of(Fluids.WATER),
                3880, 43.0, 1E9, 15000).save(output);

        ReactionRecipeBuilder.createReactionRecipe(getReactionId(),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.AMMONIUM, SoluteIngredient.SOLVATED), 3, 1),
                        new Chemical(ChemicalIngredient.of(SoluteKey.PHOSPHATE, SoluteIngredient.SOLVATED), 1, 1)),
                List.of(new Chemical(ChemicalIngredient.of(TekoraItems.AMMONIUM_PHOSPHATE.get()), 1, 1)),
                Catalyst.NULL_CATALYST,
                FluidIngredient.of(Fluids.WATER),
                5400, -2.0, 1E9, 12000).save(output);

        ReactionRecipeBuilder.createReactionRecipe(getReactionId(),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.SODIUM, SoluteIngredient.SOLVATED), 1, 1),
                        new Chemical(ChemicalIngredient.of(SoluteKey.HYDROXIDE, SoluteIngredient.SOLVATED), 1, 1)),
                List.of(new Chemical(ChemicalIngredient.of(TekoraItems.SODIUM_HYDROXIDE.get()), 1, 1)),
                Catalyst.NULL_CATALYST,
                FluidIngredient.of(Fluids.WATER),
                44500, -23.0, 1E9, 12000).save(output);

        ReactionRecipeBuilder.createReactionRecipe(getReactionId(),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.BISULFATE, SoluteIngredient.SOLVATED), 1, 1),
                        new Chemical(ChemicalIngredient.of(Fluids.WATER), 1, 1)),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.HYDROXIDE, SoluteIngredient.SOLVATED), 1, 1),
                        new Chemical(ChemicalIngredient.of(SoluteKey.SULFURIC_ACID, SoluteIngredient.SOLVATED), 1, 1)),
                Catalyst.NULL_CATALYST,
                FluidIngredient.of(Fluids.WATER),
                55840, -80.7, 1E10, 5000).save(output);

        ReactionRecipeBuilder.createReactionRecipe(getReactionId(),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.SULFATE, SoluteIngredient.SOLVATED), 1, 1),
                        new Chemical(ChemicalIngredient.of(Fluids.WATER), 1, 1)),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.HYDROXIDE, SoluteIngredient.SOLVATED), 1, 1),
                        new Chemical(ChemicalIngredient.of(SoluteKey.BISULFATE, SoluteIngredient.SOLVATED), 1, 1)),
                Catalyst.NULL_CATALYST,
                FluidIngredient.of(Fluids.WATER),
                30730, -128, 1E9, 8000).save(output);

        ReactionRecipeBuilder.createReactionRecipe(getReactionId(),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.HYDROXIDE, SoluteIngredient.SOLVATED), 1, 2)),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.OXIDE, SoluteIngredient.SOLVATED), 1, 1),
                        new Chemical(ChemicalIngredient.of(Fluids.WATER), 1, 1)),
                Catalyst.NULL_CATALYST,
                FluidIngredient.of(Fluids.WATER),
                163300, 157, 1E10, 20000).save(output);

        ReactionRecipeBuilder.createReactionRecipe(getReactionId(),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.ALUMINUM, SoluteIngredient.SOLVATED), 1, 1),
                        new Chemical(ChemicalIngredient.of(SoluteKey.HYDROXIDE, SoluteIngredient.SOLVATED), 3, 3)),
                List.of(new Chemical(ChemicalIngredient.of(SoluteKey.assembleSaltFromIons(SoluteKey.ALUMINUM, SoluteKey.HYDROXIDE), SoluteIngredient.SOLID), 1, 1)),
                Catalyst.NULL_CATALYST,
                FluidIngredient.of(Fluids.WATER),
                128900, 215, 1E10, 143900).save(output);

        //PressingRecipeBuilder.pressingBuilder(RecipeCategory.TOOLS, Ingredient.of(TekoraItems.STEEL_INGOT.get()), TekoraItems.STEEL_PLATE.get(), 1, 1)
        //        .save(output, "tekora:pressing/steel_plate"); // todo, change the cut torque and rated velocity values in the future
    }

    /// Does not throw on failed lookups because some silly banner recipes should not stop runData
    private void buildBannerPrintingRecipes() {
        var itemRegistry = registries.lookup(Registries.ITEM);
        if (itemRegistry.isEmpty()) {
            // ...
            return;
        }
        
        
        // iteration is a hack, won't work for modded banners
        for (Item clr : Items.BANNER.asList()) {
            Identifier id = BuiltInRegistries.ITEM.getKey(clr);
            String name = id.getPath();
            PrintingRecipeBuilder.printingBuilder(RecipeCategory.DECORATIONS, tag(ItemTags.BANNERS), clr, 4.0, 0.2)
                .unlockedBy("has_banners", has(ItemTags.BANNERS))
                .save(output, "tekora:printing/"+name);
        }
        

        // this is so disappointingly jank
        BuiltInRegistries.ITEM.entrySet().stream()
            // bad way to filter for banner pattern items. ideally would iterate by specific tag,
            // but components and holderSets for given tag are not initialized during datagen
            .filter(entry -> entry.getKey().identifier().getPath().endsWith("_banner_pattern"))
            .forEach(entry -> {
                Identifier id = entry.getKey().identifier();
                String name = id.getPath();
                Item pattern = entry.getValue();
                PrintingRecipeBuilder.printingBuilder(RecipeCategory.MISC, Ingredient.of(Items.PAPER), pattern, 4.0, 0.2)
                    .unlockedBy("has_printer", has(TekoraItems.INK_PRESS_SHAFT.get()))
                    .save(output, "tekora:printing/copy_"+name);
            });
    }

    private void buildAxeLogStrippingRecipes() {
        // more heresy for recipes, because Tags.Items.NATURAL_LOGS is empty during datagen
        Map<String, Item> naturalLogBlocks = new HashMap<>();
        Map<String, Item> strippedLogBlocks = new HashMap<>();
        
        // gross
        final String[] suffixes = {"_wood", "_log", "_hyphae", "_stem"};
        BuiltInRegistries.ITEM.entrySet().stream()
            .filter(entry -> {
                String name = entry.getKey().identifier().getPath();
                int underscoreInd = name.lastIndexOf('_');
                if (underscoreInd == -1) return false;
                String itemSuffix = name.substring(underscoreInd);
                for (String suff : suffixes) {
                    if (suff.startsWith(itemSuffix)) return true;
                }
                return false;
            })
            .forEach(entry -> {
                String name = entry.getKey().identifier().getPath();

                // fragile, hacky, but this only really runs on vanilla items
                // assumes that paths for vanilla items will not have subfolders  
                String prefix = "stripped_";
                if (name.startsWith(prefix)) {
                    String naturalName = name.substring(prefix.length());
                    strippedLogBlocks.put(naturalName, entry.getValue());
                } else {
                    naturalLogBlocks.put(name, entry.getValue());
                };
            });

        for (var entry : naturalLogBlocks.entrySet()) {
            if (!strippedLogBlocks.containsKey(entry.getKey())) continue;
            ApplierRecipeBuilder.applyingBuilder(
                RecipeCategory.BUILDING_BLOCKS, 
                Ingredient.of(entry.getValue()), 
                tag(ItemTags.AXES), 
                strippedLogBlocks.get(entry.getKey()), 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/strip_"+entry.getKey());
        }

        ApplierRecipeBuilder.applyingBuilder(
                RecipeCategory.BUILDING_BLOCKS, 
                Ingredient.of(Items.BAMBOO_BLOCK), 
                tag(ItemTags.AXES), 
                Items.STRIPPED_BAMBOO_BLOCK, 
                7.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/strip_bamboo_block");
    }

    private void buildGearRecipe(Item gear, Item gearPart) {
        shaped(RecipeCategory.TOOLS, gear)
                .pattern(" P ")
                .pattern("P P")
                .pattern(" P ")
                .define('P', gearPart)
                .unlockedBy("has_" + gearPart.getDescriptionId(), has(gearPart));
    }

    public static long getReactionId() {
        return reactionId++;
    }
}
