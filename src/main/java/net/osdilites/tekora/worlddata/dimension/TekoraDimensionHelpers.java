package net.osdilites.tekora.worlddata.dimension;

import net.minecraft.world.level.Level;

public class TekoraDimensionHelpers {
    public static float getGravity(Level level) {
        if (level != null && !level.isClientSide()) {
            return TekoraDimensionDataLoader.get(level).gravity();
        }
        return 9.80665f; // m/s^2
    }

    public static float getPressure(Level level) { // bars (or hundred kPa)
        if (level != null && !level.isClientSide()) {
            return TekoraDimensionDataLoader.get(level).pressure();
        }
        return 1.013f;
    }

    public static int getDayLength(Level level) {
        if (level != null && !level.isClientSide()) {
            return TekoraDimensionDataLoader.get(level).dayLength();
        }
        return 24000;
    }
}
