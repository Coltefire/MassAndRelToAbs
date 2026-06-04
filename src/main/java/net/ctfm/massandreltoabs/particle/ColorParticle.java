package net.ctfm.massandreltoabs.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.world.phys.AABB;

public class ColorParticle extends TextureSheetParticle {
    private final float targetR, targetG, targetB;

    public ColorParticle(ClientLevel level,
                         double x, double y, double z,
                         float r, float g, float b,
                         float scale,
                         int lifetime,
                         SpriteSet sprites) {
        super(level, x, y, z);
        this.targetR = r;
        this.targetG = g;
        this.targetB = b;
        this.setColor(r, g, b);
        this.quadSize = scale;          // 正确设置粒子大小
        this.lifetime = lifetime;       // 使用传入的寿命
        this.gravity = 0;
        this.friction = 0.98f;
        // 随机微小速度（不为零）
        this.xd = (random.nextDouble() - 0.5) * 0.002;
        this.yd = (random.nextDouble() - 0.5) * 0.002;
        this.zd = (random.nextDouble() - 0.5) * 0.002;
        // 从 SpriteSet 获取随机纹理（与粒子描述匹配）
        this.setSprite(sprites.get(level.random));

    }

    public ColorParticle(ClientLevel level,
                         double x, double y, double z,
                         double vx, double vy, double vz,
                         float r, float g, float b,
                         float scale,
                         int lifetime,
                         SpriteSet sprites) {
        super(level, x, y, z);
        this.targetR = r;
        this.targetG = g;
        this.targetB = b;
        this.setColor(r, g, b);
        this.quadSize = scale;
        this.lifetime = lifetime;
        this.gravity = 0;
        this.friction = 0.98f;
        // 使用传入的速度
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.setSprite(sprites.get(level.random));
    }

    @Override
    public void tick() {
        super.tick();
        float fadeStart = 0.7f * this.lifetime;
        if (this.age >= fadeStart) {
            float t = (this.age - fadeStart) / (this.lifetime - fadeStart);
            this.setColor(targetR * (1 - t), targetG * (1 - t), targetB * (1 - t));
        }
    }
    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0; // 全亮
    }

    @Override
    public AABB getRenderBoundingBox(float partialTicks) {
        double radius = 127.0;
        return AABB.ofSize(this.getPos(),radius,radius,radius);
    }
}