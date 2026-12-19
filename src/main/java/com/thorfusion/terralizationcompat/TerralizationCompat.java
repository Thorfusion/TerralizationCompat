package com.thorfusion.terralizationcompat;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import com.thorfusion.terralizationcompat.client.RenderScaleCommand;
import com.thorfusion.terralizationcompat.client.ServerEntries;
import com.thorfusion.terralizationcompat.client.WorldPreviews;
import com.thorfusion.terralizationcompat.core.CompatSettings;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Select fixes only after Forge has discovered the target mods. */
@LateMixin
@Mod(modid = "terralizationcompat", name = "TerralizationCompat", version = "GRADLE_MODVERSION",
     acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*",
     dependencies = "required-after:gtnhmixins")
public final class TerralizationCompat implements ILateMixinLoader {
    // Both sides need identical crafting grids. Run after the mods register their own recipes.
    @Mod.EventHandler
    @SuppressWarnings("unchecked")
    public void complete(FMLLoadCompleteEvent event) {
        CompatSettings fixes = CompatSettings.get();
        List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
        int furniture = fixes.forestrySlabs ? SlabRecipes.fixForestry(recipes) : 0;
        boolean wool = fixes.woolSlabs && SlabRecipes.fixWool(recipes);
        FMLLog.info("[TerralizationCompat] Fixed %d Forestry furniture recipes. Wool fallback removed=%s", furniture, wool);
        int copies = fixes.keepWrappedRecipes ? OwnerRecipes.apply(recipes) : 0;
        int sticks = fixes.woodenSticks ? StickRecipes.apply(recipes) : 0;
        FMLLog.info("[TerralizationCompat] Removed %d hidden recipe copies and updated %d wooden stick recipes.", copies, sticks);
    }

    // Forge strips this handler on dedicated servers, before loading any client classes.
    @SideOnly(Side.CLIENT)
    @Mod.EventHandler
    public void initClient(FMLInitializationEvent event) {
        if (event.getSide().isClient()) {
            ServerEntries.install();
            if (CompatSettings.get().worldPreviews) MinecraftForge.EVENT_BUS.register(new WorldPreviews());
            if (CompatSettings.get().worldRenderScale) RenderScaleCommand.install();
        }
    }

    @Override
    public String getMixinConfig() {
        return "mixins.terralizationcompat.late.json";
    }

    // Recipe conversion also runs during dedicated server post-initialization.
    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        CompatSettings fixes = CompatSettings.get();
        List<String> mixins = new ArrayList<>();
        if (fixes.uncomplicationMachineRecipes && loadedMods.contains("Uncomplication") && loadedMods.contains("IC2")) {
            mixins.add("uncomplication.RecipeUtilMixin");
        }
        if (fixes.reliquaryDrainPreview && loadedMods.contains("xreliquary")) {
            mixins.add("reliquary.AlkahestryDrainMixin");
        }
        if (fixes.enderZooEnchanter && loadedMods.contains("EnderIO") && loadedMods.contains("EnderZoo")) {
            mixins.add("enderio.EnchanterInvoker");
            mixins.add("enderio.EnchanterTimingMixin");
        }
        if (fixes.electricalAgeClimates && loadedMods.contains("Eln")) {
            mixins.add("eln.BiomeClimateMixin");
        }
        if (loadedMods.contains("ExtrabiomesXL")) {
            if (fixes.cropMetadata) mixins.add("extrabiomes.CropMetadataMixin");
            if (fixes.strawberryDrop && loadedMods.contains("unchangedworld")) {
                mixins.add("extrabiomes.StrawberryDropMixin");
            }
        }
        if (fixes.worldRenderScale && fixes.angelicaSlider && loadedMods.contains("angelica")
                && FMLLaunchHandler.side().isClient()) {
            mixins.add("angelica.AngelicaVideoSettingsMixin");
        }
        return mixins;
    }
}
