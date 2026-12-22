package net.osdilites.tekora.fluid;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.level.Level;

public class TekoraSpecializedChemicalCloud extends AreaEffectCloud {
    public TekoraSpecializedChemicalCloud(Level level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Override
    public void tick() {
        Level lvl = this.level();
        if (lvl instanceof ServerLevel serverLevel) {
            super.baseTick();
            // todo, introduce specialization so some effects are not affected in specific ways.
        } else {
            super.tick();
        }
    }
}
