package net.ctfm.massandreltoabs.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;

public class ColorParticleProvider implements ParticleProvider<ColorParticleOptions> {
    private final SpriteSet sprites;

    public ColorParticleProvider(SpriteSet sprites) {
        this.sprites = sprites;
    }

    @Override
    public Particle createParticle(ColorParticleOptions options, ClientLevel level,
                                   double x, double y, double z,
                                   double xSpeed, double ySpeed, double zSpeed) {
        return new ColorParticle(level, x, y, z,
                options.r, options.g, options.b, options.scale, options.lifetime, sprites);
    }
}