package com.thorfusion.terralizationcompat.client;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

final class ClientSettings {
    static final Logger LOG = LogManager.getLogger("TerralizationCompat");
    static final String ASSETS = "/assets/terralizationcompat/";

    String renderScale = "100%";
    Title title;
    Icon icon;
    Servers servers;

    static final class Title {
        boolean enabled;
        boolean useTechnicDisplayName;
        String text;
    }

    static final class Icon {
        boolean enabled;
        String file;
        boolean useTechnicIcon;
    }

    static final class Servers {
        boolean enabled;
        Entry[] entries;
    }

    static final class Entry {
        String name;
        String address;
    }

    static ClientSettings load(Path game) {
        Path file = game.resolve("config/terralizationcompat.json");
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                try (InputStream defaults = ClientSettings.class.getResourceAsStream(ASSETS + "defaults.json")) {
                    if (defaults == null) throw new IOException("Missing default settings");
                    Files.copy(defaults, file);
                }
            }
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                ClientSettings settings = new Gson().fromJson(reader, ClientSettings.class);
                if (settings == null) throw new IOException("Empty settings");
                return settings;
            }
        } catch (IOException | RuntimeException e) {
            LOG.warn("Skipping client customizations. Cannot read " + file, e);
            return new ClientSettings();
        }
    }

    static Path technicAssets(Path game) {
        Path dir = game.toAbsolutePath().normalize();
        if (dir.getParent() == null || dir.getParent().getParent() == null) return null;
        return dir.getParent().getParent().resolve("assets/packs").resolve(dir.getFileName());
    }
}
