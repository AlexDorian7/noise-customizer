package org.verselstudios.noisecustomizer.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.verselstudios.noisecustomizer.utils.WorldBounds;

@Mixin(ServerGamePacketListenerImpl.class)
public class MixinServerGamePacketListenerImpl {

    /**
     * @author Versel
     * @reason Instead of the 30 mil border, clamp to the last generatable block
     *         (32-bit limit). Beyond it chunks can never generate, and a sync
     *         getChunk there would crash the server.
     */
    @Overwrite
    private static double clampHorizontal(double value) {
        return Mth.clamp(value, WorldBounds.MIN_BLOCK, WorldBounds.MAX_BLOCK);
    }

    /**
     * @author Versel
     * @reason To remove 30 mil border
     */
    @Overwrite
    private static double clampVertical(double value) {
        return value;
    }
}
