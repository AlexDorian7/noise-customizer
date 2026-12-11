package org.verselstudios.noisecustomizer.mixin.plugin;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Skips mixins that hook vanilla chunk rendering when a Sodium-family renderer is
 * installed, and instead applies a Sodium-specific port of the world-space
 * rendering feature. Sodium overwrites LevelRenderer.renderSectionLayer and never
 * invokes vanilla SectionCompiler, so MixinLevelRenderer's redirect in
 * renderSectionLayer fails to prepare ("cannot inject into ... merged by ...
 * LevelRendererMixin") and MixinSectionCompiler would be dead code anyway.
 */
public class NoiseCustomizerMixinConfigPlugin implements IMixinConfigPlugin {

    /**
     * Marker class of the Sodium renderer (also matched by its forks via their own
     * copy of this class name being absent). Probed with the plugin's own classloader,
     * which is the same loader the mixins use - FML's ModList is NOT visible here.
     */
    private static final String SODIUM_MARKER_CLASS = "net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer";

    private Boolean rendererModLoaded;

    private boolean isRendererModLoaded() {
        if (this.rendererModLoaded == null) {
            try {
                Class.forName(SODIUM_MARKER_CLASS, false, NoiseCustomizerMixinConfigPlugin.class.getClassLoader());
                this.rendererModLoaded = true;
            } catch (ClassNotFoundException | LinkageError e) {
                this.rendererModLoaded = false;
            }
        }
        return this.rendererModLoaded;
    }

    private boolean isVanillaSectionRendererMixin(String mixinClassName) {
        return mixinClassName.endsWith("client.MixinLevelRenderer")
                || mixinClassName.endsWith("client.MixinSectionCompiler");
    }

    private boolean isSodiumWorldSpaceMixin(String mixinClassName) {
        return mixinClassName.endsWith("client.SodiumWorldSpaceRendererMixin");
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (isVanillaSectionRendererMixin(mixinClassName)) {
            // Sodium overwrites LevelRenderer.renderSectionLayer, so these can neither
            // apply nor have any effect there.
            return !isRendererModLoaded();
        }
        if (isSodiumWorldSpaceMixin(mixinClassName)) {
            // The world-space rendering port; only meaningful with Sodium.
            return isRendererModLoaded();
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
