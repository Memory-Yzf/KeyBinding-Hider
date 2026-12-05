package com.yzf.keybinding_hider.client.gui.screen;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.lib.apache.commons.ArrayUtils;
import com.yzf.keybinding_hider.KeyBindingHider;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.*;

public class ConfigScreen extends Screen {
    private final Screen lastScreen;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private final List<KeyMapping> keyMappings;
    private final List<String> hiddenKeyPatterns;
    private final List<String> hiddenCategoryPatterns;
    private Boolean hiddenKeyBindingsUseUnknown;


    public ConfigScreen(final Screen lastScreen) {
        super(Component.translatable("config.keybinding_hider.title"));
        this.lastScreen = lastScreen;
        this.keyMappings = Arrays.stream(ArrayUtils.clone(this.minecraft.options.keyMappings)).sorted().toList();
        this.hiddenKeyPatterns = new ArrayList<>(KeyBindingHider.CONFIG.hiddenKeyPatterns);
        this.hiddenCategoryPatterns = new ArrayList<>(KeyBindingHider.CONFIG.hiddenCategoryPatterns);
        this.hiddenKeyBindingsUseUnknown = KeyBindingHider.CONFIG.hiddenKeyBindingsUseUnknown;
    }

    @Override
    protected void init() {
        super.init();
        this.addHeader();
        this.layout.addToContents(new KeyMappingList());
        this.addFooter();
        this.layout.visitWidgets(this::addRenderableWidget);
        this.repositionElements();
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    public void apply() {
        KeyBindingHider.CONFIG.hiddenKeyPatterns.clear();
        KeyBindingHider.CONFIG.hiddenCategoryPatterns.clear();
        KeyBindingHider.CONFIG.hiddenKeyPatterns.addAll(this.hiddenKeyPatterns);
        KeyBindingHider.CONFIG.hiddenCategoryPatterns.addAll(this.hiddenCategoryPatterns);
        KeyBindingHider.CONFIG.hiddenKeyBindingsUseUnknown = this.hiddenKeyBindingsUseUnknown;
        KeyBindingHider.CONFIG.save();
        KeyBindingHider.applyKeyBinding();
        this.onClose();
    }

    public void apply(Button btn) {
        this.apply();
    }

    private void addHeader() {
        LinearLayout headerLayout = this.layout.addToHeader(LinearLayout.vertical().spacing(8));
        headerLayout.defaultCellSetting().alignHorizontallyCenter();
        headerLayout.addChild(new StringWidget(this.title, this.font));
        LinearLayout optionsLayout = headerLayout.addChild(LinearLayout.horizontal().spacing(6));
        optionsLayout.addChild(CycleButton.onOffBuilder(this.hiddenKeyBindingsUseUnknown).withTooltip(_ -> Tooltip.create(Component.translatable("config.keybinding_hider.hiddenKeyBindingsUseUnknown.tooltip"))).create(0, 0, 200, 20, Component.translatable("config.keybinding_hider.hiddenKeyBindingsUseUnknown"), (_, value) -> this.hiddenKeyBindingsUseUnknown = value));
        this.layout.setHeaderHeight(33 + 22);
    }

    private void addFooter() {
        LinearLayout footerLayout = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footerLayout.addChild(Button.builder(CommonComponents.GUI_BACK, _ -> this.onClose()).width(120).build());
        footerLayout.addChild(Button.builder(Component.translatable("config.keybinding_hider.apply"), this::apply).width(120).build());
    }

    @Override
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    class KeyMappingList extends ContainerObjectSelectionList<KeyMappingEntry> {
        public KeyMappingList() {
            super(Minecraft.getInstance(), ConfigScreen.this.width, ConfigScreen.this.layout.getContentHeight(), ConfigScreen.this.layout.getHeaderHeight(), 20);
            Map<Identifier, List<KeyMappingEntry>> map = new LinkedHashMap<>();
            for (KeyMapping keyMapping : ConfigScreen.this.keyMappings) {
                map.computeIfAbsent(keyMapping.getCategory().id(), _ -> new ArrayList<>()).add(new KeyBindingEntry(keyMapping));
            }
            for (Identifier id : map.keySet()) {
                this.addEntry(new CategoryEntry(id));
                map.get(id).forEach(this::addEntry);
            }
        }

        @Override
        public int getRowWidth() {
            return 340;
        }

        @Override
        public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
            super.extractWidgetRenderState(graphics, mouseX, mouseY, a);
            if (this.getHovered() instanceof KeyMappingEntry entry) {
                graphics.setTooltipForNextFrame(entry.getTooltip(), mouseX, mouseY);
            }
        }
    }

