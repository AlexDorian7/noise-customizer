package org.verselstudios.noisecustomizer.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StructureStart.class)
public abstract class MixinStructureStart {

    private static final Logger LOGGER = LoggerFactory.getLogger("noisecustomizer");

    /**
     * @author Versel
     * @reason A structure piece whose bounding box crosses the 32-bit block coordinate
     * limit wraps around: either into a box spanning ~4.3 billion blocks (running
     * postProcess on it iterates billions of blocks, wedging the single worldgen thread
     * and freezing the server), or - because chunk coords past the limit overflow when
     * shifted and BoundingBox.move does not normalize - into a small but perfectly
     * valid-looking box on the opposite side of the world. Both kinds are skipped.
     *
     * A legitimate piece always lies within a few hundred blocks of the chunk that
     * generated its start; anything farther than 4096 blocks away is corruption from
     * coordinate overflow and is skipped. All real pieces of all structures are well
     * inside that radius (mineshaft piece chains, the longest, stay under ~1000).
     */
    @WrapOperation(
            method = "placeInChunk",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/structure/StructurePiece;postProcess(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/core/BlockPos;)V"
            )
    )
    private void noisecustomizer$skipOverflowedPieces(
            StructurePiece instance,
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox box,
            ChunkPos chunkPos,
            BlockPos anchorPos,
            Operation<Void> original
    ) {
        BoundingBox pieceBox = instance.getBoundingBox();
        long minX = pieceBox.minX();
        long maxX = pieceBox.maxX();
        long minZ = pieceBox.minZ();
        long maxZ = pieceBox.maxZ();

        ChunkPos startChunk = ((StructureStart) (Object) this).getChunkPos();
        long startCenterX = ((long) startChunk.x << 4) + 8;
        long startCenterZ = ((long) startChunk.z << 4) + 8;
        long pieceCenterX = (minX + maxX) / 2;
        long pieceCenterZ = (minZ + maxZ) / 2;

        if (maxX - minX > MAX_PIECE_SPAN
                || maxZ - minZ > MAX_PIECE_SPAN
                || Math.abs(pieceCenterX - startCenterX) > MAX_CENTER_DISTANCE
                || Math.abs(pieceCenterZ - startCenterZ) > MAX_CENTER_DISTANCE) {
            LOGGER.warn(
                    "Skipping structure piece {} at box [{} {} -> {} {}] of start at chunk {} (crossed the 32-bit block limit)",
                    instance.getType(), minX, pieceBox.minY(), maxX, maxZ, startChunk
            );
            return;
        }

        original.call(instance, level, structureManager, generator, random, box, chunkPos, anchorPos);
    }

    private static final long MAX_PIECE_SPAN = 4096;
    private static final long MAX_CENTER_DISTANCE = 4096;
}
