package org.devineru.kmhhud.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class KmhHudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("kmhhud.json");

    public boolean enabled = true;
    public HudPosition position = HudPosition.CENTER;
    public boolean dynamicBarColor = true;
    public int solidBarColor = 0xFF00E5FF;

    public static KmhHudConfig load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                String json = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
                KmhHudConfig loaded = GSON.fromJson(json, KmhHudConfig.class);
                if (loaded != null) {
                    if (loaded.position == null) {
                        loaded.position = HudPosition.CENTER;
                    }
                    if (loaded.solidBarColor == 0) {
                        loaded.solidBarColor = 0xFF00E5FF;
                    }
                    return loaded;
                }
            }
        } catch (Exception ignored) {
        }
        KmhHudConfig cfg = new KmhHudConfig();
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }
}