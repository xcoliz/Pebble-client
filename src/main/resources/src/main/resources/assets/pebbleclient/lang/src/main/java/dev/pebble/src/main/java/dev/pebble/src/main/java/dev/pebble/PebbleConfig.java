package dev.pebble;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PebbleConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pebbleclient.json");

    public static final String[] COLOR_NAMES = {"Ice Blue", "Bubblegum", "Lime", "Sunset", "Grape", "Rainbow"};
    public static final int[] COLORS = {0x6FD8FF, 0xFF7FB8, 0x8CFF5A, 0xFF9A3C, 0xA070FF, 0xFFFFFF};
    public static final String[] STYLE_NAMES = {"Ball", "Sparkle"};

    public boolean orbsEnabled = true;
    public int orbCount = 3;        // 1..8
    public double radius = 1.1;     // blocks
    public double speed = 1.0;      // orbit speed multiplier
    public int colorIndex = 0;
    public int styleIndex = 0;

    private static PebbleConfig instance = new PebbleConfig();

    public static PebbleConfig get() {
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                PebbleConfig loaded = GSON.fromJson(Files.readString(FILE), PebbleConfig.class);
                if (loaded != null) instance = loaded;
            }
        } catch (Exception e) {
            System.err.println("[PebbleClient] Could not read config, using defaults: " + e);
        }
        instance.clamp();
        save();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[PebbleClient] Could not save config: " + e);
        }
    }

    public void clamp() {
        orbCount = Math.max(1, Math.min(8, orbCount));
        radius = Math.max(0.5, Math.min(3.0, radius));
        speed = Math.max(0.2, Math.min(4.0, speed));
        colorIndex = Math.floorMod(colorIndex, COLORS.length);
        styleIndex = Math.floorMod(styleIndex, STYLE_NAMES.length);
    }
}
