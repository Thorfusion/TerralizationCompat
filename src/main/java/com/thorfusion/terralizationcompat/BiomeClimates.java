package com.thorfusion.terralizationcompat;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Exact biome names from Terralization mapped to existing Electrical Age profiles. */
public final class BiomeClimates {
    private static final Map<String, String> FALLBACKS = new HashMap<>();

    static {
        use("Desert M", "DesertHills", "Wasteland", "Mountainous Desert",
            "Kepler22b Waste Lands", "Kepler22b Red Desert");
        use("Cold Taiga M", "Cold Taiga Hills", "Snow Forest", "Mountain Taiga");
        use("Mega Taiga Hills", "Mega Taiga");
        use("Mesa (Bryce)", "Mesa", "Red Rock Mountains");
        use("Forest", "WitchwoodForest", "Woodlands", "Forested Island", "Autumn Woods",
            "Kepler22b Yellow Maple Forest", "Kepler22b Purple Maple Forest",
            "Kepler22b Red Maple Forest", "Kepler22b Blue Maple Forest");
        use("ForestHills", "Forested Hills");
        use("Jungle", "BambooForest");
        use("Plains", "Mining Biome", "MooMooFarm", "Shrubland", "Meadow",
            "Kepler22b Plains", "Kepler22b Iron Plains", "Kepler22b Gold Plains",
            "Kepler22b Emerald Plains", "Kepler22b Diamond Plains", "Kepler22b Coal Plains");
        use("Ice Plains", "Tundra", "Ice Wasteland");
        use("Ice Mountains", "Glacier", "Alpine");
        use("Taiga", "Pine Forest");
        use("High Hills", "Green Hills");

        // Dry profiles for the Nether and extraterrestrial environments.
        // These approximate gameplay conditions using ELN's own temperature ranges.
        use("Hell", "Abyssal Shadowland", "Basalt Deltas", "Crimson Forest", "Crystalline Crag",
            "Foxfire Swamp", "Ruptured Chasm", "Soul Sand Valley", "Warped Forest",
            "Burning Desert", "Tainted Shroom Cave", "venus", "mercury", "JupiterMagma",
            "ioBurningPlains", "io", "ioAshLands");
        use("Sky", "callisto", "Space", "moon", "marsFlat", "asteroids", "UranusSnowLands",
            "UranusFrozenSea", "Uranus", "tritonIceSea", "tritonIceLands", "triton", "titania",
            "titanMethaneSea", "titanMethaneHills", "titan", "saturnNuclearLand",
            "SaturnHydrocarbonSea", "Saturn", "rhea", "pluto", "phobos", "oberonValleys",
            "oberonLargeMountain", "oberon", "NeptuneRadioActiveWaterSea", "Neptune",
            "JupiterSands", "Jupiter", "iapetus", "ganymede", "europa", "eris", "deimos", "ceres");
    }

    private BiomeClimates() {}

    private static void use(String profile, String... biomes) {
        String key = profile.toLowerCase(Locale.ROOT);
        for (String biome : biomes) {
            FALLBACKS.put(biome.toLowerCase(Locale.ROOT), key);
        }
    }

    public static String fallbackFor(String biome) {
        return biome == null ? null : FALLBACKS.get(biome.trim().toLowerCase(Locale.ROOT));
    }
}
