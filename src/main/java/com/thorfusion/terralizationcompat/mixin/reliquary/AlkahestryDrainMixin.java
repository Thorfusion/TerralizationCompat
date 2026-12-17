package com.thorfusion.terralizationcompat.mixin.reliquary;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "xreliquary.items.alkahestry.AlkahestryDrainRecipe", remap = false)
public abstract class AlkahestryDrainMixin {
    // Reliquary 1.2.1.483 leaves returnedItem unset. Only repair the static preview.
    // getCraftingResult still determines the actual amount from the tome's charge.
    @ModifyReturnValue(method = {"getRecipeOutput()Lnet/minecraft/item/ItemStack;",
        "func_77571_b()Lnet/minecraft/item/ItemStack;"}, at = @At("RETURN"),
        remap = false, require = 1, allow = 1)
    private ItemStack terralizationcompat$drainPreview(ItemStack preview) {
        return preview == null || preview.getItem() == null ? new ItemStack(Items.redstone) : preview;
    }
}
