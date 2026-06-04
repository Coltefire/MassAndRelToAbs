package net.ctfm.massandreltoabs.init;

import net.ctfm.massandreltoabs.particle.ColorParticleType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class MassAndRelToAbsModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, "massandreltoabs");

    public static final Supplier<ColorParticleType> COLOR_PARTICLE = PARTICLE_TYPES.register("color_particle",
            () -> new ColorParticleType(false));
}
