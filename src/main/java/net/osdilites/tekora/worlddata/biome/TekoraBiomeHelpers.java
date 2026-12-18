package net.osdilites.tekora.worlddata.biome;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.osdilites.tekora.worlddata.dimension.TekoraDimensionHelpers;

public class TekoraBiomeHelpers {
    public static float getHeatTransferCoeff(Level level) { // W^2/m K
        if (level != null && !level.isClientSide()) {
            return TekoraBiomeDataLoader.get(level).heatTransfer();
        }
        return 0;
    }

    public static double getBiomeTemperature(Level level, BlockPos pos) {
        return Math.max(level.getBiome(pos).value().getBaseTemperature(), -10.926);
    }

    public static double getAirResTorque(Level level, double radius, double velocity) {
        double pressure = TekoraDimensionHelpers.getPressure(level);
        // todo, beyond air resistance, we need to wonder about friction applied by blocks in contact with the block.
        //  This could be done by hard coding it (as in using class hierarchies etc) or the use of json files for datapack creators or mods.
        return -0.5 * pressure * radius * velocity; // this value inputted in air resistance
    }
}
