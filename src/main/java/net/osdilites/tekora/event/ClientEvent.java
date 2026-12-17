package net.osdilites.tekora.event;

import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelLoader;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.block.TekoraBlocks;
import net.osdilites.tekora.block.entities.TekoraBlockEntities;
import net.osdilites.tekora.fluid.TekoraFluids;
import net.osdilites.tekora.menu.screens.StoveFurnaceScreen;
import net.osdilites.tekora.renderers.*;
import net.osdilites.tekora.menu.DeployerMenu;
import net.osdilites.tekora.menu.TekoraMenus;
import net.osdilites.tekora.menu.screens.BasinScreen;
import net.osdilites.tekora.menu.screens.DeployerScreen;
import net.osdilites.tekora.menu.screens.DepotScreen;
import net.osdilites.tekora.menu.screens.KilnFurnaceScreen;
import net.osdilites.tekora.menu.models.ModularPartModel;
import net.osdilites.tekora.menu.models.TekoraBlockRenderers;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = Tekora.MODID)
public class ClientEvent {
    private static final Identifier CRUSHING_WHEEL = Identifier.fromNamespaceAndPath(Tekora.MODID, "block/crushing_wheel");
    private static final Identifier MIXER = Identifier.fromNamespaceAndPath(Tekora.MODID, "block/whisk");
    private static final Identifier CUTTER = Identifier.fromNamespaceAndPath(Tekora.MODID, "block/cutter");
    private static final Identifier INK_PRESS_SHAFT = Identifier.fromNamespaceAndPath(Tekora.MODID, "block/ink_press_shaft");
    private static final Identifier PRESS_SHAFT = Identifier.fromNamespaceAndPath(Tekora.MODID, "block/press_shaft");

    private static final StandaloneModelKey<QuadCollection> CRUSHING_WHEEL_KEY = new StandaloneModelKey<>(CRUSHING_WHEEL::toString);
    private static final StandaloneModelKey<QuadCollection> MIXER_KEY = new StandaloneModelKey<>(MIXER::toString);
    private static final StandaloneModelKey<QuadCollection> CUTTER_KEY = new StandaloneModelKey<>(CUTTER::toString);
    private static final StandaloneModelKey<QuadCollection> INK_PRESS_SHAFT_KEY = new StandaloneModelKey<>(INK_PRESS_SHAFT::toString);
    private static final StandaloneModelKey<QuadCollection> PRESS_SHAFT_KEY = new StandaloneModelKey<>(PRESS_SHAFT::toString);

    private static StandaloneModelLoader.BakedModels bakedModels;

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TekoraBlockRenderers.MODULAR_PART_LAYER, ModularPartModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        registerGeneralRotator(event, TekoraBlockEntities.HAND_CRANK.get());
        registerGeneralRotator(event, TekoraBlockEntities.SHAFT.get());

        registerModularRotating(event, TekoraBlockEntities.CRUSHER.get(), CRUSHING_WHEEL, CRUSHING_WHEEL_KEY);
        registerModularRotating(event, TekoraBlockEntities.MIXER.get(), MIXER, MIXER_KEY);
        registerModularUpDown(event, TekoraBlockEntities.CUTTER.get(), CUTTER, CUTTER_KEY);
        registerModularUpDown(event, TekoraBlockEntities.PRINTER.get(), INK_PRESS_SHAFT, INK_PRESS_SHAFT_KEY);
        registerModularUpDown(event, TekoraBlockEntities.PRESS.get(), PRESS_SHAFT, PRESS_SHAFT_KEY);

        event.registerBlockEntityRenderer(TekoraBlockEntities.DEPOT.get(), DepotRenderer::new);
        event.registerBlockEntityRenderer(TekoraBlockEntities.BASIN.get(), BasinRenderer::new);

