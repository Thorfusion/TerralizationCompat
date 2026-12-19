package com.thorfusion.terralizationcompat.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;

/** The same 64-pixel icon.png format used by newer Minecraft saves. */
final class WorldIcon {
    static final int SIZE = 64;

    private WorldIcon() {}

    static Path path(Path game, String folder) throws IOException {
        Path saves = game.toAbsolutePath().normalize().resolve("saves");
        Path dir = saves.resolve(folder).normalize();
        if (!saves.equals(dir.getParent()) || !Files.isDirectory(dir, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Expected a local save directory");
        }
        return dir.resolve("icon.png");
    }

    static BufferedImage load(Path icon) throws IOException {
        if (!Files.isRegularFile(icon, LinkOption.NOFOLLOW_LINKS) || Files.size(icon) > 1024 * 1024) return null;
        // Check dimensions before allocating pixels for a downloaded world's image.
        ImageReader reader = ImageIO.getImageReadersByFormatName("png").next();
        try (InputStream file = Files.newInputStream(icon);
             MemoryCacheImageInputStream input = new MemoryCacheImageInputStream(file)) {
            reader.setInput(input);
            if (reader.getWidth(0) != SIZE || reader.getHeight(0) != SIZE) return null;
            return reader.read(0);
        } finally {
            reader.dispose();
        }
    }

    static void save(Path icon, BufferedImage image) throws IOException {
        if (Files.exists(icon, LinkOption.NOFOLLOW_LINKS)) return;
        Path temp = Files.createTempFile(icon.getParent(), ".world-icon-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) {
                if (!ImageIO.write(image, "png", out)) throw new IOException("PNG writer unavailable");
            }
            Files.move(temp, icon);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    // Average the full square into 64x64 pixels. OpenGL starts at the bottom left.
    static BufferedImage downsample(IntBuffer pixels, int side) {
        BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        int minR = 255, minG = 255, minB = 255;
        int maxR = 0, maxG = 0, maxB = 0;
        for (int y = 0; y < SIZE; y++) {
            int y0 = y * side / SIZE, y1 = (y + 1) * side / SIZE;
            for (int x = 0; x < SIZE; x++) {
                int x0 = x * side / SIZE, x1 = (x + 1) * side / SIZE;
                int r = 0, g = 0, b = 0;
                for (int row = y0; row < y1; row++) {
                    for (int i = row * side + x0, end = row * side + x1; i < end; i++) {
                        int color = pixels.get(i);
                        r += (color >>> 16) & 255;
                        g += (color >>> 8) & 255;
                        b += color & 255;
                    }
                }
                int count = (y1 - y0) * (x1 - x0);
                r /= count;
                g /= count;
                b /= count;
                minR = Math.min(minR, r);
                minG = Math.min(minG, g);
                minB = Math.min(minB, b);
                maxR = Math.max(maxR, r);
                maxG = Math.max(maxG, g);
                maxB = Math.max(maxB, b);
                image.setRGB(x, SIZE - 1 - y, (r << 16) | (g << 8) | b);
            }
        }
        // Give loading fog and black frames another chance once terrain is visible.
        return maxR - minR < 8 && maxG - minG < 8 && maxB - minB < 8 ? null : image;
    }
}
