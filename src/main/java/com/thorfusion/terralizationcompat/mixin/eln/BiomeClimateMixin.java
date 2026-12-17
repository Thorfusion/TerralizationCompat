package com.thorfusion.terralizationcompat.mixin.eln;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.thorfusion.terralizationcompat.BiomeClimates;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "mods.eln.environment.BiomeClimateService", remap = false)
public abstract class BiomeClimateMixin {
    // Both the startup audit and the climate simulation use this ordered lookup.
    // Let every native candidate win, even if a future ELN adds a better match.
    @ModifyReturnValue(method = "biomeNameCandidates(Ljava/lang/String;)Ljava/util/List;",
        at = @At("RETURN"), remap = false, require = 1)
    private List<String> terralizationcompat$climateFallback(List<String> candidates, String biome) {
        String profile = BiomeClimates.fallbackFor(biome);
        if (profile == null || candidates.contains(profile)) {
            return candidates;
        }
        List<String> result = new ArrayList<>(candidates);
        result.add(profile);
        return result;
    }
}
