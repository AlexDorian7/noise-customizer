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
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces;

/**
 * {@code generateAndAddPiece}'s termination check
 * {@code Math.abs(x - rootBox.minX()) <= 80} uses int subtraction. A piece position
 * that wrapped past the int limit can compute a small "distance" to the root and pass,
 * so the mineshaft piece tree is no longer confined around its root and generation
 * wedges the worldgen thread. Redo the check with long math; when the true distance
 * fits in an int the long check agrees with vanilla, so normal worlds are untouched.
 *
 * <p>Overflowed box factories are hardened in MixinMineshaftCorridor/MixinMineshaftCrossing.
 */
@Mixin(MineshaftPieces.class)
public abstract class MixinMineshaftPieces {

    private static final Logger LOGGER = LoggerFactory.getLogger("NoiseCustomizer");

    @Inject(method = "generateAndAddPiece", at = @At("HEAD"), cancellable = true)
    private static void noisecustomizer$fixProximityOverflow(
            StructurePiece piece, StructurePieceAccessor pieces, RandomSource random,
            int x, int y, int z, Direction direction, int genDepth,
            CallbackInfoReturnable<StructurePiece> cir) {
        if (genDepth > 8) {
            return; // vanilla handles this identically
        }
        BoundingBox box = piece.getBoundingBox();
        long dx = Math.abs((long) x - box.minX());
        long dz = Math.abs((long) z - box.minZ());
        if (dx > 80L || dz > 80L) {
            // Only reachable here when vanilla's int subtraction overflowed.
            LOGGER.warn("[NoiseCustomizer] Rejected wrapped mineshaft piece at ({}, {}, {}) relative to parent box {}",
                    x, y, z, box);
            cir.setReturnValue(null);
        }
    }
}
