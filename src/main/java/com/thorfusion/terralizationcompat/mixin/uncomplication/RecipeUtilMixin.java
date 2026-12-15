package com.thorfusion.terralizationcompat.mixin.uncomplication;

import java.util.List;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "aroma1997.uncomplication.recipe.RecipeUtil", remap = false)
public abstract class RecipeUtilMixin {
    // b77 casts the result to ItemStack[]. Since Java 9 Arrays.asList().toArray()
    // returns Object[] even when the original array was an ItemStack[].
    @Redirect(
        method = "addMachineRecipe(Lic2/api/recipe/IMachineRecipeManager;)V",
        at = @At(value = "INVOKE", target = "Ljava/util/List;toArray()[Ljava/lang/Object;", remap = false),
        remap = false, require = 1, allow = 1
    )
    private static Object[] terralizationcompat$machineOutputs(List<?> items) {
        return items.toArray(new ItemStack[0]);
    }
}
