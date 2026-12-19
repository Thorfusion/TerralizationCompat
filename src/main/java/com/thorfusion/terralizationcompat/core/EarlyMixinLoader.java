package com.thorfusion.terralizationcompat.core;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Select vanilla targets before Forge discovers normal mods. */
@IFMLLoadingPlugin.MCVersion("1.7.10")
@IFMLLoadingPlugin.TransformerExclusions("com.thorfusion.terralizationcompat.core.")
public final class EarlyMixinLoader implements IFMLLoadingPlugin, IEarlyMixinLoader {
    @Override public String getMixinConfig() { return "mixins.terralizationcompat.early.json"; }

    @Override
    public List<String> getMixins(Set<String> loadedCoreMods) {
        CompatSettings fixes = CompatSettings.get();
        List<String> mixins = new ArrayList<>();
        if (fixes.aquaticSpawnRange) mixins.add("world.AquaticSpawnMixin");
        if (FMLLaunchHandler.side().isClient()) {
            mixins.add("client.MinecraftWindowMixin");
            if (fixes.worldPreviews) mixins.add("client.WorldListMixin");
            if (fixes.worldRenderScale) {
                mixins.add("client.MinecraftFramebufferMixin");
                mixins.add("client.WorldRenderMixin");
            }
        }
        return mixins;
    }

    @Override public String[] getASMTransformerClass() { return new String[0]; }
    @Override public String getModContainerClass() { return null; }
    @Override public String getSetupClass() { return null; }
    @Override public String getAccessTransformerClass() { return null; }
    @Override public void injectData(Map<String, Object> data) {}
}
