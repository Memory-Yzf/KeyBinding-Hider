package com.yzf.keybinding_hider;

import com.mojang.blaze3d.platform.InputConstants;
import com.yzf.keybinding_hider.client.gui.screen.ConfigScreen;
import com.yzf.keybinding_hider.config.ModConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.slf4j.Logger;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Mod(KeyBindingHider.MOD_ID)
public class KeyBindingHider {
    public static final String MOD_ID = "keybinding_hider";
    public static final String MOD_NAME = "KeyBindingHider";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);
    public static ModConfig CONFIG = new ModConfig();
    public static List<String> hiddenKeyMappings = new ArrayList<>();

    public KeyBindingHider(IEventBus ignoredBus, ModContainer container) {
        CONFIG = ModConfig.load();
        container.registerExtensionPoint(IConfigScreenFactory.class, (ModContainer ignoredModContainer, Screen parent) -> new ConfigScreen(parent));
    }

    public static void applyKeyBinding() {
        KeyMapping[] keyMappings = Minecraft.getInstance().options.keyMappings;
        List<KeyMapping> hiddenMappings = new ArrayList<>();
        List<String> hiddenKeyPatterns = CONFIG.hiddenKeyPatterns;
        List<String> hiddenCategoryPatterns = CONFIG.hiddenCategoryPatterns;
        List<String> hiddenKeyRegexPatterns = hiddenKeyPatterns.stream().filter(pattern -> pattern.startsWith("#")).map(pattern -> pattern.substring(1)).toList();
        List<String> hiddenCategoryRegexPatterns = hiddenCategoryPatterns.stream().filter(pattern -> pattern.startsWith("#")).map(pattern -> pattern.substring(1)).toList();
        Arrays.stream(keyMappings).forEach(keyMapping -> {
            String keyName = keyMapping.getName();
            String categoryId = keyMapping.getCategory().id().toString();
            if (hiddenKeyPatterns.contains(keyName)) {
                hiddenMappings.add(keyMapping);
            }
            hiddenKeyRegexPatterns.forEach(regex -> {
                if (Pattern.matches(regex, keyName)) {
                    hiddenMappings.add(keyMapping);
                }
            });
            if (hiddenCategoryPatterns.contains(categoryId)) {
                hiddenMappings.add(keyMapping);
            }
            hiddenCategoryRegexPatterns.forEach(regex -> {
                if (Pattern.matches(regex, categoryId)) {
                    hiddenMappings.add(keyMapping);
                }
            });
        });

        if (CONFIG.hiddenKeyBindingsUseUnknown) {
            hiddenMappings.forEach(keyMapping -> keyMapping.setKeyModifierAndCode(KeyModifier.NONE, InputConstants.UNKNOWN));
        }

        hiddenKeyMappings = hiddenMappings.stream().map(KeyMapping::getName).distinct().toList();
    }
}