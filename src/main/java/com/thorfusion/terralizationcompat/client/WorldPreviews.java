package com.thorfusion.terralizationcompat.client;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import static com.thorfusion.terralizationcompat.client.ClientSettings.LOG;

/** Client-only. All capture, upload and texture disposal happens on the render thread. */
public final class WorldPreviews {
    private static final int INITIAL_DELAY_TICKS = 10 * 20;
    private static final int RETRY_DELAY_TICKS = 5 * 20;
    private static final ResourceLocation UNKNOWN = new ResourceLocation("textures/misc/unknown_pack.png");
    private static final Map<String, DynamicTexture> ICONS = new HashMap<>();
    private boolean done;
    private int attempts;
    private int nextAttempt = INITIAL_DELAY_TICKS;

    @SubscribeEvent
    public void onScreen(GuiOpenEvent event) {
        for (DynamicTexture texture : ICONS.values()) {
            if (texture != null) texture.deleteGlTexture();
        }
        ICONS.clear();
        if (event.gui instanceof GuiSelectWorld || !Minecraft.getMinecraft().isSingleplayer()) {
            done = false;
            attempts = 0;
            nextAttempt = INITIAL_DELAY_TICKS;
        }
    }

    // Forge fires this after the terrain, before the hand, HUD and menu overlays.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onWorldRendered(RenderWorldLastEvent event) {
        if (done) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (!mc.isSingleplayer() || mc.currentScreen != null || mc.thePlayer == null || mc.theWorld == null
                || mc.renderViewEntity != mc.thePlayer || mc.thePlayer.ticksExisted < nextAttempt
                || mc.theWorld.getChunkProvider().getLoadedChunkCount() < 9) return;

        done = true;
        try {
            String folder = mc.getIntegratedServer().getFolderName();
            Path file = WorldIcon.path(mc.mcDataDir.toPath(), folder);
            if (!Files.notExists(file, LinkOption.NOFOLLOW_LINKS)) return;
            BufferedImage image = capture();
            if (image != null) {
                WorldIcon.save(file, image);
            } else if (++attempts < 3) {
                nextAttempt = mc.thePlayer.ticksExisted + RETRY_DELAY_TICKS;
                done = false;
            }
        } catch (IOException | RuntimeException | LinkageError e) {
            LOG.warn("Could not save a world preview. Continuing without one.", e);
        }
    }

    private static BufferedImage capture() {
        // Read the active viewport so Angelica and reduced world resolution use the same crop.
        IntBuffer viewport = BufferUtils.createIntBuffer(16);
        GL11.glGetInteger(GL11.GL_VIEWPORT, viewport);
        int width = viewport.get(2), height = viewport.get(3);
        int side = Math.min(4096, Math.min(width, height)) & ~1;
        if (side < WorldIcon.SIZE || GL11.glGetInteger(GL11.GL_PACK_ROW_LENGTH) != 0
                || GL11.glGetInteger(GL11.GL_PACK_SKIP_PIXELS) != 0
                || GL11.glGetInteger(GL11.GL_PACK_SKIP_ROWS) != 0) return null;
        IntBuffer pixels = BufferUtils.createIntBuffer(side * side);
        GL11.glReadPixels(viewport.get(0) + (width - side) / 2, viewport.get(1) + (height - side) / 2,
                side, side, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixels);
        return WorldIcon.downsample(pixels, side);
    }

    public static void draw(String folder, int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!ICONS.containsKey(folder)) {
            DynamicTexture texture = null;
            try {
                BufferedImage image = WorldIcon.load(WorldIcon.path(mc.mcDataDir.toPath(), folder));
                if (image != null) texture = new DynamicTexture(image);
            } catch (IOException | RuntimeException e) {
                LOG.warn("Could not load preview for {}", folder, e);
            }
            ICONS.put(folder, texture);
        }
        DynamicTexture texture = ICONS.get(folder);
        if (texture == null) mc.getTextureManager().bindTexture(UNKNOWN);
        else GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture.getGlTextureId());
        GL11.glColor4f(1, 1, 1, 1);
        Gui.func_146110_a(x, y, 0, 0, 32, 32, 32, 32);
    }
}
