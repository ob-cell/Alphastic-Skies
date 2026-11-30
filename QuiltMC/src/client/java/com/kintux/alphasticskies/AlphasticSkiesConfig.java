package com.kintux.alphasticskies.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;


public class AlphasticSkiesConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("alphastic-skies-config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("alphastic-skies.json");

    public static AlphasticSkiesConfig INSTANCE = load();

    // sky
    public float daySaturationBoost = 1.9f;
    public float dayBrightnessScale = 0.72f;

    // stars
    public int starCount = 6000; 
    public float starBrightnessBoost = 1.8f;

    // fog (during rain)
    public float rainExtraFogStartReduction = 55.0f;
    public float rainExtraFogEndReduction = 90.0f;
    public float rainDesaturationStrength = 0.35f;
    public float rainTintStrength = 0.30f;

    // cinematic grade settings (vignette saturation contrast)
    public boolean cinematicGradeEnabled = true;
    public float vignetteStrength = 0.35f;
    public float saturation = 1.15f;
    public float contrast = 1.08f;

    public static AlphasticSkiesConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                AlphasticSkiesConfig loaded = GSON.fromJson(reader, AlphasticSkiesConfig.class);
                if (loaded != null) {
                    return loaded;
                }
            } catch (IOException e) {
                LOGGER.error("Failed to load alphastic-skies.json, using defaults", e);
            }
        }

        AlphasticSkiesConfig defaults = new AlphasticSkiesConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to save alphastic-skies.json", e);
        }
    }
}