        registerWithGearPart(event, TekoraBlockEntities.TOP_MECH.get());
    }

    // for any block entities that is an instance ShaftEntity
    private static void registerWithGearPart(EntityRenderersEvent.RegisterRenderers event, BlockEntityType type) {
        event.registerBlockEntityRenderer(type, ModularGearRenderer::new);
    }

    // for any block entities that inherits AbstractDeployerEntity or AbstractModularMachineEntity
    private static void registerModularUpDown(EntityRenderersEvent.RegisterRenderers event, BlockEntityType type, Identifier identifier, StandaloneModelKey<QuadCollection> key) {
        event.registerBlockEntityRenderer(type, c -> new ModularUpDownPartRenderer(c, identifier, key));
    }

    // for specific block entities that inherits AbstractModularMachineEntity
    private static void registerModularRotating(EntityRenderersEvent.RegisterRenderers event, BlockEntityType type, Identifier identifier, StandaloneModelKey<QuadCollection> key) {
        event.registerBlockEntityRenderer(type, c -> new ModularRotatingRenderer(c, identifier, key));
    }

    // for any block entities that inherits AbstractShaftConnectableEntity
    private static void registerGeneralRotator(EntityRenderersEvent.RegisterRenderers event, BlockEntityType type) {
        event.registerBlockEntityRenderer(type, RotationalEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(TekoraMenus.BASIN_MENU.get(), BasinScreen::new);
        event.register(TekoraMenus.DEPOT_MENU.get(), DepotScreen::new);
        event.register(TekoraMenus.KILN_FURNACE_MENU.get(), KilnFurnaceScreen::new);
        event.register(TekoraMenus.PRINTER_MENU.get(), DeployerScreen::new);
        event.register(TekoraMenus.STOVE_FURNACE_MENU.get(), StoveFurnaceScreen::new);
    }

    /// Color is in 0xAARRGGBB order
    private static FluidModel.Unbaked createDefaultFluidModel(int hexColor) {
        return new FluidModel.Unbaked(
            new Material(Identifier.withDefaultNamespace("block/water_still")),
            new Material(Identifier.withDefaultNamespace("block/water_flow")),
            new Material(Identifier.withDefaultNamespace("block/water_overlay")),
            state -> hexColor);
    }

    @SubscribeEvent 
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        registerChemicalModel(event, 0x66E8F0E8, TekoraFluids.ACETIC_ACID);
        registerChemicalModel(event, 0x4DF0F8FF, TekoraFluids.ACETONE);
        registerChemicalModel(event, 0x59D8F4FF, TekoraFluids.AMMONIA);
        registerChemicalModel(event, 0x66F5F2DC, TekoraFluids.BENZENE);
        registerChemicalModel(event, 0xE67A1C12, TekoraFluids.BROMINE);
        registerChemicalModel(event, 0x55EBF5FB, TekoraFluids.ETHANOL);
        registerChemicalModel(event, 0x66E2ECE9, TekoraFluids.FORMIC_ACID);
        registerChemicalModel(event, 0x66DCE4EC, TekoraFluids.HYDRAZINE);
        registerChemicalModel(event, 0x59E0F7FA, TekoraFluids.HYDROGEN_FLUORIDE);
        registerChemicalModel(event, 0x66CBE8F6, TekoraFluids.HYDROGEN_PEROXIDE);
        registerChemicalModel(event, 0x4DE6F2FF, TekoraFluids.METHANOL);
        registerChemicalModel(event, 0x66F4F0C8, TekoraFluids.SULFUR_DIOXIDE);
        registerChemicalModel(event, 0x73EAE6D7, TekoraFluids.SULFUR_TRIOXIDE);
        registerChemicalModel(event, 0x88E6DFC5, TekoraFluids.SULFURIC_ACID);
    }
    // Helper method:
    private static void registerChemicalModel(RegisterFluidModelsEvent event, int hexColor, TekoraFluids.ChemicalEntry entry) {
        event.register(createDefaultFluidModel(hexColor), entry.source(), entry.flowing());
    }

    @SubscribeEvent
    public static void registerColoredBlocks(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(BlockTintSources.foliage()), TekoraBlocks.RUBBER_LEAVES.get());
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        ModelBakery.BakingResult result = event.getBakingResult();
        Set<BlockStateModel> refModels = new HashSet<>();

        addModel(result, refModels, TekoraBlocks.CRUSHER.get());
        addModel(result, refModels, TekoraBlocks.CUTTER.get());
        addModel(result, refModels, TekoraBlocks.MIXER.get());
        addModel(result, refModels, TekoraBlocks.PRESS.get());
        addModel(result, refModels, TekoraBlocks.PRINTER.get());
    }

    private static void addModel(ModelBakery.BakingResult result, Set<BlockStateModel> refModels, Block block) {
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            BlockStateModel active = result.getBlockStateModel(state);
            refModels.add(active);
        }
    }

    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterStandalone event) {
        event.register(CRUSHING_WHEEL_KEY, SimpleUnbakedStandaloneModel.quadCollection(CRUSHING_WHEEL));
        event.register(CUTTER_KEY, SimpleUnbakedStandaloneModel.quadCollection(CUTTER));
        event.register(MIXER_KEY, SimpleUnbakedStandaloneModel.quadCollection(MIXER));
        event.register(INK_PRESS_SHAFT_KEY, SimpleUnbakedStandaloneModel.quadCollection(INK_PRESS_SHAFT));
        event.register(PRESS_SHAFT_KEY, SimpleUnbakedStandaloneModel.quadCollection(PRESS_SHAFT));
    }

    @SubscribeEvent
    public static void onBakingCompleted(ModelEvent.BakingCompleted event) {
        bakedModels = event.getBakingResult().standaloneModels();
    }

    public static StandaloneModelLoader.BakedModels getBakedModels() {
        return bakedModels;
    }
}
