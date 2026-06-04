package net.ctfm.massandreltoabs.init;

import net.ctfm.massandreltoabs.client.model.ColorMassEntityModel;
import net.ctfm.massandreltoabs.client.model.MassAndRelToAbsModelLayers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(
        bus = EventBusSubscriber.Bus.MOD,
        value = {Dist.CLIENT}
)
public class MassAndRelToAbsModEntityModels {
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MassAndRelToAbsModelLayers.COLOR_MASS_ENTITY, ColorMassEntityModel::createLayer);
    }

}
