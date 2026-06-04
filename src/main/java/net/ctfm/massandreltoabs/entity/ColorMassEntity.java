package net.ctfm.massandreltoabs.entity;

import net.ctfm.massandreltoabs.AbsToRelSimulator;
import net.ctfm.massandreltoabs.client.ParticleSpriteCache;
import net.ctfm.massandreltoabs.particle.ColorParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;

public class ColorMassEntity extends AbstractMassEntity {
    // 是否开启路径轨迹
    private boolean trackParticleEnabled = true;

    // 颜色同步
    private static final EntityDataAccessor<Integer> DATA_COLOR =
            SynchedEntityData.defineId(ColorMassEntity.class, EntityDataSerializers.INT);

    // 特效掩码同步（位掩码，每个比特代表一种特效）
    private static final EntityDataAccessor<Integer> DATA_EFFECT_MASK =
            SynchedEntityData.defineId(ColorMassEntity.class, EntityDataSerializers.INT);

    // 特效标志常量
    public static final int EFFECT_SPIRAL = 1 << 0;
    public static final int EFFECT_UNSET_SPIRAL = 1 << 1;
    public static final int EFFECT_CONE   = 1 << 2;
    public static final int EFFECT_RINGS   = 1 << 3;
    public static final int EFFECT_RING_SHRINK   = 1 << 4;
    public static final int EFFECT_RING_EXTEND   = 1 << 5;
    public static final int EFFECT_STRIKE   = 1 << 6;

    private int entityTick = 0;

    // 客户端真实速度（基于上一帧位置差）
    private Vec3 lastPos = Vec3.ZERO;
    private Vec3 realVelocity = Vec3.ZERO;
    private double realVelocityLength = 0;
    private boolean hasLast = false;

