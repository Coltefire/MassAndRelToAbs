package net.ctfm.massandreltoabs.client;

import net.ctfm.massandreltoabs.init.MassAndRelToAbsModParticles;
import net.ctfm.massandreltoabs.particle.ColorParticleProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = "massandreltoabs", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class ClientModEvent {

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(MassAndRelToAbsModParticles.COLOR_PARTICLE.get(), sprites -> {
            ParticleSpriteCache.COLOR_PARTICLE_SPRITES = sprites;
            return new ColorParticleProvider(sprites);
        });
    }

}