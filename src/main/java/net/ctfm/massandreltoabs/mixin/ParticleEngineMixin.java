package net.ctfm.massandreltoabs.mixin;

import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void testInit(CallbackInfo ci) {
        System.out.println("MIXIN is running！ V6");
    }
    @ModifyConstant(
            method = "*",  // 匹配所有方法
            constant = @Constant(intValue = 16384)
    )
    private static int particleunlimit$unlimit(int value) {
        System.out.println("Particle Limit change " + value + " to: 9999999");
        return 9999999;
    }
}