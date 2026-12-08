package dev.lumenmc.autoshulker.client.gui;

import dev.lumenmc.autoshulker.client.ClientConfig;
import dev.lumenmc.ui.config.ConfigBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Client options, opened from Mod Menu. Built with LumenUI. */
public final class OptionsScreen {
    private OptionsScreen() {}

    public static Screen create(Screen parent) {
        ClientConfig c = ClientConfig.get();
        return ConfigBuilder.create(Component.translatable("lumenautoshulker.options.title"))
                .onSave(ClientConfig::save)
                .toggle(Component.translatable("lumenautoshulker.options.pickup"), () -> c.autoPickup, v -> c.autoPickup = v, true)
                .tooltip(Component.translatable("lumenautoshulker.options.pickup_tip"))
                .toggle(Component.translatable("lumenautoshulker.options.shift"), () -> c.shiftClick, v -> c.shiftClick = v, true)
                .tooltip(Component.translatable("lumenautoshulker.options.shift_tip"))
                .toggle(Component.translatable("lumenautoshulker.options.skip_locked"), () -> c.skipLockedBoxes, v -> c.skipLockedBoxes = v, true)
                .tooltip(Component.translatable("lumenautoshulker.options.skip_locked_tip"))
                .toggle(Component.translatable("lumenautoshulker.options.actionbar"), () -> c.actionBar, v -> c.actionBar = v, true)
                .toggle(Component.translatable("lumenautoshulker.options.sound"), () -> c.sound, v -> c.sound = v, false)
                .build(parent);
    }
}
