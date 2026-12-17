package com.thorfusion.terralizationcompat.mixin.enderio;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.LoaderState;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "crazypants.enderio.EnderIO", remap = false)
public abstract class EnchanterTimingMixin {
    @Unique
    private EnchanterInvoker terralizationcompat$pendingEnchanter;

    // Ender Zoo registers its enchantments during postInit. Reordering the mods
    // would also change which automatic enchantment IDs they receive.
    @Redirect(method = "postInit(Lcpw/mods/fml/common/event/FMLPostInitializationEvent;)V",
        at = @At(value = "INVOKE", target = "Lcrazypants/enderio/machine/enchanter/EnchanterRecipeManager;loadRecipesFromConfig()V",
            remap = false), remap = false, require = 1, allow = 1)
    private void terralizationcompat$waitForEnderZoo(@Coerce Object manager) {
        EnchanterInvoker enchanter = (EnchanterInvoker) manager;
        Loader loader = Loader.instance();
        ModContainer zoo = loader.getIndexedModList().get("EnderZoo");
        if (zoo != null && loader.getModState(zoo) == LoaderState.ModState.INITIALIZED) {
            terralizationcompat$pendingEnchanter = enchanter;
        } else {
            enchanter.terralizationcompat$loadEnchanterRecipes();
        }
    }

    // Load core and user XML exactly once, before Ender IO handles runtime IMC.
    @Inject(method = "loadComplete(Lcpw/mods/fml/common/event/FMLLoadCompleteEvent;)V",
        at = @At("HEAD"), remap = false, require = 1, allow = 1)
    private void terralizationcompat$finishEnchanter(FMLLoadCompleteEvent event, CallbackInfo ci) {
        EnchanterInvoker enchanter = terralizationcompat$pendingEnchanter;
        if (enchanter != null) {
            terralizationcompat$pendingEnchanter = null;
            enchanter.terralizationcompat$loadEnchanterRecipes();
        }
    }
}
