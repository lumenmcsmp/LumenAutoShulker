package dev.leivur.autoshulker.client.gui;

import dev.leivur.autoshulker.client.ClientConfig;
import dev.leivur.ui.config.ConfigBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Client options, opened from Mod Menu. Built with LeivurUI. */
public final class OptionsScreen {
    private OptionsScreen() {}

    public static Screen create(Screen parent) {
        ClientConfig c = ClientConfig.get();
        return ConfigBuilder.create(Component.translatable("autoshulker.options.title"))
                .onSave(ClientConfig::save)
                .toggle(Component.translatable("autoshulker.options.pickup"), () -> c.autoPickup, v -> c.autoPickup = v, true)
                .tooltip(Component.translatable("autoshulker.options.pickup_tip"))
                .toggle(Component.translatable("autoshulker.options.shift"), () -> c.shiftClick, v -> c.shiftClick = v, true)
                .tooltip(Component.translatable("autoshulker.options.shift_tip"))
                .toggle(Component.translatable("autoshulker.options.skip_locked"), () -> c.skipLockedBoxes, v -> c.skipLockedBoxes = v, true)
                .tooltip(Component.translatable("autoshulker.options.skip_locked_tip"))
                .toggle(Component.translatable("autoshulker.options.actionbar"), () -> c.actionBar, v -> c.actionBar = v, true)
                .toggle(Component.translatable("autoshulker.options.sound"), () -> c.sound, v -> c.sound = v, false)
                .build(parent);
    }
}
