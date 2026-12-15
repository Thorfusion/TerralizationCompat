package com.thorfusion.terralizationcompat.client;

import com.google.common.collect.ImmutableList;
import me.jellysquid.mods.sodium.client.gui.options.OptionGroup;
import me.jellysquid.mods.sodium.client.gui.options.OptionImpl;
import me.jellysquid.mods.sodium.client.gui.options.OptionPage;
import me.jellysquid.mods.sodium.client.gui.options.control.SliderControl;
import me.jellysquid.mods.sodium.client.gui.options.storage.OptionStorage;

/** Only resolved when Angelica builds its General page. */
public final class AngelicaOptions implements OptionStorage<AngelicaOptions> {
    private int percentage = RenderScale.percent();

    @Override public AngelicaOptions getData() { return this; }

    @Override public void save() {
        if (!RenderScale.save(percentage + "%")) percentage = RenderScale.percent();
    }

    public static OptionPage addRenderScale(OptionPage page) {
        OptionImpl<AngelicaOptions, Integer> slider = OptionImpl.createBuilder(Integer.class, new AngelicaOptions())
            .setName("World Render Scale")
            .setTooltip("Scale the 3D world in fullscreen and windowed mode. 50% renders 4K at 1080p. " +
                "Menus and text stay sharp. Use 100% for native resolution. Shader packs use native resolution.")
            .setBinding((options, value) -> options.percentage = value, options -> options.percentage)
            .setControl(option -> new SliderControl(option, 25, 100, 1, value -> value + "%"))
            .build();
        OptionGroup scale = OptionGroup.createBuilder().add(slider).build();
        return new OptionPage(page.getName(), ImmutableList.<OptionGroup>builder()
            .addAll(page.getGroups()).add(scale).build());
    }
}
