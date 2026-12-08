package dev.lumenmc.autoshulker.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.lumenmc.autoshulker.LumenAutoShulker;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Per-player settings at config/lumenautoshulker-client.json. The first six (and the filter) are sent to the server. */
public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ClientConfig instance = new ClientConfig();

    public boolean autoPickup = true;
    public boolean shiftClick = true;
    /** Leave shulkers in TidyUp-locked slots alone (needs TidyUp). */
    public boolean skipLockedBoxes = true;
    /** Store eligible pickups even when the inventory is not full (default: only when full). */
    public boolean alwaysStore = false;
    /** 0 = no filter, 1 = only the listed items (allow list), 2 = everything but the listed (deny list). */
    public int filterMode = 0;
    /** Item ids ("minecraft:stone") and item tags ("#minecraft:logs"). */
    public java.util.List<String> filterEntries = new java.util.ArrayList<>();
    public boolean actionBar = true;
    public boolean sound = false;

    public static ClientConfig get() { return instance; }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("lumenautoshulker-client.json"); }

    /** The file on disk could not be parsed: the first save copies it to .broken before writing. */
    private static boolean brokenOnDisk;

    public static void load() {
        try {
            if (dev.lumenmc.autoshulker.logic.ConfigMigration.migrate(file().getParent(), "autoshulker-client.json", "lumenautoshulker-client.json"))
                LumenAutoShulker.LOGGER.info("Copied the old autoshulker-client.json to {}", file());
            if (Files.exists(file())) {
                ClientConfig read = GSON.fromJson(Files.readString(file()), ClientConfig.class);
                if (read != null) {
                    if (read.filterEntries == null) read.filterEntries = new java.util.ArrayList<>();
                    instance = read;
                } else {
                    brokenOnDisk = true;
                }
            }
        } catch (IOException | RuntimeException e) {
            brokenOnDisk = true;
            LumenAutoShulker.LOGGER.error("Could not read {}, using defaults (the file is kept as .broken before it is overwritten)", file(), e);
        }
    }

    public static void save() {
        try {
            if (brokenOnDisk) {
                java.nio.file.Path copy = dev.lumenmc.autoshulker.logic.ConfigMigration.backupBroken(file());
                LumenAutoShulker.LOGGER.warn("Saved over a broken config; the old text is in {}", copy);
                brokenOnDisk = false;
            }
            Files.writeString(file(), GSON.toJson(instance));
        } catch (IOException e) {
            LumenAutoShulker.LOGGER.error("Could not write {}", file(), e);
        }
    }

    public static dev.lumenmc.autoshulker.logic.ItemFilter filter() {
        return new dev.lumenmc.autoshulker.logic.ItemFilter(instance.filterMode, instance.filterEntries);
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
