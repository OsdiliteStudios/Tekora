package net.osdilites.tekora.entities;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.osdilites.tekora.Tekora;

public class TekoraEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(Tekora.MODID);

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
