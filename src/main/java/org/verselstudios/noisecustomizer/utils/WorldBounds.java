package org.verselstudios.noisecustomizer.utils;

public final class WorldBounds {
    public static final int MAX_CHUNK = Integer.MAX_VALUE / 16; // 134217727
    public static final int MIN_CHUNK = Integer.MIN_VALUE / 16; // -134217728
    public static final int MIN_BLOCK = MIN_CHUNK * 16;         // Integer.MIN_VALUE
    public static final int MAX_BLOCK = MAX_CHUNK * 16 + 15;    // Integer.MAX_VALUE

    private WorldBounds() {
    }

    /**
     * A chunk is allowed only if every block coordinate it covers fits inside a
     * 32-bit int. Anything beyond that cannot be generated (block coords overflow)
     * and must never be scheduled for generation.
     */
    public static boolean isChunkAllowed(int chunkX, int chunkZ) {
        long minX = ((long) chunkX) << 4;
        long maxX = minX + 15;

        long minZ = ((long) chunkZ) << 4;
        long maxZ = minZ + 15;

        return minX >= Integer.MIN_VALUE
                && maxX <= Integer.MAX_VALUE
                && minZ >= Integer.MIN_VALUE
                && maxZ <= Integer.MAX_VALUE;
    }
}
