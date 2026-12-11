package org.verselstudios.noisecustomizer.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoundingBox.class)
public class MixinBoundingBox {

    @Shadow private int minX;
    @Shadow private int maxX;
    @Shadow private int minY;
    @Shadow private int maxY;
    @Shadow private int minZ;
    @Shadow private int maxZ;

    // DOes nothing rn
    @Inject(method = "getCenter", at = @At("HEAD"), cancellable = true)
    public void getCenter(CallbackInfoReturnable<BlockPos> cir) {
        cir.setReturnValue(new BlockPos(this.minX + (this.maxX - this.minX + 1) / 2, this.minY + (this.maxY - this.minY + 1) / 2, this.minZ + (this.maxZ - this.minZ + 1) / 2));
        cir.cancel();
    }
}
