package org.verselstudios.noisecustomizer.mixin;

import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.verselstudios.noisecustomizer.utils.WorldBounds;

@Mixin(WorldGenRegion.class)
public abstract class MixinWorldGenRegion {

    @Shadow @Final private StaticCache2D<GenerationChunkHolder> cache;
    @Shadow @Final private ChunkAccess center;
    @Shadow @Final private ChunkStep generatingStep;

    /**
     * @author Versel
     * @reason Vanilla WorldGenRegion.getChunk never returns null; it throws a
     * ReportedException whenever it cannot answer, which crashes chunk generation.
     * Near the 32-bit coordinate limit this gets hit through no fault of the
     * generating chunk:
     *
     * 1. Chunks beyond the limit are never generated, but a valid neighbor's steps
     *    still read their neighborhood (structure references sweep radius 8, feature
     *    decoration radius 1, light steps). For those, hand out the empty proto chunk
     *    created by their EMPTY load step: structure references see no starts,
     *    features see air, light sees void.
     *
     * 2. Structures whose bounding box straddles the 2^31 line wrap their int block
     *    coordinates, so a biome/height query can point at a legal chunk on the
     *    opposite side of the world, far outside this region's cache. Hand back the
     *    center chunk so the caller gets a real answer. Far writes are already
     *    rejected by ensureCanWrite, so nothing can corrupt the center chunk.
     */
    @Inject(
            method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void noisecustomizer$safeGetChunk(int x, int z, ChunkStatus status, boolean requireChunk, CallbackInfoReturnable<ChunkAccess> cir) {
        // Outside this region's cache: vanilla would always throw here.
        if (this.center.getPos().getChessboardDistance(x, z) >= this.generatingStep.directDependencies().size()) {
            cir.setReturnValue(this.center);
            return;
        }

        // Inside the region but beyond the 32-bit limit: never generated, only loaded
        // as an empty proto chunk.
        if (!WorldBounds.isChunkAllowed(x, z)) {
            GenerationChunkHolder holder = this.cache.get(x, z);
            ChunkAccess stub = holder.getChunkIfPresent(ChunkStatus.EMPTY);
            cir.setReturnValue(stub != null ? stub : this.center);
        }
    }
}
