package org.verselstudios.noisecustomizer.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.verselstudios.noisecustomizer.Config;

/**
 * Sodium port of the world-space rendering feature (the vanilla renderer version
 * lives in MixinLevelRenderer + MixinSectionCompiler, which Sodium bypasses by
 * overwriting LevelRenderer.renderSectionLayer).
 *
 * Sodium renders terrain with region-relative vertex data and uploads the camera
 * translation per region with overflow-safe math:
 *     getCameraTranslation = (float)(regionOrigin - cameraInt) - cameraFrac
 * The int subtraction preserves full precision, so terrain is rock solid even at
 * the 32-bit limit.
 *
 * WORLD_SPACE_RENDERING deliberately does the opposite: it quantizes the region
 * origin and the camera to the float grid BEFORE subtracting, so the geometry
 * wobbles on the coarse float grid at huge coordinates - the same precision loss
 * the vanilla world-space mode introduces.
 *
 * Applied only when Sodium is loaded (see NoiseCustomizerMixinConfigPlugin).
 * require = 0 so a future Sodium version that moves these internals degrades to
 * a no-op instead of crashing.
 */
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.DefaultChunkRenderer", remap = false)
public abstract class SodiumWorldSpaceRendererMixin {

    @Redirect(
            method = "setModelMatrixUniforms",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/DefaultChunkRenderer;getCameraTranslation(IIF)F",
                    remap = false
            ),
            require = 0
    )
    private static float noisecustomizer$worldSpaceCameraTranslation(int regionOrigin, int cameraInt, float cameraFrac) {
        try {

            if (Config.WORLD_SPACE_RENDERING.get()) {
                // Quantize first, subtract second - this is what makes it wobble.
                return (float) regionOrigin - ((float) cameraInt + cameraFrac);
            }
        } catch (IllegalStateException ignored) {
            // config not available yet - fall through to vanilla sodium behavior
        }
        return (float) (regionOrigin - cameraInt) - cameraFrac;
    }
}
