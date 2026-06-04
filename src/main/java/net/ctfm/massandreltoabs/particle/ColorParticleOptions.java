package net.ctfm.massandreltoabs.particle;

import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.ctfm.massandreltoabs.init.MassAndRelToAbsModParticles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.StreamCodec;

public class ColorParticleOptions implements ParticleOptions {
    private final ParticleType<ColorParticleOptions> type;
    public final float r, g, b;
    public final float scale;
    public final int lifetime;

    // 编解码器（用于数据生成/命令，固定默认值即可，因为实际参数通过网络流传输）
    public static final MapCodec<ColorParticleOptions> CODEC = MapCodec.unit(
            new ColorParticleOptions(MassAndRelToAbsModParticles.COLOR_PARTICLE.get(), 0, 0, 0, 0, 0)
    );

    // 网络流编解码器（真正传输粒子参数）
    public static final StreamCodec<ByteBuf, ColorParticleOptions> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ColorParticleOptions decode(ByteBuf buf) {
            float r = buf.readFloat();
            float g = buf.readFloat();
            float b = buf.readFloat();
            float scale = buf.readFloat();
            int lifetime = buf.readInt();
            // 关键：使用已注册的粒子类型，不为 null
            return new ColorParticleOptions(MassAndRelToAbsModParticles.COLOR_PARTICLE.get(), r, g, b, scale, lifetime);
        }

        @Override
        public void encode(ByteBuf buf, ColorParticleOptions options) {
            buf.writeFloat(options.r);
            buf.writeFloat(options.g);
            buf.writeFloat(options.b);
            buf.writeFloat(options.scale);
            buf.writeInt(options.lifetime);
        }
    };

    public ColorParticleOptions(ParticleType<ColorParticleOptions> type, float r, float g, float b, float scale, int lifetime) {
        this.type = type;
        this.r = r;
        this.g = g;
        this.b = b;
        this.scale = scale;
        this.lifetime = lifetime;
    }

    @Override
    public ParticleType<?> getType() {
        return type;
    }
}