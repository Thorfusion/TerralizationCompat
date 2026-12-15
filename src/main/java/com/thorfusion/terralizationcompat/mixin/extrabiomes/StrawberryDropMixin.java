package com.thorfusion.terralizationcompat.mixin.extrabiomes;

import net.minecraft.block.BlockFlower;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "extrabiomes.blocks.BlockCropRegrow", remap = false)
public abstract class StrawberryDropMixin extends BlockFlower {
    protected StrawberryDropMixin() {
        super(0);
    }

    // Unchanged World's legacy drop path bypasses getDrops and inherits BlockFlower's
    // damageDropped, which copies the growth stage. Both strawberries and seeds use 0.
    @Override
    public int damageDropped(int growthStage) {
        return 0;
    }
}
