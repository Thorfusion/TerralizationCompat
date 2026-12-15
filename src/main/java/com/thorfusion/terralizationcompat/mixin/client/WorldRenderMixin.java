package com.thorfusion.terralizationcompat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.thorfusion.terralizationcompat.client.WorldRendererScale;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = EntityRenderer.class, remap = false)
public abstract class WorldRenderMixin {
    // Both framerate-limit branches, outside Angelica's renderWorld hooks and before the HUD.
    @WrapOperation(method = {"updateCameraAndRender(F)V", "func_78480_b(F)V"}, at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/EntityRenderer;renderWorld(FJ)V"),
        @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/EntityRenderer;func_78471_a(FJ)V")
    }, remap = false, require = 1, expect = 2)
    private void terralizationcompat$renderWorld(EntityRenderer renderer, float ticks, long deadline, Operation<Void> render) {
        boolean scaled = WorldRendererScale.begin();
        boolean completed = false;
        try {
            render.call(renderer, ticks, deadline);
            completed = true;
        } finally {
            if (scaled) WorldRendererScale.finish(completed);
        }
    }
}
