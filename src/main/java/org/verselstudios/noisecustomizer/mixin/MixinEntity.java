package org.verselstudios.noisecustomizer.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.verselstudios.noisecustomizer.Config;


@Mixin(Entity.class)
public abstract class MixinEntity {
    @Redirect(method = "absMoveTo(DDD)V", at = @At(target = "Lnet/minecraft/util/Mth;clamp(DDD)D", value = "INVOKE"))
    private double redirectClamp(double value, double min, double max) {
        return value;
    }

    @Redirect(method = "load", at = @At(target = "Lnet/minecraft/util/Mth;clamp(DDD)D", value = "INVOKE"))
    private double redirectClampReadNbt(double value, double min, double max) {
        return value;
    }


    @Inject(method = "setPos(DDD)V", at = @At("HEAD"), cancellable = true)
    public void setPos(double x, double y, double z, CallbackInfo ci) {
        try {
            if (Config.FLOAT_PHYSICS.get()) {
                x = (float) x;
                y = (float) y;
                z = (float) z;
                this.setPosRaw(x, y, z);
                this.setBoundingBox(this.makeBoundingBox());
                ci.cancel();
            }
        } catch (IllegalStateException e) {
            // ignore
        }
    }

    @Shadow
    public abstract void setBoundingBox(AABB aabb);

    @Shadow
    protected abstract AABB makeBoundingBox();

    @Shadow
    public abstract void setPosRaw(double x, double y, double z);
}
