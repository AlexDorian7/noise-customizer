package org.verselstudios.noisecustomizer.mixin;

import java.util.concurrent.CompletableFuture;

import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.verselstudios.noisecustomizer.utils.WorldBounds;

@Mixin(ChunkStep.class)
public abstract class MixinChunkStep {

    @Shadow @Final private ChunkStatus targetStatus;

    /**
     * @author Versel
     * @reason Chunks past the 32-bit block limit can never run real worldgen (their own
     * block coordinates overflow int), but neighboring chunks up to the limit need them
     * to complete the whole status chain: FEATURES requires neighbors at CARVERS, LIGHT
     * requires neighbors at INITIALIZE_LIGHT, and a chunk is only sent to the client
     * once all 8 neighbors reached FULL. So for disallowed chunks, ALL worldgen steps
     * except the final FULL complete instantly without doing anything - the chunk stays
     * an empty proto chunk (pure air) and becomes an empty LevelChunk at the full step.
     *
     * INITIALIZE_LIGHT and LIGHT are bypassed too: the light engine cannot handle chunk
     * sections whose block coordinates overflow int (below -2^31 / above 2^31-1), and a
     * crash or stall inside a light task leaves the light future - and with it every
     * neighboring chunk's FULL future - suspended forever. Sky light at the border is
     * handled by the extended light storages treating never-lit chunks as open air.
     */
    @Inject(
            method = "apply",
            at = @At("HEAD"),
            cancellable = true
    )
    private void noisecustomizer$emptyWorldgenForDisallowedChunks(
            WorldGenContext worldGenContext,
            StaticCache2D<GenerationChunkHolder> cache,
            ChunkAccess chunk,
            CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir
    ) {
        if (this.targetStatus != ChunkStatus.EMPTY
                && this.targetStatus != ChunkStatus.FULL
                && !WorldBounds.isChunkAllowed(chunk.getPos().x, chunk.getPos().z)) {
            cir.setReturnValue(CompletableFuture.completedFuture(chunk));
        }
    }
}
