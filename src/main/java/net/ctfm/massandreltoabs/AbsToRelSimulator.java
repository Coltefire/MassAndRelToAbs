package net.ctfm.massandreltoabs;

import net.minecraft.world.phys.Vec3;

public class AbsToRelSimulator {
    private static final Vec3 WORLD_UP = new Vec3(0, 1, 0);
    private static final Vec3 WORLD_RIGHT = new Vec3(1, 0, 0);
    private static final double EPSILON = 1E-6;

    // ===================== 核心：世界 ↔ 实体局部坐标 =====================
    /**
     * 世界坐标 → 实体局部坐标（局部 Y = 速度方向）
     */
    public static Vec3 worldToLocal(Vec3 worldPoint, Vec3 entityPos, Vec3 velocityDir) {
        // 1. 平移到实体为原点
        Vec3 relative = worldPoint.subtract(entityPos);

        // 2. 构建正交基：X(左右), Y(速度/前进), Z(高度)
        Vec3[] basis = createMinecraftBasis(velocityDir);
        Vec3 localX = basis[0];
        Vec3 localY = basis[1];
        Vec3 localZ = basis[2];

        // 3. 投影得到局部坐标（严格 MC 习惯：Z=高度）
        double x = relative.dot(localX);
        double y = relative.dot(localY);
        double z = relative.dot(localZ);

        return new Vec3(x, y, z);
    }

    /**
     * 实体局部坐标 → 世界坐标（局部 Y = 速度方向）
     */
    public static Vec3 localToWorld(Vec3 localPoint, Vec3 entityPos, Vec3 velocityDir) {
        Vec3[] basis = createMinecraftBasis(velocityDir);
        Vec3 localX = basis[0];
        Vec3 localY = basis[1];
        Vec3 localZ = basis[2];

        // 局部坐标转回世界向量
        Vec3 worldVec = localX.scale(localPoint.x)
                .add(localY.scale(localPoint.y))
                .add(localZ.scale(localPoint.z));

        return entityPos.add(worldVec);
    }

    // ===================== 新增：任意两个方向之间的坐标转换 =====================
    /**
     * 将一个向量 从 fromDir 坐标系 转换到 toDir 坐标系
     * 适用于：两个不同朝向/速度方向之间的相对坐标变换
     */
    /**
     * 坐标系变换：将【原点P、法向α】坐标系下的局部坐标O
     * 转换为 【原点Q、法向β】坐标系下的局部坐标
     */
    public static Vec3 transformBetweenFrames(Vec3 localPointO, Vec3 originP, Vec3 normalAlpha, Vec3 originQ, Vec3 normalBeta) {
        // 1. 构建源坐标系基(原点P,法向α)、目标坐标系基(原点Q,法向β)
        Vec3[] basisAlpha = createMinecraftBasis(normalAlpha);
        Vec3[] basisBeta = createMinecraftBasis(normalBeta);

        // 2. 源局部坐标 O → 世界空间坐标 (基于原点P)
        Vec3 worldVector = basisAlpha[0].scale(localPointO.x)
                .add(basisAlpha[1].scale(localPointO.y))
                .add(basisAlpha[2].scale(localPointO.z));
        Vec3 worldPoint = originP.add(worldVector);

        // 3. 世界坐标 → 相对于原点Q的向量
        Vec3 relativeVec = worldPoint.subtract(originQ);

        // 4. 投影到目标坐标系(原点Q,法向β)，得到新局部坐标
        double x = relativeVec.dot(basisBeta[0]);
        double y = relativeVec.dot(basisBeta[1]);
        double z = relativeVec.dot(basisBeta[2]);

        return new Vec3(x, y, z);
    }
    // ===================== 工具方法 =====================
    private static Vec3[] createMinecraftBasis(Vec3 direction) {
        // 速度方向 = 局部 Y 轴
        Vec3 localY = normalizeOrDefault(direction);

        // 选择参考向上
        Vec3 refUp = WORLD_UP;
        if (Math.abs(localY.dot(refUp)) > 0.9999) {
            refUp = WORLD_RIGHT;
        }

        // 局部 X：左右（垂直于速度 + 垂直于高度）
        Vec3 localX = refUp.cross(localY).normalize();
        // 局部 Z：高度（保证右手系 + MC 高度语义）
        Vec3 localZ = localX.cross(localY);

        return new Vec3[]{localX, localY, localZ};
    }

    private static Vec3 normalizeOrDefault(Vec3 vec) {
        if (vec.lengthSqr() < EPSILON) {
            return new Vec3(1, 0, 0);
        }
        return vec.normalize();
    }
}