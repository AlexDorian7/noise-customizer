package org.verselstudios.noisecustomizer.utils;

import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * True iff the box is inverted or larger than any vanilla mineshaft piece can be
 * (corridor spans max 20, crossing spans max 7). Used to detect boxes corrupted by
 * int overflow in BoundingBox.move near the 32-bit block border.
 */
public final class PieceBoxCheck {

    private static final long MAX_PIECE_SPAN = 64L;

    private PieceBoxCheck() {
    }

    public static boolean isCorrupt(BoundingBox box) {
        long xSpan = (long) box.maxX() - box.minX() + 1L;
        long zSpan = (long) box.maxZ() - box.minZ() + 1L;
        return xSpan > MAX_PIECE_SPAN || zSpan > MAX_PIECE_SPAN || xSpan <= 0L || zSpan <= 0L;
    }
}
