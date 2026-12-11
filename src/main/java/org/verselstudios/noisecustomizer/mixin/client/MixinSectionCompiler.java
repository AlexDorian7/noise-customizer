
package org.verselstudios.noisecustomizer.mixin.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.verselstudios.noisecustomizer.Config;

import java.nio.ByteBuffer;
import java.util.List;

@Mixin(SectionCompiler.class)
public abstract class MixinSectionCompiler {

    @Inject(
            method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;",
            at = @At("RETURN")
    )
    private void noisecustomizer$convertVerticesToWorldSpace(
            SectionPos sectionPos,
            RenderChunkRegion region,
            VertexSorting vertexSorting,
            SectionBufferBuilderPack bufferPack,
            List<?> additionalRenderers,
            CallbackInfoReturnable<SectionCompiler.Results> cir
    ) {
        try {
            if (Config.WORLD_SPACE_RENDERING.get()) {
                SectionCompiler.Results results = cir.getReturnValue();

                BlockPos origin = sectionPos.origin();

                for (MeshData meshData : results.renderedLayers.values()) {
                    MeshData.DrawState drawState = meshData.drawState();

                    if (drawState.format() != DefaultVertexFormat.BLOCK) {
                        continue;
                    }

                    ByteBuffer vertices = meshData.vertexBuffer();
                    ByteBuffer buffer = vertices.duplicate().order(vertices.order());

                    int vertexCount = drawState.vertexCount();
                    int stride = drawState.format().getVertexSize();

                    for (int i = 0; i < vertexCount; i++) {
                        int offset = i * stride;

                        float x = buffer.getFloat(offset);
                        float y = buffer.getFloat(offset + 4);
                        float z = buffer.getFloat(offset + 8);

                        buffer.putFloat(offset,
                                (float) ((double) origin.getX() + x));

                        buffer.putFloat(offset + 4,
                                (float) ((double) origin.getY() + y));

                        buffer.putFloat(offset + 8,
                                (float) ((double) origin.getZ() + z));
                    }
                }
            }
        } catch (IllegalStateException e) {
            // ignore
        }
    }
}
