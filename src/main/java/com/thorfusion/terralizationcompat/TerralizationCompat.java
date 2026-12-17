package com.thorfusion.terralizationcompat;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import com.thorfusion.terralizationcompat.client.RenderScaleCommand;
import com.thorfusion.terralizationcompat.client.ServerEntries;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Select fixes only after Forge has discovered the target mods. */
@LateMixin
@Mod(modid = "terralizationcompat", name = "TerralizationCompat", version = "GRADLE_MODVERSION",
     acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*",
     dependencies = "required-after:gtnhmixins")
public final class TerralizationCompat implements ILateMixinLoader {
    // Forge strips this handler on dedicated servers, before loading any client classes.
    @SideOnly(Side.CLIENT)
    @Mod.EventHandler
    public void initClient(FMLInitializationEvent event) {
        if (event.getSide().isClient()) {
            ServerEntries.install();
            RenderScaleCommand.install();
        }
    }

    @Override
    public String getMixinConfig() {
        return "mixins.terralizationcompat.late.json";
    }

    // Recipe conversion also runs during dedicated server post-initialization.
    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        List<String> mixins = new ArrayList<>();
        if (loadedMods.contains("Uncomplication") && loadedMods.contains("IC2")) {
            mixins.add("uncomplication.RecipeUtilMixin");
        }
        if (loadedMods.contains("xreliquary")) {
            mixins.add("reliquary.AlkahestryDrainMixin");
        }
        if (loadedMods.contains("EnderIO") && loadedMods.contains("EnderZoo")) {
            mixins.add("enderio.EnchanterInvoker");
            mixins.add("enderio.EnchanterTimingMixin");
        }
        if (loadedMods.contains("Eln")) {
            mixins.add("eln.BiomeClimateMixin");
        }
        if (loadedMods.contains("ExtrabiomesXL")) {
            mixins.add("extrabiomes.CropMetadataMixin");
            if (loadedMods.contains("unchangedworld")) {
                mixins.add("extrabiomes.StrawberryDropMixin");
            }
        }
        if (loadedMods.contains("angelica") && FMLLaunchHandler.side().isClient()) {
            mixins.add("angelica.AngelicaVideoSettingsMixin");
        }
        return mixins;
    }
}
