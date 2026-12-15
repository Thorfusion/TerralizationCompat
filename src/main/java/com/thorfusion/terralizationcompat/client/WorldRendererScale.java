package com.thorfusion.terralizationcompat.client;

import cpw.mods.fml.common.Loader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

import static com.thorfusion.terralizationcompat.client.ClientSettings.LOG;

/** The GUI and mouse always use the real display. Only renderWorld sees the smaller target. */
public final class WorldRendererScale {
    private static Framebuffer world;
    private static Framebuffer output;
    private static Thread renderingThread;
    private static boolean failed;
    private static int width, height;

    private WorldRendererScale() {}

    public static Framebuffer current(Framebuffer normal) {
        // Angelica's fixed-function pipeline rebinds the main target during renderWorld.
        return normal == output && renderingThread == Thread.currentThread() ? world : normal;
    }

    static String unavailable() {
        if (failed) return "render target unavailable, see log";
        if (!OpenGlHelper.isFramebufferEnabled()) return "framebuffers disabled";
        if (Loader.isModLoaded("purescale")) return "PureScale present";
        try {
            if (Loader.isModLoaded("angelica")) {
                String reason = AngelicaState.unavailable();
                if (reason != null) return reason;
            }
            if (!GLContext.getCapabilities().OpenGL30) return "requires OpenGL 3.0";
        } catch (RuntimeException | LinkageError e) {
            failed = true;
            LOG.warn("Could not check renderer compatibility. Keeping native resolution.", e);
            return "renderer unavailable, see log";
        }
        return null;
    }

    public static boolean begin() {
        if (renderingThread != null) return false;
        if (RenderScale.nativeSize() || failed) {
            if (world != null) {
                release();
                Minecraft.getMinecraft().getFramebuffer().bindFramebuffer(true);
            }
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        Framebuffer main = mc.getFramebuffer();
        width = mc.displayWidth;
        height = mc.displayHeight;
        if (main == null || main.framebufferObject <= 0 || width < 2 || height < 2
            || main.framebufferWidth != width || main.framebufferHeight != height) return false;
        int w = RenderScale.pixels(width);
        int h = RenderScale.pixels(height);
        try {
            if (unavailable() != null) return false;
            if (GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING) != main.framebufferObject) return false;
            if (world == null || world.framebufferWidth != w || world.framebufferHeight != h) {
                release();
                // Reuse Minecraft's depth/stencil setup and Angelica's framebuffer hooks.
                world = new Framebuffer(w, h, true);
                LOG.info("World render size {}x{} for {}x{} display", w, h, width, height);
            }
            world.bindFramebuffer(true);
        } catch (RuntimeException | LinkageError e) {
            failed = true;
            main.bindFramebuffer(true);
            LOG.warn("World scaling unavailable. Continuing at native resolution.", e);
            return false;
        }
        output = main;
        mc.displayWidth = w;
        mc.displayHeight = h;
        renderingThread = Thread.currentThread();
        return true;
    }

    public static void finish(boolean completed) {
        Minecraft mc = Minecraft.getMinecraft();
        renderingThread = null;
        mc.displayWidth = width;
        mc.displayHeight = height;
        Framebuffer main = output;
        output = null;
        try {
            if (completed) blit(world.framebufferObject, main.framebufferObject,
                world.framebufferWidth, world.framebufferHeight, width, height);
        } catch (RuntimeException | LinkageError e) {
            failed = true;
            LOG.warn("Could not upscale the world. Returning to native resolution.", e);
        } finally {
            main.bindFramebuffer(true);
        }
    }

    // Copy color only. Depth and stencil attachments can differ between renderers.
    public static void blit(int source, int target, int w, int h, int outWidth, int outHeight) {
        boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        if (scissor) GL11.glDisable(GL11.GL_SCISSOR_TEST);
        try {
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, source);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, target);
            GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, outWidth, outHeight, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR);
        } finally {
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, target);
            if (scissor) GL11.glEnable(GL11.GL_SCISSOR_TEST);
        }
    }

    public static void release() {
        if (world != null && renderingThread == null) {
            world.deleteFramebuffer();
            world = null;
        }
    }
}
