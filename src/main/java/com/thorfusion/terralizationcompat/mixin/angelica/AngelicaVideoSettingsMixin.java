package com.thorfusion.terralizationcompat.mixin.angelica;

import com.thorfusion.terralizationcompat.client.AngelicaOptions;
import me.jellysquid.mods.sodium.client.gui.options.OptionPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.gui.SodiumGameOptionPages", remap = false)
public abstract class AngelicaVideoSettingsMixin {
    @Inject(method = "general()Lme/jellysquid/mods/sodium/client/gui/options/OptionPage;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private static void terralizationcompat$general(CallbackInfoReturnable<OptionPage> result) {
        result.setReturnValue(AngelicaOptions.addRenderScale(result.getReturnValue()));
    }
}
