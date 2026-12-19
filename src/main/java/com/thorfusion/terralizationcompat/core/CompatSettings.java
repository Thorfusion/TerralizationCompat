package com.thorfusion.terralizationcompat.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import net.minecraft.launchwrapper.Launch;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Shared by early and late mixin selection and Forge events. Read once per launch. */
public final class CompatSettings {
    private static final Logger LOG = LogManager.getLogger("TerralizationCompat");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean uncomplicationMachineRecipes = true;
    public boolean reliquaryDrainPreview = true;
    public boolean enderZooEnchanter = true;
    public boolean electricalAgeClimates = true;
    public boolean cropMetadata = true;
    public boolean strawberryDrop = false;
    public boolean forestrySlabs = true;
    public boolean woolSlabs = true;
    public boolean keepWrappedRecipes = true;
    public boolean woodenSticks = true;
    public boolean worldRenderScale = true;
    public boolean angelicaSlider = true;

    private CompatSettings() {}

    private static final class Holder {
        static final CompatSettings INSTANCE = load(
            Launch.minecraftHome == null ? Paths.get(".") : Launch.minecraftHome.toPath());
    }

    public static CompatSettings get() {
        return Holder.INSTANCE;
    }

    static CompatSettings load(Path game) {
        Path file = game.resolve("config/terralizationcompat-fixes.json");
        CompatSettings defaults = new CompatSettings();
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                Files.write(file, (GSON.toJson(defaults) + "\n").getBytes(StandardCharsets.UTF_8),
                        StandardOpenOption.CREATE_NEW);
                return defaults;
            }
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonObject values = new JsonParser().parse(reader).getAsJsonObject();
                // Gson would otherwise silently interpret a misspelled string as false.
                for (Map.Entry<String, JsonElement> entry : GSON.toJsonTree(defaults).getAsJsonObject().entrySet()) {
                    String key = entry.getKey();
                    JsonElement value = values.get(key);
                    if (value != null && !(value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean())) {
                        LOG.warn("Ignoring invalid boolean {} in {}", key, file);
                        values.remove(key);
                    }
                }
                return GSON.fromJson(values, CompatSettings.class);
            }
        } catch (IOException | RuntimeException e) {
            LOG.warn("Using default compatibility fixes. Cannot read " + file, e);
            return defaults;
        }
    }
}
