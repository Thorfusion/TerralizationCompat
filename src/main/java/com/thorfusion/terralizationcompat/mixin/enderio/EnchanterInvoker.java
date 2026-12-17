package com.thorfusion.terralizationcompat.mixin.enderio;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "crazypants.enderio.machine.enchanter.EnchanterRecipeManager", remap = false)
public interface EnchanterInvoker {
    @Invoker(value = "loadRecipesFromConfig", remap = false)
    void terralizationcompat$loadEnchanterRecipes();
}
