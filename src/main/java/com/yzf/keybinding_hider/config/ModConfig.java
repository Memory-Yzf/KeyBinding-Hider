package com.yzf.keybinding_hider.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.yzf.keybinding_hider.KeyBindingHider;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_FILE = FMLPaths.CONFIGDIR.get().resolve(KeyBindingHider.MOD_ID + ".json");
    public boolean hiddenKeyBindingsUseUnknown = false;
    public List<String> hiddenKeyPatterns = new ArrayList<>();
    public List<String> hiddenCategoryPatterns = new ArrayList<>();

    public static ModConfig load() {
        if (!Files.exists(CONFIG_FILE)) {
            ModConfig config = new ModConfig();
            config.save();
            return config;
        }
        try (var reader = Files.newBufferedReader(CONFIG_FILE, StandardCharsets.UTF_8)) {
            ModConfig config = GSON.fromJson(reader, ModConfig.class);
            if (config == null) {
                config = new ModConfig();
            }
            config.clean();
            return config;

        } catch (IOException | JsonParseException e) {
            KeyBindingHider.LOGGER.error("Failed to parse config file: {}", e.getMessage());
            return new ModConfig();
        }
    }

    public void save() {
        clean();
        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            try (var writer = Files.newBufferedWriter(CONFIG_FILE, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            KeyBindingHider.LOGGER.error("Failed to write config file: {}", e.getMessage());
        }
    }

    private void clean() {
        if (hiddenKeyPatterns == null) {
            hiddenKeyPatterns = new ArrayList<>();
        }
        if (hiddenCategoryPatterns == null) {
            hiddenCategoryPatterns = new ArrayList<>();
        }
        hiddenKeyPatterns.removeIf(s -> s == null || s.isBlank());
        hiddenCategoryPatterns.removeIf(s -> s == null || s.isBlank());
    }
}