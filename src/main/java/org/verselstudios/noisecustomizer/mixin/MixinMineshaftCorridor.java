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
 * Reject corridor boxes corrupted by int overflow in {@code move(x, y, z)} near the
 * 32-bit block border: when {@code x + span} overflows, the stored maxX wraps negative
 * and the box becomes inverted with a true span of ~4.3 billion. Such a box hardly ever
 * collides with anything, so the corrupt piece gets accepted, and its addChildren side
 * loop then walks the whole span (~840M iterations), wedging the worldgen thread.
 * Vanilla corridor spans are at most 20, so the bound below never rejects real boxes.
 */
@Mixin(MineshaftPieces.MineShaftCorridor.class)
public abstract class MixinMineshaftCorridor {

    private static final Logger LOGGER = LoggerFactory.getLogger("NoiseCustomizer");

    @Inject(method = "findCorridorSize", at = @At("RETURN"), cancellable = true)
    private static void noisecustomizer$rejectOverflowedCorridorBox(
            StructurePieceAccessor pieces, RandomSource random, int x, int y, int z, Direction direction,
            CallbackInfoReturnable<BoundingBox> cir) {
        BoundingBox box = cir.getReturnValue();
        if (box != null && PieceBoxCheck.isCorrupt(box)) {
            LOGGER.warn("[NoiseCustomizer] Rejected overflowed mineshaft corridor box {} at ({}, {}, {})",
                    box, x, y, z);
            cir.setReturnValue(null);
        }
    }
}
