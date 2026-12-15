package com.thorfusion.terralizationcompat.client;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import static com.thorfusion.terralizationcompat.client.ClientSettings.LOG;

/** Scale each axis of the world pass. Keep fractions exact when the window changes size. */
final class RenderScale {
    private static Path file;
    private static double factor = 1.0;

    private RenderScale() {}

    static void initialize(Path game) {
        file = game.resolve("config/terralizationcompat.json");
        String value = ClientSettings.load(game).renderScale;
        try {
            factor = parse(value);
        } catch (IllegalArgumentException e) {
            factor = 1.0;
            LOG.warn("Invalid renderScale '{}'. Using native resolution.", value);
        }
    }

    static double parse(String value) {
        String text = value == null ? "" : value.trim();
        double scale;
        if (text.matches("[0-9]+/[0-9]+")) {
            int split = text.indexOf('/');
            scale = Double.parseDouble(text.substring(0, split)) / Double.parseDouble(text.substring(split + 1));
        } else if (text.matches("[0-9]+(\\.[0-9]+)?%?")) {
            boolean percent = text.endsWith("%");
            scale = Double.parseDouble(percent ? text.substring(0, text.length() - 1) : text);
            if (percent || scale > 1) scale /= 100.0;
        } else {
            throw new IllegalArgumentException("Expected a percentage or fraction");
        }
        if (!(scale >= 0.25 && scale <= 1.0)) throw new IllegalArgumentException("Expected 25% to 100%");
        return scale;
    }

    static int percent() {
        return (int) Math.round(factor * 100);
    }

    static int pixels(int nativeSize) {
        return Math.max(1, (int) Math.round(nativeSize * factor));
    }

    static boolean nativeSize() {
        return factor == 1.0;
    }

    static boolean save(String value) {
        double next = parse(value);
        // Re-read the current JSON so changes to unrelated keys are preserved.
        try {
            JsonObject json;
            try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                json = new JsonParser().parse(in).getAsJsonObject();
            }
            json.addProperty("renderScale", value);
            String contents = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json) + "\n";
            Path tmp = Files.createTempFile(file.getParent(), "terralizationcompat-", ".tmp");
            try {
                Files.write(tmp, contents.getBytes(StandardCharsets.UTF_8));
                try {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(tmp);
            }
            factor = next;
            return true;
        } catch (IOException | RuntimeException e) {
            LOG.warn("Could not save world render scale. Keeping the previous setting.", e);
            return false;
        }
    }
}
