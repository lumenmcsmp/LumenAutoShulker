package dev.lumenmc.autoshulker.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.lumenmc.autoshulker.LumenAutoShulker;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Per-player settings at config/lumenautoshulker-client.json. The first three are sent to the server. */
public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ClientConfig instance = new ClientConfig();

    public boolean autoPickup = true;
    public boolean shiftClick = true;
    /** Leave shulkers in TidyUp-locked slots alone (needs TidyUp). */
    public boolean skipLockedBoxes = true;
    public boolean actionBar = true;
    public boolean sound = false;

    public static ClientConfig get() { return instance; }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("lumenautoshulker-client.json"); }

    public static void load() {
        try {
            if (dev.lumenmc.autoshulker.logic.ConfigMigration.migrate(file().getParent(), "autoshulker-client.json", "lumenautoshulker-client.json"))
                LumenAutoShulker.LOGGER.info("Copied the old autoshulker-client.json to {}", file());
            if (Files.exists(file())) {
                ClientConfig read = GSON.fromJson(Files.readString(file()), ClientConfig.class);
                if (read != null) instance = read;
            }
        } catch (IOException | RuntimeException e) {
            LumenAutoShulker.LOGGER.error("Could not read {}, using defaults", file(), e);
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(instance));
        } catch (IOException e) {
            LumenAutoShulker.LOGGER.error("Could not write {}", file(), e);
        }
    }

    /** TidyUp's lock mask by reflection (optional dependency). 0 when TidyUp is missing or anything fails. */
    public static long tidyMask() {
        FabricLoader fl = FabricLoader.getInstance();
        if (!fl.isModLoaded("lumentidyup") && !fl.isModLoaded("tidyup")) return 0L;
        try {
            Class<?> c;
            try {
                c = Class.forName("dev.lumenmc.tidyup.client.LockStore");
            } catch (ClassNotFoundException e) {
                c = Class.forName("dev.leivur.tidyup.client.LockStore");
            }
            Object r = c.getMethod("mask").invoke(null);
            return r instanceof Long l ? l : 0L;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 0L;
        }
    }
}
