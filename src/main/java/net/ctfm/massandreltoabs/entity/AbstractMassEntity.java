package net.ctfm.massandreltoabs.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.MoverType;

public abstract class AbstractMassEntity extends Entity {
    // 质量，单位：任意（建议 1.0 为标准质量）
    protected double mass = 1.0;

    // 每 tick 累积的力，每次 tick 开始前由外部引力管理器填充
    private Vec3 accumulatedForce = Vec3.ZERO;

    // 最大加速度限制（方块/秒²），防止极小距离时爆炸
    protected double maxAcceleration = 50.0;

    // 引力常数 G（视觉舒适值，非真实物理）
    public static final double G = 0.8;

    // 最小距离平方，避免力无限大
    public static final double MIN_DIST_SQ = 0.5 * 0.5;

    // 是否开启引力作用
    private boolean gravityEnabled = true;

    public AbstractMassEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
        this.noPhysics = true;
    }
    @Override
    public boolean isAlwaysTicking() {
        return true;
    }
    // ======================= 质量相关 =======================
    public double getMass() {
        return mass;
    }

    public void setMass(double mass) {
        // 避免零或负质量，最小 0.001 防止除零
        this.mass = Math.max(0.001, mass);
    }

    // ======================= 力的管理 =======================
    public void addForce(Vec3 force) {
        this.accumulatedForce = this.accumulatedForce.add(force);
    }

    public void clearForces() {
        this.accumulatedForce = Vec3.ZERO;
    }

    public Vec3 getCurrentForce() {
        return accumulatedForce;
    }

    // 引力开关
    public boolean isGravityEnabled() {
        return gravityEnabled;
    }

    public void setGravityEnabled(boolean enabled) {
        this.gravityEnabled = enabled;
    }
    // ======================= NBT 保存/读取 =======================
    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        compound.putDouble("Mass", mass);
        compound.putBoolean("GravityEnabled", gravityEnabled);
        // maxAcceleration 可选保存，这里也保存便于调试
        compound.putDouble("MaxAcceleration", maxAcceleration);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        if (compound.contains("Mass")) {
            setMass(compound.getDouble("Mass"));
        }
        if (compound.contains("GravityEnabled")) {
            gravityEnabled = compound.getBoolean("GravityEnabled");
        }
        if (compound.contains("MaxAcceleration")) {
            maxAcceleration = compound.getDouble("MaxAcceleration");
        }
    }

    // ======================= 运动更新 =======================
    @Override
    public void tick() {
        // 1. 根据合力更新速度（欧拉积分，dt = 1/20 秒）
        applyForcesAndUpdateMotion();

        this.move(MoverType.SELF, this.getDeltaMovement().scale(0.05));
        // 2. 调用原版 tick，处理移动、碰撞、位置更新等
        super.tick();

        // 3. 清空力，准备下一帧
        clearForces();
    }

    private void applyForcesAndUpdateMotion() {
        if (mass <= 0) return; // 质量无效，不更新
        // 计算加速度 = F / m
        Vec3 acceleration = accumulatedForce.scale(1.0 / mass);

        // 限幅
        double accSq = acceleration.lengthSqr();
        double maxAccSq = maxAcceleration * maxAcceleration;
        if (accSq > maxAccSq) {
            acceleration = acceleration.scale(Math.sqrt(maxAccSq / accSq));
        }

        // 更新速度: v += a * dt (dt = 0.05 秒，因为 20 ticks/秒)
        Vec3 currentVel = this.getDeltaMovement();
        Vec3 newVel = currentVel.add(acceleration.scale(0.05));
        this.setDeltaMovement(newVel);
    }

    // ======================= 工具方法（局部坐标系变换，供子类使用） =======================
    public Vec3 getForwardDirection() {
        Vec3 vel = this.getDeltaMovement();
        double lenSq = vel.lengthSqr();
        if (lenSq < 1e-6) {
            return new Vec3(1, 0, 0); // 默认方向
        }
        return vel.scale(1.0 / Math.sqrt(lenSq));
    }

    public Vec3[] getLocalCoordinateSystem() {
        Vec3 t = getForwardDirection();
        Vec3 worldUp = new Vec3(0, 1, 0);
        if (Math.abs(t.y) > 0.9999) {
            worldUp = new Vec3(0, 0, 1);
        }
        Vec3 n = worldUp.cross(t).normalize();
        Vec3 b = t.cross(n).normalize();
        return new Vec3[]{t, n, b};
    }

    public Vec3 localToAbsolute(Vec3 localOffset) {
        Vec3[] axes = getLocalCoordinateSystem();
        Vec3 absOffset = axes[0].scale(localOffset.x)
                .add(axes[1].scale(localOffset.y))
                .add(axes[2].scale(localOffset.z));
        return this.position().add(absOffset);
    }
}