package net.osdilites.tekora.fluid;

import net.neoforged.neoforge.fluids.FluidStack;
import net.osdilites.tekora.data.TekoraComponents;

public class FluidHelpers {
    public static float getTemperatureOrDefault(FluidStack stack) {
        if (stack.has(TekoraComponents.TEMPERATURE)) {
            Float val = stack.get(TekoraComponents.TEMPERATURE);
            if (val != null) {
                return val;
            }
        }
        float norm = stack.getFluid().getFluidType().getTemperature(stack);
        stack.set(TekoraComponents.TEMPERATURE, norm);
        return norm;
    }

    public static void addHeat(FluidStack stack, float heat) {
        float volume = stack.amount();
        float spcHeat = stack.getFluid().getFluidType() instanceof ChemicalFluidType chemical ? (float)chemical.getSpecificHeat() : 4.18f;
        float curTemp = getTemperatureOrDefault(stack) + heat / (volume * spcHeat);
        stack.set(TekoraComponents.TEMPERATURE, curTemp);
    }
}
