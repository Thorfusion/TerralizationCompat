package com.thorfusion.terralizationcompat.mixin.client;

import com.thorfusion.terralizationcompat.client.WindowBranding;
import net.minecraft.client.Minecraft;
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
}
