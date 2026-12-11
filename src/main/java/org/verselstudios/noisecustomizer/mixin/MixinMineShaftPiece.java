package org.verselstudios.noisecustomizer.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(targets = "net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces$MineShaftPiece")
public abstract class MixinMineShaftPiece {

    /**
     * Fix a bug where the center was calculated in a way that could overflow
     * @param args The args passed to the original call
     * @param i min x
     * @param j min y
     * @param k min z
     * @param l mak x
     * @param i1 max y
     * @param j1 max z
     */
    @ModifyArgs(
            method = "isInInvalidLocation",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;<init>(III)V"
            )
    )
    private void noisecustomizer$fixMidpointOverflow(
            Args args,
            @Local(ordinal = 0) int i,
            @Local(ordinal = 1) int j,
            @Local(ordinal = 2) int k,
            @Local(ordinal = 3) int l,
            @Local(ordinal = 4) int i1,
            @Local(ordinal = 5) int j1
    ) {
        args.set(0, (int) (((long) i + l) / 2L));
        args.set(1, (int) (((long) j + i1) / 2L));
        args.set(2, (int) (((long) k + j1) / 2L));
    }
}