    public ColorMassEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_COLOR, 0xFFFFFF);
        builder.define(DATA_EFFECT_MASK, 0);
    }

    // ======================= 颜色相关 =======================
    public void setColor(int r, int g, int b) {
        int rgb = ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
        this.entityData.set(DATA_COLOR, rgb);
    }

    public void setColor(int rgb) {
        this.entityData.set(DATA_COLOR, rgb);
    }

    public void setColor(float r, float g, float b) {
        setColor((int)(r * 255), (int)(g * 255), (int)(b * 255));
    }

    public int getColor() {
        return this.entityData.get(DATA_COLOR);
    }

    public int[] getColorComponents() {
        int rgb = getColor();
        return new int[]{
                (rgb >> 16) & 0xFF,
                (rgb >> 8) & 0xFF,
                rgb & 0xFF
        };
    }

    // ======================= 特效类型（数组形式，内部转换为掩码） =======================
    public void setEffectTypes(int[] types) {
        int mask = 0;
        for (int t : types) {
            if (t == 0) mask |= EFFECT_SPIRAL;
            else if (t == 1) mask |= EFFECT_UNSET_SPIRAL;
            else if (t == 2) mask |= EFFECT_CONE;
            else if (t == 3) mask |= EFFECT_RINGS;
            else if (t == 4) mask |= EFFECT_RING_SHRINK;
            else if (t == 5) mask |= EFFECT_RING_EXTEND;
            else if (t == 6) mask |= EFFECT_STRIKE;
        }
        this.entityData.set(DATA_EFFECT_MASK, mask);
    }

    public int[] getEffectTypes() {
        int mask = this.entityData.get(DATA_EFFECT_MASK);
        ArrayList<Integer> list = new ArrayList<>();
        if ((mask & EFFECT_SPIRAL) != 0) list.add(0);
        if ((mask & EFFECT_UNSET_SPIRAL) != 0)   list.add(1);
        if ((mask & EFFECT_CONE) != 0)   list.add(2);
        if ((mask & EFFECT_RINGS) != 0)   list.add(3);
        if ((mask & EFFECT_RING_SHRINK) != 0)   list.add(4);
        if ((mask & EFFECT_RING_EXTEND) != 0)   list.add(5);
        if ((mask & EFFECT_STRIKE) != 0)   list.add(6);
        return list.stream().mapToInt(i -> i).toArray();
    }
    //特效相关
    private boolean particleInit = false;
    private Vec3 lastTrackPos = this.position();
    private Vec3 lastSpiralPos = this.position();


    // ======================= 主更新循环 =======================
    @Override
    public void tick() {
        if(!this.particleInit){
            lastTrackPos = this.position();
            lastSpiralPos = this.position();
            particleInit = true;
        }
        super.tick();

        if (this.level() instanceof ClientLevel) {
            // 客户端：计算真实速度（基于上一帧位置差）
            Vec3 currentPos = this.position();
            if (hasLast) {
                Vec3 displacement = currentPos.subtract(lastPos);
                // 位移 / 0.05 = 速度（米/秒）
                realVelocity = displacement.scale(20.0);
                realVelocityLength = realVelocity.length();
            }
            lastPos = currentPos;
            hasLast = true;

            spawnTrack();
            int mask = this.entityData.get(DATA_EFFECT_MASK);
            spawnEffectParticle(mask);
        }

        entityTick = (entityTick + 1) % 360000;
    }

    // ======================= 轨迹粒子 =======================
    private void spawnTrack() {
        if (!this.trackParticleEnabled) {
            lastTrackPos = this.position();
            return;
        }

        if (!(this.level() instanceof ClientLevel clientLevel)) return;

        if (!hasLast) {
            lastTrackPos = this.position();
        }

        int[] rgb = getColorComponents();
        float rf = rgb[0] / 255.0f;
        float gf = rgb[1] / 255.0f;
        float bf = rgb[2] / 255.0f;

        Vec3 pos = this.position();
        Vec3 deltaMove = realVelocity.scale(0.05);
        Vec3 line = pos.subtract(lastTrackPos).add(deltaMove);
        double length = line.length();
        if (length < 1e-6) return; // 无位移，跳过

        int count = (int) (1 + length * 50);

        Vec3 step = line.scale(1.0 / count);
        Vec3 particlePos = lastTrackPos;
        for (int i = 1; i <= count; i++) {
            particlePos = particlePos.add(step);
            ColorParticle particle = new ColorParticle(clientLevel,
                    particlePos.x, particlePos.y, particlePos.z,
                    rf, gf, bf,
                    0.002f,
                    200,
                    ParticleSpriteCache.COLOR_PARTICLE_SPRITES);
            Minecraft.getInstance().particleEngine.add(particle);
        }
        lastTrackPos = pos; // 记录最后一个粒子位置
    }

    // ======================= 特效生成（统一方法，根据掩码调用具体特效） =======================
    private void spawnEffectParticle(int mask) {
        if (this.level() instanceof ClientLevel clientLevel) {
            int[] rgb = getColorComponents();
            float rf = rgb[0] / 255.0f;
            float gf = rgb[1] / 255.0f;
            float bf = rgb[2] / 255.0f;
            Vec3 pos = this.position();
            double speed = realVelocity.length();

            // 螺旋线特效 (type 0)
            if ((mask & EFFECT_SPIRAL) != 0) {
                double r = 0.5;
                double rads = Math.PI * (45.0F / 360)*speed/2.5;
                Vec3 particlePos = this.position().add(r,0,0);
                Vec3 localParticlePos = AbsToRelSimulator.worldToLocal(lastSpiralPos,pos,realVelocity);
                double theta = localParticlePos.x!=0? Math.atan2(localParticlePos.z,localParticlePos.x):0;
                double dy = localParticlePos.y;
                double length = speed / 20 - dy;
                int count = (int)(length * 40 + 12 );
                for (int i = 1; i <= count; i++) {
                    double x = r * Math.cos(theta + rads * i / count);
                    double y = dy + ((double) i) / count * length;
                    double z = r * Math.sin(theta + rads * i / count);
                    Vec3 abs = new Vec3(x, y, z);
                    particlePos = AbsToRelSimulator.localToWorld(abs, pos, realVelocity);
                    ColorParticle particle = new ColorParticle(
                            clientLevel,
                            particlePos.x, particlePos.y, particlePos.z,
                            rf, gf, bf,
                            0.01f,
                            500,
                            ParticleSpriteCache.COLOR_PARTICLE_SPRITES);
                    Minecraft.getInstance().particleEngine.add(particle);
                }
                this.lastSpiralPos = particlePos;
            }else{
                this.lastSpiralPos = pos;
            }
            // 螺旋线特效，无旋转(type 1)
            if ((mask & EFFECT_UNSET_SPIRAL) != 0) {
                double r = 0.5;
                double rads = Math.PI * (45.0F / 360)*speed/2.5;
                Vec3 particlePos = pos;
                double theta = entityTick * rads;
                double length = speed / 20;
                int count = (int)(length * 40 + 12 );
                for (int i = 1; i <= count; i++) {
                    double x = r * Math.cos(rads * (1.0F*i / count + theta));
                    double y = ((double) i) / count * length;
                    double z = r * Math.sin(rads * (1.0F*i / count + theta));
                    particlePos = pos.add(x,y,z);
                    ColorParticle particle = new ColorParticle(
                            clientLevel,
                            particlePos.x, particlePos.y, particlePos.z,
                            rf, gf, bf,
                            0.01f,
                            500,
                            ParticleSpriteCache.COLOR_PARTICLE_SPRITES);
                    Minecraft.getInstance().particleEngine.add(particle);
                }
            }
            // 圆锥喷射特效 (type 2)
            if ((mask & EFFECT_CONE) != 0) {
                double maxAngle = 10;
                double h = 5;
                double rMax = h*Math.tan(maxAngle*(Math.PI/180));
                int count = 5 + (int)(speed * 2);
                for (int i = 0; i < count; i++) {
                    double r = rMax * Math.sqrt(random.nextDouble());
                    double theta = random.nextDouble() * 2 * Math.PI;
                    double vxe = r * Math.cos(theta);
                    double vye = -h;
                    double vze = r * Math.sin(theta);
                    Vec3 particlePos = new Vec3(
                            (random.nextDouble() - 0.5) * 0.2,
                            (random.nextDouble() - 0.5) * 0.2,
                            (random.nextDouble() - 0.5) * 0.2
                    );
                    Vec3 particleVelEnd = new Vec3(vxe,vye,vze);
                    particleVelEnd = AbsToRelSimulator.localToWorld(particleVelEnd,pos,realVelocity);
                    particlePos = AbsToRelSimulator.localToWorld(particlePos,pos,realVelocity);
                    Vec3 particleVel = particleVelEnd.subtract(particlePos).normalize().scale(random.nextDouble()*2);
                    ColorParticle particle = new ColorParticle(
                            clientLevel,
                            particlePos.x, particlePos.y, particlePos.z,
                            particleVel.x, particleVel.y, particleVel.z,
                            rf, gf, bf,
                            0.04f,
                            140,
                            ParticleSpriteCache.COLOR_PARTICLE_SPRITES
                    );
                    Minecraft.getInstance().particleEngine.add(particle);
                }
            }
            //type 3
            if ((mask & EFFECT_RINGS) != 0) {
                double r = 0.5;
                double density = 60;
                for (int i = 1; i <= density; i++) {
                    double x = r * Math.cos(2 * Math.PI * i / density);
                    double y = 0;
                    double z = r * Math.sin(2 * Math.PI * i / density);
                    Vec3 abs = new Vec3(x, y, z);
                    Vec3 particlePos = AbsToRelSimulator.localToWorld(abs, pos, realVelocity);
                    ColorParticle particle = new ColorParticle(
                            clientLevel,
                            particlePos.x, particlePos.y, particlePos.z,
                            rf, gf, bf,
                            0.01f,
                            20,
                            ParticleSpriteCache.COLOR_PARTICLE_SPRITES);
                    Minecraft.getInstance().particleEngine.add(particle);
                }
            }
            //type 4
            if ((mask & EFFECT_RING_SHRINK) != 0) {
                if(entityTick%2==0){
                    double r = 2;
                    double density = 60*r;
                    int shrinkTime = 40;//tick
                    for (int i = 1; i <= density; i++) {
                        double theta = random.nextDouble() * 2 * Math.PI;
                        double x = r * Math.cos(theta + 2 * Math.PI * i / density);
                        double y = 0;
                        double z = r * Math.sin(theta + 2 * Math.PI * i / density);
                        Vec3 abs = new Vec3(x, y, z);
                        Vec3 particlePos = AbsToRelSimulator.localToWorld(abs, pos, realVelocity);
                        Vec3 particleVelocity = particlePos.subtract(pos).scale(1.0F/shrinkTime);
                        ColorParticle particle = new ColorParticle(
                                clientLevel,
                                particlePos.x, particlePos.y, particlePos.z,
                                -particleVelocity.x, -particleVelocity.y, -particleVelocity.z,
                                rf, gf, bf,
                                0.01f,
                                shrinkTime,
                                ParticleSpriteCache.COLOR_PARTICLE_SPRITES);
                        Minecraft.getInstance().particleEngine.add(particle);
                    }
                }
            }
            //type 5
            if ((mask & EFFECT_RING_EXTEND) != 0) {
                if(entityTick%(int)(10/this.realVelocity.length()+1)==0){
                    double theta = entityTick * Math.PI*5;
                    double r = 0.01;
                    double speedMul = 5;
                    double density = 200;
                    int Time = 100;//tick
                    for (int i = 1; i <= density; i++) {
                        double x = r * Math.cos(theta + 2 * Math.PI * i / density);
                        double y = 0;
                        double z = r * Math.sin(theta + 2 * Math.PI * i / density);
                        Vec3 abs = new Vec3(x, y, z);
                        Vec3 particlePos = AbsToRelSimulator.localToWorld(abs, pos, realVelocity);
                        Vec3 particleVelocity = particlePos.subtract(pos).scale(speedMul);
                        ColorParticle particle = new ColorParticle(
                                clientLevel,
                                particlePos.x, particlePos.y, particlePos.z,
                                particleVelocity.x, particleVelocity.y, particleVelocity.z,
                                rf, gf, bf,
                                0.01f,
                                Time,
                                ParticleSpriteCache.COLOR_PARTICLE_SPRITES);
                        Minecraft.getInstance().particleEngine.add(particle);
                    }
                }
            }
            //type 6
            if ((mask & EFFECT_STRIKE) != 0) {
                double r = 0.01;
                double density = 120;
                int time = 20;//tick
                for (int i = 1; i <= density; i++) {
                    double theta = random.nextDouble() * 2 * Math.PI;
                    double x = r * Math.cos(theta + 2 * Math.PI * i / density);
                    double y = 0;
                    double z = r * Math.sin(theta + 2 * Math.PI * i / density);
                    Vec3 abs = new Vec3(x, y, z);
                    Vec3 particlePos = AbsToRelSimulator.localToWorld(abs, pos, realVelocity);
                    Vec3 particleVelocity = particlePos.subtract(pos).scale(1.0F/time*200);
                    particleVelocity = particleVelocity.add(particleVelocity.scale(0.999));
                    particlePos = particlePos.add(realVelocity.normalize());
                    ColorParticle particle = new ColorParticle(
                            clientLevel,
                            particlePos.x, particlePos.y, particlePos.z,
                            -particleVelocity.x, -particleVelocity.y, -particleVelocity.z,
                            rf, gf, bf,
                            0.01f,
                            time,
                            ParticleSpriteCache.COLOR_PARTICLE_SPRITES);
                    Minecraft.getInstance().particleEngine.add(particle);
                }
            }
        }
    }

    // ======================= NBT 保存 / 加载 =======================
    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("TrackParticleEnabled", trackParticleEnabled);
        int[] rgb = getColorComponents();
        compound.putIntArray("ColorRGB", rgb);
        compound.putIntArray("EffectTypes", getEffectTypes());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("TrackParticleEnabled")) {
            trackParticleEnabled = compound.getBoolean("TrackParticleEnabled");
        }
        if (compound.contains("ColorRGB", Tag.TAG_INT_ARRAY)) {
            int[] rgb = compound.getIntArray("ColorRGB");
            if (rgb.length >= 3) {
                setColor(rgb[0], rgb[1], rgb[2]);
            }
        } else if (compound.contains("color")) {
            setColor(compound.getInt("color"));
        } else if (compound.contains("ColorR")) {
            int r = compound.getInt("ColorR");
            int g = compound.getInt("ColorG");
            int b = compound.getInt("ColorB");
            setColor(r, g, b);
        }

        if (compound.contains("EffectTypes")) {
            int[] types = compound.getIntArray("EffectTypes");
            setEffectTypes(types);
        }
    }
}