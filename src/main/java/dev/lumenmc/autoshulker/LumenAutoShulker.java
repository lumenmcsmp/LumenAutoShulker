package dev.lumenmc.autoshulker;

import dev.lumenmc.autoshulker.command.LumenAutoShulkerCommands;
import dev.lumenmc.autoshulker.net.PrefsPayload;
import dev.lumenmc.autoshulker.net.StoredNotice;
import dev.lumenmc.autoshulker.server.Notices;
import dev.lumenmc.autoshulker.server.PlayerPrefs;
import dev.lumenmc.autoshulker.server.ServerConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class LumenAutoShulker implements ModInitializer {
    public static final String ID = "lumenautoshulker";
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(ID);

    @Override
    public void onInitialize() {
        ServerConfig.load();
        PayloadTypeRegistry.serverboundPlay().register(PrefsPayload.TYPE, PrefsPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(StoredNotice.TYPE, StoredNotice.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PrefsPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> PlayerPrefs.set(ctx.player(), payload)));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            PlayerPrefs.forget(handler.getPlayer());
            Notices.forget(handler.getPlayer());
        });
        ServerTickEvents.END_SERVER_TICK.register(Notices::flush);
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) ->
                dispatcher.register(LumenAutoShulkerCommands.build()));
    }
}
