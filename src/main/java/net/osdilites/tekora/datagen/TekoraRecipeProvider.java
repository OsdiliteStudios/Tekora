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
        // bypass turning some blocks into paths first, for "convenience"
        ApplierRecipeBuilder.applyingBuilder(null, 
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

        ApplierRecipeBuilder.applyingBuilder(null, 
                Ingredient.of(Items.ROOTED_DIRT, Items.COARSE_DIRT), 
                tag(ItemTags.HOES), 
                Items.DIRT, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/to_dirt");
        
        ApplierRecipeBuilder.applyingBuilder(null, 
                Ingredient.of(Items.GRASS_BLOCK, Items.MYCELIUM, Items.PODZOL), 
                tag(ItemTags.SHOVELS), 
                Items.DIRT_PATH, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/to_dirt_path");
        
        ApplierRecipeBuilder.applyingBuilder(null, 
                Ingredient.of(Items.SNOW), 
                tag(ItemTags.SHOVELS), 
                Items.SNOWBALL, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/snow_to_snowball");
        
        new ApplierRecipeBuilder(null, 
                Ingredient.of(Items.SNOW_BLOCK), 
                tag(ItemTags.SHOVELS), 
                new ItemStackTemplate(Items.SNOWBALL, 4), 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/snow_to_snowballs");
        
        ApplierRecipeBuilder.applyingBuilder(null, 
                Ingredient.of(Items.CLAY), 
                tag(ItemTags.SHOVELS), 
                Items.CLAY_BALL, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/clay");
        // op
        ApplierRecipeBuilder.applyingBuilder(null, 
                Ingredient.of(Items.GRAVEL), 
                tag(ItemTags.SHOVELS), 
                Items.FLINT, 
                8.0, 0.2, true)
                .unlockedBy("has_applier", has(TekoraItems.APPLYING_SHAFT.get()))
                .save(output, "tekora:applying/gravel");
        
        // TODO, applier axe recipes for waxed and oxidized copper items

        // TODO, applier non-tool recipes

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
