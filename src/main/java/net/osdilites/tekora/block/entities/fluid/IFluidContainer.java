package net.osdilites.tekora.block.entities.fluid;

import net.neoforged.neoforge.transfer.fluid.FluidResource;

@Deprecated
// this is a temporary interface
// in the future, this will get replaced by a modded system so that Tekora fluids can be transferred across different mods
public interface IFluidContainer {
    int transferFluid(FluidResource resource);
}
