package com.thorfusion.terralizationcompat.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.thorfusion.terralizationcompat.client.WorldPreviews;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.gui.GuiSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.GuiSelectWorld$List", remap = false)
public abstract class WorldListMixin extends GuiSlot {
    private WorldListMixin() {
        super(null, 0, 0, 0, 0, 0);
    }

    @Override public int getListWidth() {
        return Math.min(300, width - 28);
    }

    @Override protected int getScrollBarX() {
        return width / 2 + getListWidth() / 2 + 4;
    }

    // Vanilla already resolved the correct folder, even for renamed and sorted saves.
    @ModifyExpressionValue(method = {"drawSlot", "func_148126_a"}, at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/storage/SaveFormatComparator;getFileName()Ljava/lang/String;"),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/storage/SaveFormatComparator;func_75786_a()Ljava/lang/String;")
    }, remap = false, require = 1, allow = 1)
    private String terralizationcompat$preview(String folder, int index, int x, int y) {
        WorldPreviews.draw(folder, x + 1, y);
        return folder;
    }

    @WrapOperation(method = {"drawSlot", "func_148126_a"}, at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiSelectWorld;drawString(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V"),
        @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiSelectWorld;func_73731_b(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V")
    }, remap = false, require = 3, allow = 3)
    private void terralizationcompat$details(GuiSelectWorld screen, FontRenderer font, String text,
            int x, int y, int color, Operation<Void> draw) {
        int space = getListWidth() - 42;
        if (font.getStringWidth(text) > space) {
            text = font.trimStringToWidth(text, space - font.getStringWidth("...")) + "...";
        }
        draw.call(screen, font, text, x + 34, y, color);
    }
}
