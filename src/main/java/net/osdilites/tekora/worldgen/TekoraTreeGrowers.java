package net.osdilites.tekora.worldgen;

import java.util.Optional;

import net.minecraft.world.level.block.grower.TreeGrower;
import net.osdilites.tekora.Tekora;

public class TekoraTreeGrowers {
    public static final TreeGrower RUBBER = new TreeGrower(Tekora.MODID + ":rubber",
            Optional.empty(), Optional.of(TekoraConfiguredFeatures.RUBBER_TREE), Optional.empty());
    
}