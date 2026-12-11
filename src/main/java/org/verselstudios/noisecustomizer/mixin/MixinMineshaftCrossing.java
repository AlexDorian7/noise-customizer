package org.verselstudios.noisecustomizer.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces;
import org.verselstudios.noisecustomizer.utils.PieceBoxCheck;

/**
 * Reject crossing boxes corrupted by int overflow in {@code move(x, y, z)} near the
 * 32-bit block border (see MixinMineshaftCorridor for the full mechanism).
 * Vanilla crossing spans are at most 7, so the bound below never rejects real boxes.
 */
@Mixin(MineshaftPieces.MineShaftCrossing.class)
public abstract class MixinMineshaftCrossing {

    private static final Logger LOGGER = LoggerFactory.getLogger("NoiseCustomizer");

    @Inject(method = "findCrossing", at = @At("RETURN"), cancellable = true)
    private static void noisecustomizer$rejectOverflowedCrossingBox(
            StructurePieceAccessor pieces, RandomSource random, int x, int y, int z, Direction direction,
            CallbackInfoReturnable<BoundingBox> cir) {
        BoundingBox box = cir.getReturnValue();
        if (box != null && PieceBoxCheck.isCorrupt(box)) {
            LOGGER.warn("[NoiseCustomizer] Rejected overflowed mineshaft crossing box {} at ({}, {}, {})",
                    box, x, y, z);
            cir.setReturnValue(null);
        }
    }
}
