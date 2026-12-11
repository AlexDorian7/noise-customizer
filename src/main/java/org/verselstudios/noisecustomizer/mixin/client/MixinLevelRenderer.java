package org.verselstudios.noisecustomizer.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.shaders.Uniform;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.verselstudios.noisecustomizer.Config;

import java.awt.*;

@Mixin(LevelRenderer.class)
public class MixinLevelRenderer {

    @Redirect(
            method = "renderSectionLayer(Lnet/minecraft/client/renderer/RenderType;DDDLorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/shaders/Uniform;set(FFF)V",
                    ordinal = 0
            )
    )
    private void noisecustomizer$useWorldSpaceCameraOffset(
            Uniform uniform,
            float originalX,
            float originalY,
            float originalZ,
            @Local(argsOnly = true, ordinal = 0) double cameraX,
            @Local(argsOnly = true, ordinal = 1) double cameraY,
            @Local(argsOnly = true, ordinal = 2) double cameraZ,
            @Local(ordinal = 0) BlockPos blockpos
    ) {
        try {
            if (Config.WORLD_SPACE_RENDERING.get()) {
                uniform.set(
                        (float) -cameraX,
                        (float) -cameraY,
                        (float) -cameraZ
                );
                return;
            }
        } catch (IllegalStateException e) {
            // ignore
        }


        uniform.set(originalX,originalY,originalZ);
    }
}
