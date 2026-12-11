package org.verselstudios.noisecustomizer.mixin;

import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.verselstudios.noisecustomizer.Config;

@Mixin(AABB.class)
public class MixinAABB {

    /**
     * Saturating float cast for AABB coordinates. Near the 32-bit block limit, float
     * precision (ulp 128-256) rounds corners UP across the int boundary, e.g.
     * (float) 2147483599.3 == 2147483648.0f, which then overflows to -2147483648 when
     * converted to an int block position. That turns the entity-inside-block iteration
     * into a 4-billion-block loop and freezes the client. Clamping to the largest float
     * strictly inside the int range prevents the wrap.
     */
    private static double noisecustomizer$saturate(double v) {

        if (v >= 2147483647.0D) {
            return 2147483647.0D;
        }
        if (v <= -2147483648.0D) {
            return -2147483648.0D;
        }

        try {
            if (Config.FLOAT_PHYSICS.get())
                return (float) v;
        } catch (Exception e) {
            // ignore
        }
        return v;
    }


    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 0)
    private static double castX1(double v) {
        return noisecustomizer$saturate(v);
    }

    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 1)
    private static double castY1(double v) {
        return noisecustomizer$saturate(v);
    }

    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 2)
    private static double castZ1(double v) {
        return noisecustomizer$saturate(v);
    }

    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 3)
    private static double castX2(double v) {
        return noisecustomizer$saturate(v);
    }

    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 4)
    private static double castY2(double v) {
        return noisecustomizer$saturate(v);
    }

    @ModifyVariable(method = "<init>(DDDDDD)V", at =  @At("HEAD"), argsOnly = true, ordinal = 5)
    private static double castZ2(double v) {
        return noisecustomizer$saturate(v);
    }
}
