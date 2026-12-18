package net.osdilites.tekora.block;


import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.block.basic.TekoraExperienceBlock;
import net.osdilites.tekora.block.basic.TekoraSapLogBlock;
import net.osdilites.tekora.block.entities.crafters.Basin;
import net.osdilites.tekora.block.entities.crafters.Depot;
import net.osdilites.tekora.block.entities.fluid.*;
import net.osdilites.tekora.block.entities.mechanical.*;
import net.osdilites.tekora.block.entities.thermal.StoveFurnace;
import net.osdilites.tekora.block.entities.thermal.KilnFurnace;
import net.osdilites.tekora.block.entities.shafts.*;
import net.osdilites.tekora.block.fluids.ChemicalLiquidBlock;
import net.osdilites.tekora.fluid.TekoraFluids;
import net.osdilites.tekora.item.TekoraItems;
import net.osdilites.tekora.worldgen.TekoraTreeGrowers;
import net.osdilites.tekora.block.basic.TekoraBaseBlock;

import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class TekoraBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Tekora.MODID);

    // shaft connectables
    public static final DeferredHolder<Block, Shaft> STEEL_SHAFT =
            createBlock("steel_shaft", () -> new Shaft("steel_shaft", ShaftEntity.STEEL_I));
    public static final DeferredHolder<Block, HandCrank> HAND_CRANK =
            createBlock("hand_crank", () -> new HandCrank("hand_crank", 1));
    public static final DeferredHolder<Block, HandCrank> SUPER_CRANK =
            createBlock("super_crank", () -> new HandCrank("super_crank", 4, HandCrankEntity.SUPER_FORCE_COEFF));

    // mech attachments
    public static final DeferredHolder<Block, ApplierMechanical> APPLIER =
            BLOCKS.register("assembler", ApplierMechanical::new);
    public static final DeferredHolder<Block, MixerMechanical> MIXER =
            BLOCKS.register("mixer", MixerMechanical::new);
    public static final DeferredHolder<Block, CrusherMechanical> CRUSHER =
            BLOCKS.register("crusher", CrusherMechanical::new);
    public static final DeferredHolder<Block, PrinterMechanical> PRINTER =
            BLOCKS.register("printer", PrinterMechanical::new);
    public static final DeferredHolder<Block, PressMechanical> PRESS =
            BLOCKS.register("press", PressMechanical::new);
    public static final DeferredHolder<Block, CutterMechanical> CUTTER =
            BLOCKS.register("cutter", CutterMechanical::new);
    public static final DeferredHolder<Block, TopMechanical> MECH_TOP =
            createBlock("mechanical_top", TopMechanical::new);

    // machine holders
    public static final DeferredHolder<Block, Basin> BASIN =
            createBlock("basin", Basin::new);
    public static final DeferredHolder<Block, Depot> DEPOT =
            createBlock("depot", Depot::new);

    public static final DeferredHolder<Block, StoveFurnace> STOVE_FURNACE =
            createBlock("stove_furnace", StoveFurnace::new);

    // tanks should have the same properties as pipes
    public static final DeferredHolder<Block, Block> COPPER_PIPE =
            createPipeBlock("copper_pipe", 0.8f, false, 12.0f, 0.385f, 401.0f, 1.0f);
    public static final DeferredHolder<Block, Block> STEEL_PIPE =
            createPipeBlock("steel_pipe", 0.8f, false, 32.0f, 0.5f, 16.0f, 0.95f);
    public static final DeferredHolder<Block, Block> TEFLON_PIPE =
            createPipeBlock("teflon_pipe", 0.98f, true, 10.4f, 1.0f, 0.25f, 1.05f);

    // todo, change the heat capacity based off of the volume and specific heat capacity
    public static final DeferredHolder<Block, Block> COPPER_DRAIN =
            createDrainBlock("copper_drain", 0.8f, 12.0f, 1.0f, 401.0f, 1.0f);
    public static final DeferredHolder<Block, Block> STEEL_DRAIN =
            createDrainBlock("steel_drain", 0.8f, 32.0f, 1.0f, 16.0f, 0.95f);

    // megablock components
    public static final DeferredHolder<Block, KilnFurnace> KILN_FURNACE =
            createBlock("kiln_furnace", KilnFurnace::new);

    // fluids
    public static final DeferredHolder<Block, ChemicalLiquidBlock> ACETIC_ACID =
            BLOCKS.register("acetic_acid", () -> new ChemicalLiquidBlock(TekoraFluids.ACETIC_ACID.getSource(), "acetic_acid"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> ACETONE =
            BLOCKS.register("acetone", () -> new ChemicalLiquidBlock(TekoraFluids.ACETONE.getSource(), "acetone"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> AMMONIA =
            BLOCKS.register("ammonia", () -> new ChemicalLiquidBlock(TekoraFluids.AMMONIA.getSource(), "ammonia"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> BENZENE =
            BLOCKS.register("benzene", () -> new ChemicalLiquidBlock(TekoraFluids.BENZENE.getSource(), "benzene"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> BROMINE =
            BLOCKS.register("bromine", () -> new ChemicalLiquidBlock(TekoraFluids.BROMINE.getSource(), "bromine"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> ETHANOL =
            BLOCKS.register("ethanol", () -> new ChemicalLiquidBlock(TekoraFluids.ETHANOL.getSource(), "ethanol"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> FORMIC_ACID =
            BLOCKS.register("formic_acid", () -> new ChemicalLiquidBlock(TekoraFluids.FORMIC_ACID.getSource(), "formic_acid"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> HYDRAZINE =
            BLOCKS.register("hydrazine", () -> new ChemicalLiquidBlock(TekoraFluids.HYDRAZINE.getSource(), "hydrazine"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> HYDROGEN_FLUORIDE =
            BLOCKS.register("hydrogen_fluoride", () -> new ChemicalLiquidBlock(TekoraFluids.HYDROGEN_FLUORIDE.getSource(), "hydrogen_fluoride"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> HYDROGEN_PEROXIDE =
            BLOCKS.register("hydrogen_peroxide", () -> new ChemicalLiquidBlock(TekoraFluids.HYDROGEN_PEROXIDE.getSource(), "hydrogen_peroxide"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> METHANOL =
            BLOCKS.register("methanol", () -> new ChemicalLiquidBlock(TekoraFluids.METHANOL.getSource(), "methanol"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> SULFURIC_ACID =
            BLOCKS.register("sulfuric_acid", () -> new ChemicalLiquidBlock(TekoraFluids.SULFURIC_ACID.getSource(), "sulfuric_acid"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> SULFUR_DIOXIDE =
            BLOCKS.register("sulfur_dioxide", () -> new ChemicalLiquidBlock(TekoraFluids.SULFUR_DIOXIDE.getSource(), "sulfur_dioxide"));
    public static final DeferredHolder<Block, ChemicalLiquidBlock> SULFUR_TRIOXIDE =
            BLOCKS.register("sulfur_trioxide", () -> new ChemicalLiquidBlock(TekoraFluids.SULFUR_TRIOXIDE.getSource(), "sulfur_trioxide"));

    // public static final DeferredBlock<Block> STEEL_BLOCK = BLOCKS.register(
    //     "steel_block",
    //     registryName -> new Block(BlockBehaviour.Properties.of()
    //     .setId(ResourceKey.create(Registries.BLOCK, registryName))
    //     .destroyTime(4.f)
    //     .explosionResistance(10.f)
    //     .sound(SoundType.IRON)
    // ));

    public static final DeferredHolder<Block, Block> BAUXITE_ORE = createBlock("bauxite_ore",
            () -> new TekoraExperienceBlock("bauxite_ore", 2.0f, 1.0f));

    public static final DeferredHolder<Block, Block> STEEL_BLOCK = createBlock(
        "steel_block",
        () -> new TekoraBaseBlock("steel_block"));
    // custom ore metals
    public static final DeferredHolder<Block, TekoraExperienceBlock> NICKEL_ORE = createBlock(
            "nickel_ore",
            () -> new TekoraExperienceBlock("nickel_ore", 3.0f, 3.0f)
    );
    public static final DeferredHolder<Block, TekoraExperienceBlock> ZINC_ORE = createBlock(
            "zinc_ore",
            () -> new TekoraExperienceBlock("zinc_ore", 3.0f, 3.0f)
    );
    public static final DeferredHolder<Block, Block> FIRE_BRICKS = createBlock(
            "fire_bricks",
            () -> new TekoraBaseBlock("fire_bricks"));
    public static final DeferredHolder<Block, TekoraExperienceBlock> SILVER_ORE = createBlock(
            "silver_ore",
            () -> new TekoraExperienceBlock("silver_ore", 3.0f, 3.0f)
    );
    public static final DeferredHolder<Block, Block> FIRE_CLAY = createBlock(
            "fire_clay",
            () -> new TekoraBaseBlock("fire_clay"));
    public static final DeferredHolder<Block, TekoraExperienceBlock> TIN_ORE = createBlock(
            "tin_ore",
            () -> new TekoraExperienceBlock("tin_ore", 3.0f, 3.0f)
    );
    public static final DeferredHolder<Block, TekoraExperienceBlock> LEAD_ORE = createBlock(
            "lead_ore",
            () -> new TekoraExperienceBlock("lead_ore", 3.0f, 3.0f)
    );
    public static final DeferredHolder<Block, TekoraExperienceBlock> PLATINUM_ORE = createBlock(
            "platinum_ore",
            () -> new TekoraExperienceBlock("platinum_ore", 4.0f, 3.0f)
    );


    public static final DeferredHolder<Block, Block> RUBBER_LOG = createBlock(
        "rubber_log", 
        () -> new TekoraSapLogBlock("rubber_log")
    );
    public static final DeferredHolder<Block, Block> RUBBER_LEAVES = createBlock(
        "rubber_leaves", 
        () -> new TintedParticleLeavesBlock(0.f, BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES)
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Tekora.MODID, "rubber_leaves")))
        )
    );
    public static final DeferredHolder<Block, Block> RUBBER_SAPLING = createBlock(
        "rubber_sapling", 
        () -> new SaplingBlock(TekoraTreeGrowers.RUBBER, BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_SAPLING)
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Tekora.MODID, "rubber_sapling")))
        )
    );
    public static final DeferredHolder<Block, Block> POTTED_RUBBER_SAPLING = createBlock(
        "potted_rubber_sapling", 
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, RUBBER_SAPLING, 
                BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_JUNGLE_SAPLING)
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Tekora.MODID, "potted_rubber_sapling")))
        )
    );


    private static <T extends Block> DeferredHolder<Block, T> createBlock(String name, Supplier<T> block) {
        DeferredHolder<Block, T> ret = BLOCKS.register(name, block);
        TekoraItems.ITEMS.registerSimpleBlockItem(ret, Item.Properties::useBlockDescriptionPrefix);
        return ret;
    }

    // For adding additional custom properties to a block.
    private static <T extends Block> DeferredHolder<Block, T> createBlock(String name, Supplier<T> block, UnaryOperator<Item.Properties> op) {
        DeferredHolder<Block, T> ret = BLOCKS.register(name, block);
        TekoraItems.ITEMS.registerSimpleBlockItem(ret, properties -> op.apply(properties.useBlockDescriptionPrefix()));
        return ret;
    }

    private static DeferredHolder<Block, Block> createPipeBlock(String name, float chemResistance, boolean isPlastic, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        DeferredHolder<Block, Block> ret = BLOCKS.register(name, () -> new TekoraPipe(name, chemResistance, isPlastic, maxTemp, heatCapacity, conductivity, calibrationConst));
        // todo, make it so when the block gets placed, nbt/compound tags copy over or test it to make sure.
        TekoraItems.ITEMS.registerSimpleBlockItem(ret, () -> new Item.Properties().useBlockDescriptionPrefix().durability((int) TekoraPipeEntity.PIPE_DURABILITY));
        return ret;
    }

    private static DeferredHolder<Block, Block> createDrainBlock(String name, float chemResistance, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        DeferredHolder<Block, Block> ret = BLOCKS.register(name, () -> new TekoraDrain(name, chemResistance, maxTemp, heatCapacity, conductivity, calibrationConst));
        // todo, make it so when the block gets placed, nbt/compound tags copy over or test it to make sure.
        TekoraItems.ITEMS.registerSimpleBlockItem(ret, () -> new Item.Properties().useBlockDescriptionPrefix().durability((int) TekoraDrainEntity.DRAIN_DURABILITY));
        return ret;
    }

    private static DeferredHolder<Block, Block> createPumpBlock(String name, float chemResistance, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        DeferredHolder<Block, Block> ret = BLOCKS.register(name, () -> new TekoraPump(name, chemResistance, maxTemp, heatCapacity, conductivity, calibrationConst));
        // todo, make it so when the block gets placed, nbt/compound tags copy over or test it to make sure.
        TekoraItems.ITEMS.registerSimpleBlockItem(ret, () -> new Item.Properties().useBlockDescriptionPrefix().durability((int) TekoraPumpEntity.PUMP_DURABILITY));
        return ret;
    }

    private static DeferredHolder<Block, Block> createFluidTankBlock(String name, float chemResistance, float maxTemp, float heatCapacity, float conductivity, float calibrationConst) {
        DeferredHolder<Block, Block> ret = BLOCKS.register(name, () -> new TekoraFluidTank(name, chemResistance, maxTemp, heatCapacity, conductivity, calibrationConst));
        TekoraItems.ITEMS.registerSimpleBlockItem(ret, () -> new Item.Properties().useBlockDescriptionPrefix());
        return ret;
    }

    public static ResourceKey<Block> getKey(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElse(null);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
