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

    // Computes the center with long math so boxes near the 32-bit block limit cannot
    // overflow (vanilla and the old version here both overflowed on maxX - minX).
    @Inject(method = "getCenter", at = @At("HEAD"), cancellable = true)
    public void getCenter(CallbackInfoReturnable<BlockPos> cir) {
        cir.setReturnValue(new BlockPos(
                (int) (this.minX + ((long) this.maxX - this.minX + 1) / 2),
                (int) (this.minY + ((long) this.maxY - this.minY + 1) / 2),
                (int) (this.minZ + ((long) this.maxZ - this.minZ + 1) / 2)
        ));
        cir.cancel();
    }
}
