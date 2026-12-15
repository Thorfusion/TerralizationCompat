package com.thorfusion.terralizationcompat.mixin.extrabiomes;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = {"extrabiomes.items.ItemCustomCrop", "extrabiomes.items.ItemCustomSeed"}, remap = false)
public abstract class CropMetadataMixin {
    @Shadow(aliases = {"NUM_CROPS", "NUM_SEEDS"}, remap = false)
    @Final
    private int variantCount;

    // ExtrabiomesXL 3.16.10 clamps to the array length, which is one past the last index.
    // Old drops can still carry a plant's growth stage when loaded from disk.
    @ModifyReturnValue(method = {"getMetadata(I)I", "func_77647_b(I)I"}, at = @At("RETURN"),
        remap = false, require = 1, allow = 1)
    private int terralizationcompat$cropMetadata(int metadata) {
        return Math.min(metadata, variantCount - 1);
    }
}
