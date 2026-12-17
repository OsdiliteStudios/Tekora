package net.osdilites.tekora.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.osdilites.tekora.block.TekoraBlockStateProperties;
import net.osdilites.tekora.block.TekoraBlocks;
import net.osdilites.tekora.block.entities.crafters.AbstractModularCraftEntity;
import net.osdilites.tekora.block.entities.crafters.BasinEntity;
import net.osdilites.tekora.block.entities.IHeatSensitive;
import net.osdilites.tekora.block.entities.mechanical.AbstractModularMachineEntity;
import net.osdilites.tekora.block.entities.shafts.AbstractShaftConnectableBlock;
import net.osdilites.tekora.block.entities.shafts.GearType;
import net.osdilites.tekora.block.entities.shafts.AbstractShaftConnectableEntity;
import net.osdilites.tekora.block.entities.thermal.AbstractThermalMachine;
import net.minecraft.world.item.*;
import net.osdilites.tekora.Tekora;
import net.osdilites.tekora.data.SoluteKey;
import net.osdilites.tekora.data.Solutes;
import net.osdilites.tekora.fluid.TekoraFluids;
import net.osdilites.tekora.item.tools.ThermometerItem;
import net.osdilites.tekora.item.typical.*;
import net.osdilites.tekora.util.TekoraShaftBody;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class TekoraItems {
  public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Tekora.MODID);

  public static final DeferredHolder<Item, Item> WOODEN_GEAR = ITEMS.register("wooden_gear", () -> new GearItem("wooden_gear", GearType.WOOD, true));
  public static final DeferredHolder<Item, Item> ALUMINUM_GEAR = ITEMS.register("aluminum_gear", () -> new GearItem("aluminum_gear", GearType.ALUMINUM, false));
  public static final DeferredHolder<Item, Item> BRASS_GEAR = ITEMS.register("brass_gear", () -> new GearItem("brass_gear", GearType.BRASS, false));
  public static final DeferredHolder<Item, Item> BRONZE_GEAR = ITEMS.register("bronze_gear", () -> new GearItem("bronze_gear", GearType.BRONZE, false));
  public static final DeferredHolder<Item, Item> PLASTIC_GEAR = ITEMS.register("plastic_gear", () -> new GearItem("plastic_gear", GearType.PLASTIC, true));
  public static final DeferredHolder<Item, Item> STEEL_GEAR = ITEMS.register("steel_gear", () -> new GearItem("steel_gear", GearType.STEEL, false));

  public static final DeferredHolder<Item, Item> LARGE_WOODEN_GEAR = ITEMS.register("large_wooden_gear", () -> new GearItem("large_wooden_gear", GearType.WOOD, true, true));
  public static final DeferredHolder<Item, Item> LARGE_ALUMINUM_GEAR = ITEMS.register("large_aluminum_gear", () -> new GearItem("large_aluminum_gear", GearType.ALUMINUM, false, true));
  public static final DeferredHolder<Item, Item> LARGE_BRASS_GEAR = ITEMS.register("large_brass_gear", () -> new GearItem("large_brass_gear", GearType.BRASS, false, true));
  public static final DeferredHolder<Item, Item> LARGE_BRONZE_GEAR = ITEMS.register("large_bronze_gear", () -> new GearItem("large_bronze_gear", GearType.BRONZE, false, true));
  public static final DeferredHolder<Item, Item> LARGE_PLASTIC_GEAR = ITEMS.register("large_plastic_gear", () -> new GearItem("large_plastic_gear", GearType.PLASTIC, true, true));
  public static final DeferredHolder<Item, Item> LARGE_STEEL_GEAR = ITEMS.register("large_steel_gear", () -> new GearItem("large_steel_gear", GearType.STEEL, false, true));

  public static final DeferredHolder<Item, Item> WOODEN_GEAR_PART = ITEMS.register("wooden_gear_part", () -> new GearPartItem("wooden_gear_part", GearType.WOOD, true));
  public static final DeferredHolder<Item, Item> ALUMINUM_GEAR_PART = ITEMS.register("aluminum_gear_part", () -> new GearPartItem("aluminum_gear_part", GearType.ALUMINUM, false));
  public static final DeferredHolder<Item, Item> BRASS_GEAR_PART = ITEMS.register("brass_gear_part", () -> new GearPartItem("brass_gear_part", GearType.BRASS, false));
  public static final DeferredHolder<Item, Item> BRONZE_GEAR_PART = ITEMS.register("bronze_gear_part", () -> new GearPartItem("bronze_gear_part", GearType.BRONZE, false));
  public static final DeferredHolder<Item, Item> PLASTIC_GEAR_PART = ITEMS.register("plastic_gear_part", () -> new GearPartItem("plastic_gear_part", GearType.PLASTIC, true));
  public static final DeferredHolder<Item, Item> STEEL_GEAR_PART = ITEMS.register("steel_gear_part", () -> new GearPartItem("steel_gear_part", GearType.STEEL, false));

  public static final DeferredHolder<Item, Item> APPLYING_SHAFT = ITEMS.register("applying_shaft", () -> new MachinePartItem("applying_shaft", TekoraBlocks.APPLIER.get()));
  public static final DeferredHolder<Item, Item> CRUSHING_WHEEL = ITEMS.register("crushing_wheel", () -> new MachinePartItem("crushing_wheel", TekoraBlocks.CRUSHER.get()));
  public static final DeferredHolder<Item, Item> WHISK = ITEMS.register("whisk", () -> new MachinePartItem("whisk", TekoraBlocks.MIXER.get()));
  public static final DeferredHolder<Item, Item> PRESS_SHAFT = ITEMS.register("press_shaft", () -> new MachinePartItem("press_shaft", TekoraBlocks.PRESS.get()));
  public static final DeferredHolder<Item, Item> INK_PRESS_SHAFT = ITEMS.register("ink_press_shaft", () -> new  MachinePartItem("ink_press_shaft", TekoraBlocks.PRINTER.get()));
  public static final DeferredHolder<Item, Item> CUTTER_SHAFT = ITEMS.register("cutter_shaft", () -> new MachinePartItem("cutter_shaft", TekoraBlocks.CUTTER.get()));

  public static final DeferredHolder<Item, Item> STEEL_INGOT = ITEMS.register("steel_ingot", () -> new TekoraItem(true, "steel_ingot"));
  public static final DeferredHolder<Item, Item> STEEL_DUST = ITEMS.register("steel_dust", () -> new TekoraItem(true, "steel_dust"));
  public static final DeferredHolder<Item, Item> STEEL_PLATE = ITEMS.register("steel_plate", () -> new TekoraItem(true, "steel_plate"));
  public static final DeferredHolder<Item, Item> STEEL_ROD   = ITEMS.register("steel_rod",   () -> new TekoraItem(true, "steel_rod"));
  public static final DeferredHolder<Item, Item> FIRE_BRICK   = ITEMS.register("fire_brick",   () -> new TekoraItem(true, "fire_brick"));
  public static final DeferredHolder<Item, Item> FIRE_CLAY_BALL = ITEMS.register("fire_clay_ball",   () -> new TekoraItem(false, "fire_clay_ball"));
  public static final DeferredHolder<Item, Item> WRENCH = ITEMS.register("wrench", () -> new WrenchItem("wrench", 560));

  public static final DeferredHolder<Item, Item> BAUXITE = ITEMS.register("bauxite", () -> new TekoraItem("bauxite"));
  public static final DeferredHolder<Item, Item> CINNABAR_SHARD = ITEMS.register("cinnabar_shard", () -> new TekoraSmeltableItem("cinnabar_shard", 200));
  // public static final DeferredHolder<Item, Item> MANUSCRIPT = ITEMS.register("manuscript", ManuscriptItem::new); // a loot item intended to allow Tekora to be playable without JEI

  // raw ores
  public static final DeferredHolder<Item, Item> RAW_NICKEL = ITEMS.register("raw_nickel", () -> new TekoraItem("raw_nickel"));
  public static final DeferredHolder<Item, Item> RAW_TIN = ITEMS.register("raw_tin", () -> new TekoraItem("raw_tin"));
  public static final DeferredHolder<Item, Item> RAW_ZINC = ITEMS.register("raw_zinc", () -> new TekoraItem("raw_zinc"));
  public static final DeferredHolder<Item, Item> RAW_LEAD = ITEMS.register("raw_lead", () -> new TekoraItem("raw_lead"));
  public static final DeferredHolder<Item, Item> RAW_SILVER = ITEMS.register("raw_silver", () -> new TekoraItem("raw_silver"));
  public static final DeferredHolder<Item, Item> RAW_PLATINUM = ITEMS.register("raw_platinum", () -> new TekoraItem("raw_platinum"));
  public static final DeferredHolder<Item, Item> MERCURY_THERMOMETER = ITEMS.register("mercury_thermometer", () -> new ThermometerItem("mercury_thermometer", -1.55f, 10.27f, MobEffects.POISON)); // uses glass, but has a random chance of poisoning the player if broken somehow
  public static final DeferredHolder<Item, Item> GALINSTAN_THERMOMETER = ITEMS.register("galinstan_thermometer", () -> new ThermometerItem("galinstan_thermometer", -0.76f, 8.00f)); // uses borosilicate glass
  public static final DeferredHolder<Item, Item> GALINSTAN_QUARTZ_THERMOMETER = ITEMS.register("galinstan_quartz_thermometer", () -> new ThermometerItem("galinstan_quartz_thermometer", -0.76f, 44.00f)); // uses quartz

  // Natural rubber processing 
  // can alternatively rename this to RUBBER_SAP assuming that the sap contains the necessary elastomers needed for rubber.
  // https://en.wikipedia.org/wiki/Latex
  public static final DeferredHolder<Item, Item> RUBBER_SAP = ITEMS.register("rubber_sap", () -> new TekoraItem("rubber_sap"));
  public static final DeferredHolder<Item, Item> RUBBER = ITEMS.register("rubber", () -> new TekoraItem("rubber"));

  // Bucket items for fluids
  // Inside TekoraItems.java
  public static final DeferredHolder<Item, BucketItem> ACETIC_ACID_BUCKET = registerBucket("acetic_acid_bucket", () -> TekoraFluids.ACETIC_ACID.getSource());
  public static final DeferredHolder<Item, BucketItem> ACETONE_BUCKET = registerBucket("acetone_bucket", () -> TekoraFluids.ACETONE.getSource());
  public static final DeferredHolder<Item, BucketItem> AMMONIA_BUCKET = registerBucket("ammonia_bucket", () -> TekoraFluids.AMMONIA.getSource());
  public static final DeferredHolder<Item, BucketItem> BENZENE_BUCKET = registerBucket("benzene_bucket", () -> TekoraFluids.BENZENE.getSource());
  public static final DeferredHolder<Item, BucketItem> BROMINE_BUCKET = registerBucket("bromine_bucket", () -> TekoraFluids.BROMINE.getSource());
  public static final DeferredHolder<Item, BucketItem> ETHANOL_BUCKET = registerBucket("ethanol_bucket", () -> TekoraFluids.ETHANOL.getSource());
  public static final DeferredHolder<Item, BucketItem> FORMIC_ACID_BUCKET = registerBucket("formic_acid_bucket", () -> TekoraFluids.FORMIC_ACID.getSource());
  public static final DeferredHolder<Item, BucketItem> HYDRAZINE_BUCKET = registerBucket("hydrazine_bucket", () -> TekoraFluids.HYDRAZINE.getSource());
  public static final DeferredHolder<Item, BucketItem> HYDROGEN_FLUORIDE_BUCKET = registerBucket("hydrogen_fluoride_bucket", () -> TekoraFluids.HYDROGEN_FLUORIDE.getSource());
  public static final DeferredHolder<Item, BucketItem> HYDROGEN_PEROXIDE_BUCKET = registerBucket("hydrogen_peroxide_bucket", () -> TekoraFluids.HYDROGEN_PEROXIDE.getSource());
  public static final DeferredHolder<Item, BucketItem> METHANOL_BUCKET = registerBucket("methanol_bucket", () -> TekoraFluids.METHANOL.getSource());
  public static final DeferredHolder<Item, BucketItem> SULFUR_DIOXIDE_BUCKET = registerBucket("sulfur_dioxide_bucket", () -> TekoraFluids.SULFUR_DIOXIDE.getSource());
  public static final DeferredHolder<Item, BucketItem> SULFUR_TRIOXIDE_BUCKET = registerBucket("sulfur_trioxide_bucket", () -> TekoraFluids.SULFUR_TRIOXIDE.getSource());
  public static final DeferredHolder<Item, BucketItem> SULFURIC_ACID_BUCKET = registerBucket("sulfuric_acid_bucket", () -> TekoraFluids.SULFURIC_ACID.getSource());

  public static final DeferredHolder<Item, Item> MAGNESIUM_CARBONATE = ITEMS.register("magnesium_carbonate",
          () -> new CompoundItem("magnesium_carbonate",
                  Solutes.create()
                          .addKey(SoluteKey.MAGNESIUM, 1)
                          .addKey(SoluteKey.CARBONATE, 1),
                  3.90));

  public static final DeferredHolder<Item, Item> SODIUM_CHLORIDE = ITEMS.register("sodium_chloride",
          () -> new CompoundItem("sodium_chloride",
                  Solutes.create()
                          .addKey(SoluteKey.SODIUM, 1)
                          .addKey(SoluteKey.CHLORIDE, 1),
                  4.12));

  // used to craft super fertilizers, grows crops better than bone meal.
  public static final DeferredHolder<Item, Item> AMMONIUM_PHOSPHATE = ITEMS.register("ammonium_phosphate",
          () -> new CompoundItem("ammonium_phosphate",
                  Solutes.create()
                          .addKey(SoluteKey.AMMONIUM, 3)
                          .addKey(SoluteKey.PHOSPHATE, 1),
                  1.21));

  // testing acid-base reactions
  public static final DeferredHolder<Item, Item> SODIUM_HYDROXIDE = ITEMS.register("sodium_hydroxide",
          () -> new CompoundItem("sodium_hydroxide",
                  Solutes.create()
                          .addKey(SoluteKey.SODIUM, 1)
                          .addKey(SoluteKey.HYDROXIDE, 1),
                  5.92));

  // kiln furnace recipe
  public static final DeferredHolder<Item, Item> ALUMINUM_OXIDE = ITEMS.register("aluminum_oxide",
          () -> new CompoundItem("aluminum_oxide",
                  Solutes.create()
                          .addKey(SoluteKey.ALUMINUM, 1)
                          .addKey(SoluteKey.OXIDE, 3),
                  4.30));

  public static final DeferredHolder<Item, Item> DEBUG_ITEM = ITEMS.register("debug_item", () -> new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Tekora.MODID, "debug_item")))) {
    @Override
    public InteractionResult useOn(UseOnContext pContext) {
      Level lvl = pContext.getLevel();
      if (!lvl.isClientSide()) {
        BlockPos pos = pContext.getClickedPos();
        BlockEntity ent = lvl.getBlockEntity(pos);
        BlockState state = lvl.getBlockState(pos);
        Player player = pContext.getPlayer();
        if (player != null) {
          String msg = state.getBlock() + "\n";
          if (ent instanceof IHeatSensitive sensitive) {
            msg += "Object temperature is " + sensitive.getTemperature() + " K\n";
          }

          if (state.hasProperty(TekoraBlockStateProperties.NORTH_FLOW)) {
            msg += "North: " + state.getValue(TekoraBlockStateProperties.NORTH_FLOW) + ", ";
          }
          if (state.hasProperty(TekoraBlockStateProperties.SOUTH_FLOW)) {
            msg += "South: " + state.getValue(TekoraBlockStateProperties.SOUTH_FLOW) + ", ";
          }
          if (state.hasProperty(TekoraBlockStateProperties.EAST_FLOW)) {
            msg += "East: " +  state.getValue(TekoraBlockStateProperties.EAST_FLOW) + ", ";
          }
          if (state.hasProperty(TekoraBlockStateProperties.WEST_FLOW)) {
            msg += "West: " +  state.getValue(TekoraBlockStateProperties.WEST_FLOW) + ", ";
          }
          if (state.hasProperty(TekoraBlockStateProperties.UP_FLOW)) {
            msg += "Up: " +  state.getValue(TekoraBlockStateProperties.UP_FLOW) + ", ";
          }
          if (state.hasProperty(TekoraBlockStateProperties.DOWN_FLOW)) {
            msg += "Down: " +  state.getValue(TekoraBlockStateProperties.DOWN_FLOW) + ", ";
          }

          if (ent instanceof AbstractShaftConnectableEntity rotational) {
            TekoraShaftBody body = rotational.getBody();
            // this method is unreliable
            msg += "Object has a id of " + rotational.getBodyHashcode();
            msg += (rotational.isBodyTicker() ? " and ticks the body\n" : "\n");
            msg += "Object properties " + body + "\n";
          } else if (ent instanceof AbstractModularMachineEntity modular) {
            GearType type = modular.getBlockState().getValueOrElse(TekoraBlockStateProperties.GEAR_TYPE, GearType.NONE);
            msg += "Object has a geartype of " + type + "\n";
            msg += "Object has a velocity of " + modular.getVelocity() + "\n";
            msg += "Object has a height position of " + modular.getHeightPosition() + "\n";
          } else if (ent instanceof AbstractModularCraftEntity crafter) {
            if (crafter instanceof BasinEntity basin) {
              msg += "Tank data " + basin.getFluid() + "\n";
            }
            msg += "Progress at " + crafter.getProgress() + "\n";
          }
          if (state.hasProperty(AbstractShaftConnectableBlock.AXIS)) {
            Direction.Axis axis = state.getValue(AbstractShaftConnectableBlock.AXIS);
            msg += "Object has an axis of rotation at the " + axis + " axis\n";
          }
          if (state.hasProperty(AbstractThermalMachine.LIT)) {
            msg += "Object is currently " + (state.getValue(AbstractThermalMachine.LIT) ? "" : "not ") + "lit\n";
          }
          if (state.hasProperty(TekoraBlockStateProperties.GEAR_TYPE)) {
            msg += "Gear Type: " + state.getValue(TekoraBlockStateProperties.GEAR_TYPE) + "\n";
          }
          if (state.hasProperty(TekoraBlockStateProperties.IS_LARGE)) {
            msg += (state.getValue(TekoraBlockStateProperties.IS_LARGE) ? "The gear is large" : "The gear is normal sized" )+ "\n";
          }
          player.sendSystemMessage(Component.literal(msg));
          return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
      }
      return super.useOn(pContext);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
      builder.accept(Component.literal("§kEnse chane no es relan din yebale, id salia es por cerclader de Tekora i tuime pruba."));
      super.appendHoverText(itemStack, context, display, builder, tooltipFlag);
    }
  }); // must be commented out if Tekora is released.

  private static DeferredHolder<Item, BucketItem> registerBucket(String name, Supplier<? extends Fluid> fluid) {
    return ITEMS.registerItem(name, props -> new BucketItem(
            fluid.get(),
            props.craftRemainder(Items.BUCKET).stacksTo(1)
    ));
  }

  public static ResourceKey<Item> getKey(Item item) {
    return BuiltInRegistries.ITEM.getResourceKey(item).orElse(null);
  }

  public static void register(IEventBus eventBus) {
    ITEMS.register(eventBus);
  }
}