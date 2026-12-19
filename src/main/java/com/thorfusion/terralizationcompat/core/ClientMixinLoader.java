package com.thorfusion.terralizationcompat.core;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Minecraft creates its display before Forge discovers normal mods. */
@IFMLLoadingPlugin.MCVersion("1.7.10")
@IFMLLoadingPlugin.TransformerExclusions("com.thorfusion.terralizationcompat.core.")
public final class ClientMixinLoader implements IFMLLoadingPlugin, IEarlyMixinLoader {
    @Override public String getMixinConfig() { return "mixins.terralizationcompat.early.json"; }

    @Override
    public List<String> getMixins(Set<String> loadedCoreMods) {
        if (!FMLLaunchHandler.side().isClient()) return Collections.emptyList();
        return CompatSettings.get().worldRenderScale
            ? Arrays.asList("MinecraftWindowMixin", "MinecraftFramebufferMixin", "WorldRenderMixin")
            : Collections.singletonList("MinecraftWindowMixin");
    }

    @Override public String[] getASMTransformerClass() { return new String[0]; }
    @Override public String getModContainerClass() { return null; }
    @Override public String getSetupClass() { return null; }
    @Override public String getAccessTransformerClass() { return null; }
    @Override public void injectData(Map<String, Object> data) {}
}