    class CategoryEntry extends KeyMappingEntry {
        private final Identifier id;
        private final StringWidget label;
        private final CycleButton<Boolean> button;

        public CategoryEntry(final Identifier id) {
            this.id = id;
            this.label = new StringWidget(Component.translatable(id.toLanguageKey("key.category")).withColor(0xFFD600), font);
            this.button = CycleButton.booleanBuilder(Component.translatable("config.keybinding_hider.switch.hide"), Component.translatable("config.keybinding_hider.switch.show"), ConfigScreen.this.hiddenCategoryPatterns.contains(id.toString())).displayOnlyValue().create(10, 5, 44, 20, Component.literal(id.toString()), this::onValueChange);
        }

        private void onValueChange(CycleButton<Boolean> ignored, boolean value) {
            if (value) {
                if (!ConfigScreen.this.hiddenCategoryPatterns.contains(this.id.toString())) {
                    ConfigScreen.this.hiddenCategoryPatterns.add(this.id.toString());
                }
            } else {
                ConfigScreen.this.hiddenCategoryPatterns.remove(this.id.toString());
            }
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            this.button.setPosition(this.getContentRight() - 45, this.getContentY());
            this.button.extractRenderState(graphics, mouseX, mouseY, a);
            this.label.setPosition(ConfigScreen.this.width / 2 - this.label.getWidth() / 2, this.getContentY() + 5);
            this.label.extractRenderState(graphics, mouseX, mouseY, a);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.label, this.button);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return ImmutableList.of(this.label, this.button);
        }

        @Override
        Component getTooltip() {
            return Component.translatable("config.keybinding_hider.category.tooltip", this.id.toString());
        }
    }

    class KeyBindingEntry extends KeyMappingEntry {
        private final KeyMapping keyMapping;
        private final StringWidget label;
        private final CycleButton<Boolean> button;

        public KeyBindingEntry(final KeyMapping k) {
            this.keyMapping = k;
            this.label = new StringWidget(Component.translatable(k.getName()), font);
            this.button = CycleButton.booleanBuilder(Component.translatable("config.keybinding_hider.switch.hide"), Component.translatable("config.keybinding_hider.switch.show"), ConfigScreen.this.hiddenKeyPatterns.contains(k.getName())).displayOnlyValue().create(0, 5, 44, 20, Component.literal(k.getName()), this::onValueChange);
        }

        private void onValueChange(CycleButton<Boolean> ignored, boolean value) {
            if (value) {
                if (!ConfigScreen.this.hiddenKeyPatterns.contains(this.keyMapping.getName())) {
                    ConfigScreen.this.hiddenKeyPatterns.add(this.keyMapping.getName());
                }
            } else {
                ConfigScreen.this.hiddenKeyPatterns.remove(this.keyMapping.getName());
            }
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            this.button.setPosition(this.getContentRight() - 45, this.getContentY());
            this.button.extractRenderState(graphics, mouseX, mouseY, a);
            this.label.setPosition(this.getContentX(), this.getContentY() + 5);
            this.label.extractRenderState(graphics, mouseX, mouseY, a);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.label, this.button);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return ImmutableList.of(this.label, this.button);
        }

        @Override
        Component getTooltip() {
            return Component.translatable("config.keybinding_hider.keybinding.tooltip", this.keyMapping.getName());
        }
    }

    abstract static class KeyMappingEntry extends ContainerObjectSelectionList.Entry<KeyMappingEntry> {
        abstract Component getTooltip();
    }
}