package com.thorfusion.terralizationcompat.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import javax.imageio.ImageIO;
import org.lwjgl.opengl.Display;

import static com.thorfusion.terralizationcompat.client.ClientSettings.LOG;

public final class WindowBranding {
    private WindowBranding() {}

    public static void apply(Path game) {
        game = game.toAbsolutePath().normalize();
        ClientSettings config = ClientSettings.load(game);
        Path assets = ClientSettings.technicAssets(game);
        String title = title(config.title, assets);
        if (title != null && !title.isEmpty()) {
            Display.setTitle(title);
            LOG.info("Set client window title to {}", title);
        }

        // Never call the SDL icon setter on an already-created window from the client thread.
        if (config.icon == null || !config.icon.enabled || Display.isCreated()
                || System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("mac")) return;
        try {
            BufferedImage image = icon(config.icon, game.resolve("config"), assets);
            if (image == null) return;
            Display.setIcon(new ByteBuffer[] {rgba(image, 16), rgba(image, 32), rgba(image, 128)});
            LOG.info("Supplied window icons before display creation");
        } catch (IOException | RuntimeException e) {
            LOG.warn("Keeping the default window icon", e);
        }
    }

    static String title(ClientSettings.Title title, Path assets) {
        if (title == null || !title.enabled) return null;
        if (title.useTechnicDisplayName && assets != null && Files.isRegularFile(assets.resolve("cache.json"))) {
            try (Reader reader = Files.newBufferedReader(assets.resolve("cache.json"), StandardCharsets.UTF_8)) {
                JsonObject cache = new JsonParser().parse(reader).getAsJsonObject();
                if (cache.has("displayName")) {
                    String value = cache.get("displayName").getAsString().trim();
                    if (!value.isEmpty()) return value;
                }
            } catch (IOException | RuntimeException e) {
                LOG.warn("Cannot read Technic display name. Using configured title", e);
            }
        }
        return title.text == null ? null : title.text.trim();
    }

    static BufferedImage icon(ClientSettings.Icon icon, Path config, Path assets) throws IOException {
        if (icon.file != null && !icon.file.trim().isEmpty()) {
            Path file = config.resolve(icon.file.trim()).normalize();
            if (!file.startsWith(config)) throw new IOException("Icon must be inside the config directory");
            BufferedImage custom = readIcon(file);
            if (custom != null) return custom;
        }
        if (icon.useTechnicIcon && assets != null && Files.isRegularFile(assets.resolve("icon.png"))) {
            return readIcon(assets.resolve("icon.png"));
        }
        return null;
    }

    private static BufferedImage readIcon(Path file) {
        try (InputStream input = Files.newInputStream(file)) {
            BufferedImage image = ImageIO.read(input);
            if (image != null) return image;
            LOG.warn("Unreadable icon at {}", file);
        } catch (IOException | RuntimeException e) {
            LOG.warn("Cannot load icon " + file, e);
        }
        return null;
    }

    static ByteBuffer rgba(BufferedImage source, int size) {
        BufferedImage square = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        double scale = (double) size / Math.max(source.getWidth(), source.getHeight());
        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
        Graphics2D g = square.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(source, (size - width) / 2, (size - height) / 2, width, height, null);
        } finally {
            g.dispose();
        }
        ByteBuffer out = ByteBuffer.allocateDirect(size * size * 4);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int argb = square.getRGB(x, y);
                out.putInt((argb << 8) | (argb >>> 24));
            }
        }
        out.flip();
        return out;
    }
}
