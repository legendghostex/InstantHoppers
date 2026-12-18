package com.instanthoppers.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.instanthoppers.InstantHoppers;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("instant_hoppers.json");

    private static volatile ModConfig config = new ModConfig();
    // Hot-path snapshot: -1 = leave vanilla value untouched, otherwise the max cooldown.
    private static volatile int cap = 0;

    private ConfigManager() {}

    public static ModConfig get() { return config; }

    /** Called from the mixin for every setTransferCooldown call. */
    public static int adjustCooldown(int original) {
        int c = cap;
        if (c < 0 || original <= 0) return original;
        return Math.min(original, c);
    }

    public static void load() {
        ModConfig loaded = null;
        boolean rewrite = false;
        if (Files.exists(FILE)) {
            try {
                loaded = GSON.fromJson(Files.readString(FILE), ModConfig.class);
            } catch (Exception e) { // corrupted JSON, bad enum value, IO error
                InstantHoppers.LOGGER.warn("Config unreadable, using defaults: {}", e.toString());
                rewrite = true;
            }
        } else {
            rewrite = true;
        }
        if (loaded == null) { loaded = new ModConfig(); rewrite = true; }
        if (loaded.mode == null) { loaded.mode = ModConfig.Mode.INSTANT; rewrite = true; }
        int clamped = Math.max(0, Math.min(8, loaded.transferCooldown));
        if (clamped != loaded.transferCooldown) { loaded.transferCooldown = clamped; rewrite = true; }
        config = loaded;
        apply();
        if (rewrite) save();
    }

    public static void apply() {
        ModConfig c = config;
        cap = switch (c.mode) {
            case INSTANT -> 0;
            case FAST -> c.transferCooldown;
            case VANILLA -> -1;
        };
        if (c.debugMode) {
            InstantHoppers.LOGGER.info("Mode={} cooldown cap={}", c.mode, cap);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(config));
        } catch (IOException e) {
            InstantHoppers.LOGGER.error("Cannot save config", e);
        }
    }
}
