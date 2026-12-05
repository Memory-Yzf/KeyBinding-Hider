package com.yzf.keybinding_hider.mixin;

import com.yzf.keybinding_hider.KeyBindingHider;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TitleScreen.class)
public class TitleScreenMixin extends Screen {
    @Unique
    private static boolean keyBindingHider$firstTitleScreen = false;

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Override
    protected void rebuildWidgets() {
        super.rebuildWidgets();
        if (!keyBindingHider$firstTitleScreen) {
            keyBindingHider$firstTitleScreen = true;
            KeyBindingHider.applyKeyBinding();
        }
    }
}