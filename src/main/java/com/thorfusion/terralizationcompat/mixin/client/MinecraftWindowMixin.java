package com.thorfusion.terralizationcompat.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.thorfusion.terralizationcompat.client.WindowBranding;
import com.thorfusion.terralizationcompat.client.WorldRendererScale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, remap = false)
public abstract class MinecraftWindowMixin {
    // After vanilla selects its icons, before Forge creates the native window.
    // Both LWJGL 2 and lwjgl3ify cache Display.setIcon buffers at this point.
    @Inject(
        method = {"startGame()V", "func_71384_a()V"},
        at = @At(value = "INVOKE", target = "Lnet/minecraftforge/client/ForgeHooksClient;createDisplay()V", remap = false),
        remap = false, require = 1, allow = 1
    )
    private void terralizationcompat$beforeDisplay(CallbackInfo callback) {
        WindowBranding.apply(((Minecraft) (Object) this).mcDataDir.toPath());
    }

    @ModifyReturnValue(method = {"getFramebuffer()Lnet/minecraft/client/shader/Framebuffer;",
        "func_147110_a()Lnet/minecraft/client/shader/Framebuffer;"}, at = @At("RETURN"), remap = false, require = 1)
    private Framebuffer terralizationcompat$worldTarget(Framebuffer original) {
        return WorldRendererScale.current(original);
    }

    @Inject(method = {"loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
        "func_71353_a(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
        "shutdownMinecraftApplet()V", "func_71405_e()V"}, at = @At("HEAD"), require = 1, expect = 2)
    private void terralizationcompat$releaseWorldTarget(CallbackInfo callback) {
        WorldRendererScale.release();
    }
}
