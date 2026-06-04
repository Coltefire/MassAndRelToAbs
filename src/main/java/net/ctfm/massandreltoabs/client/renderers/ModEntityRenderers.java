package net.ctfm.massandreltoabs.client.renderers;

import net.ctfm.massandreltoabs.init.MassAndRelToAbsModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;


@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModEntityRenderers {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MassAndRelToAbsModEntities.COLOR_MASS_ENTITY.get(),ColorMassEntityRenderer::new);
    }
}

