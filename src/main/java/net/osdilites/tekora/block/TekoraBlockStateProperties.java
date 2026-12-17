package net.osdilites.tekora.block;

import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.osdilites.tekora.block.entities.shafts.GearType;

public class TekoraBlockStateProperties {
    public static final EnumProperty<GearType> GEAR_TYPE = EnumProperty.create("gear_type", GearType.class);
    public static final BooleanProperty IS_LARGE = BooleanProperty.create("is_large");
    public static final BooleanProperty EXTRACTABLE = BooleanProperty.create("sappeable");

    @Deprecated
    public static final IntegerProperty CONNECTION = IntegerProperty.create("connection", 0, 63);
    public static final IntegerProperty DISREPAIR = IntegerProperty.create("disrepair", 0, 4);

    // tank properties, determine whether something flows in or out of a tank
    // 0 no flow, 1 means flow in, 2 means flow out, 3 flow depends on physics
    // a wrench should be able to change behavior, it is 0 by default.
    // possible idea, replace connection with flow, and use 0 for no connection and 3 for yes connection.
    public static final IntegerProperty EAST_FLOW = IntegerProperty.create("east_flow", 0, 3);
    public static final IntegerProperty WEST_FLOW = IntegerProperty.create("west_flow", 0, 3);
    public static final IntegerProperty NORTH_FLOW = IntegerProperty.create("north_flow", 0, 3);
    public static final IntegerProperty SOUTH_FLOW = IntegerProperty.create("south_flow", 0, 3);
    public static final IntegerProperty UP_FLOW = IntegerProperty.create("up_flow", 0, 3);
    public static final IntegerProperty DOWN_FLOW = IntegerProperty.create("down_flow", 0, 3);
}
