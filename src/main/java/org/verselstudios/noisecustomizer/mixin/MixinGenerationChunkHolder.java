package org.verselstudios.noisecustomizer.mixin;

import java.util.concurrent.CompletableFuture;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.verselstudios.noisecustomizer.Config;
import org.verselstudios.noisecustomizer.utils.WorldBounds;

/**
 * When GENERATE_FAR_CHUNKS is false, chunks past the 32-bit block limit are never
 * generated: any task that would target one is rejected up front by completing the
 * request with the vanilla UNLOADED_CHUNK error future. Returning a COMPLETED future
 * is what makes this a safe cancellation - marking a ChunkGenerationTask for
 * cancellation instead (scheduleChunkInLayer -> markForCancellation) exits
 * runUntilWait via releaseClaim() without ever completing the holder's future,
 * stranding every waiter on it (the original border freeze).
 *
 * Disallowed chunks can still be pulled through steps as LAYER chunks of an allowed
 * edge chunk's task; MixinChunkStep completes those instantly as empty chunks, which
 * is required for the edge chunk itself to reach FULL.
 */
@Mixin(GenerationChunkHolder.class)
public abstract class MixinGenerationChunkHolder {

    @Shadow @Final protected ChunkPos pos;

    @Inject(method = "scheduleChunkGenerationTask", at = @At("HEAD"), cancellable = true)
    private void noisecustomizer$rejectFarChunkTasks(
            ChunkStatus targetStatus,
            ChunkMap chunkMap,
            CallbackInfoReturnable<CompletableFuture<ChunkResult<ChunkAccess>>> cir
    ) {
        if (!Config.GENERATE_FAR_CHUNKS.get() && !WorldBounds.isChunkAllowed(this.pos.x, this.pos.z)) {
            cir.setReturnValue(GenerationChunkHolder.UNLOADED_CHUNK_FUTURE);
        }
    }
}
