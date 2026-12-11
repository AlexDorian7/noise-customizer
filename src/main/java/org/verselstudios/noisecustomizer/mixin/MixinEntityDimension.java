package org.verselstudios.noisecustomizer.mixin;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.verselstudios.noisecustomizer.Config;

@Mixin(EntityDimensions.class)
public class MixinEntityDimension {

    @Final
    @Shadow
    private float width;

    @Final
    @Shadow
    private float height;

    @Inject(method = "makeBoundingBox(DDD)Lnet/minecraft/world/phys/AABB;", at = @At("RETURN"), cancellable = true)
    public void makeBoundingBox(double x, double y, double z, CallbackInfoReturnable<AABB> cir) {
        try {
            if (Config.FLOAT_PHYSICS.get()) {
                float f = this.width / 2.0F;
                float f1 = this.height;

                float xl = (float) (x - f);
                float zl = (float) (z - f);
                float xh = (float) (x + f);
                float zh = (float) (z + f);
                float fy = (float) y;
                float yh = fy + f1;

                cir.setReturnValue(new AABB(xl, fy, zl, xh, yh, zh));
            }
        } catch (IllegalStateException e) {
            // ignore
        }

    }
}
