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

    public static float getBiomeTemperature(Level level, BlockPos pos) {
        return Math.max(level.getBiome(pos).value().getBaseTemperature(), -10.926f);
    }

    public static float getEnvironmentalTemperature(Level level, BlockPos pos, long tick) {
        if (level != null && !level.isClientSide()) {
            int dayLength = TekoraDimensionHelpers.getDayLength(level);
            float temperature = getBiomeTemperature(level, pos);
            if (dayLength > 0) {
                TekoraBiomeData data = TekoraBiomeDataLoader.get(level);
                int timeOfDay = (int)(tick % dayLength);
                float hottestTime = data.hottestTime();
                float coldestTime = data.coldestTime();
                float tempVariance = data.temperatureVariance();

                // todo, come up with a better equation for this
                float normalizer = 2 * (float)Math.PI / dayLength;
                float adjInDiff = normalizer * (timeOfDay - hottestTime);
                float adjTotDiff = normalizer * (coldestTime - hottestTime);
                float grandDenom = (float)Math.sin(adjInDiff);
                if (grandDenom > 0) {
                    return temperature + tempVariance * (float)Math.cos(adjInDiff + Math.sin(adjInDiff) * (Math.PI - adjTotDiff) / grandDenom) / 2;
                }
            }
            return temperature;
        }
        return 1;
    }

    public static float getAirResTorque(Level level, double radius, double velocity) {
        double pressure = TekoraDimensionHelpers.getPressure(level);
        // todo, beyond air resistance, we need to wonder about friction applied by blocks in contact with the block.
        //  This could be done by hard coding it (as in using class hierarchies etc) or the use of json files for datapack creators or mods.
        return -0.5f * (float)(pressure * radius * velocity); // this value inputted in air resistance
    }
}
