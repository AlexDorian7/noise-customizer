package org.verselstudios.noisecustomizer.mixin;

import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.verselstudios.noisecustomizer.Config;

@Mixin(AABB.class)
public class MixinAABB {
    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 0)
    private static double castX1(double v) {
        try {
            return Config.FLOAT_PHYSICS.get() ? (float) v : v;
        } catch (Exception e) {
            return v;
        }
    }

    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 1)
    private static double castY1(double v) {
        try {
            return Config.FLOAT_PHYSICS.get() ? (float) v : v;
        } catch (IllegalStateException e) {
            return v;
        }
    }

    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 2)
    private static double castZ1(double v) {
        try {
            return Config.FLOAT_PHYSICS.get() ? (float) v : v;
        } catch (IllegalStateException e) {
            return v;
        }
    }

    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 3)
    private static double castX2(double v) {
        try {
            return Config.FLOAT_PHYSICS.get() ? (float) v : v;
        } catch (IllegalStateException e) {
            return v;
        }
    }

    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 4)
    private static double castY2(double v) {
        try {
            return Config.FLOAT_PHYSICS.get() ? (float) v : v;
        } catch (IllegalStateException e) {
            return v;
        }
    }

    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 5)
    private static double castZ2(double v) {
        try {
            return Config.FLOAT_PHYSICS.get() ? (float) v : v;
        } catch (IllegalStateException e) {
            return v;
        }
    }
}
