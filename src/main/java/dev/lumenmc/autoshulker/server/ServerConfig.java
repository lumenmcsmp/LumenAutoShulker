package dev.lumenmc.autoshulker.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.lumenmc.autoshulker.LumenAutoShulker;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

/** Server rules, config/lumenautoshulker-server.json. A broken file is never overwritten: defaults are used until it is fixed. */
public final class ServerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile ServerConfig current = new ServerConfig();

    public boolean enabled = true;
    /** Store items that would not fit when picked up. */
    public boolean autoPickup = true;
    /** Store the leftover of a shift-click out of a container when the inventory is full. */
    public boolean shiftClick = true;
    /** Also use the shulkers inside the worn LumenBackpacks backpack (needs that mod; ignored without it). */
    public boolean useBackpackShulkers = true;
    /** With useBackpackShulkers: try the backpack's shulkers before the inventory ones (default: inventory first). */
    public boolean backpackFirst = false;
    /** Dimension ids where the mod does nothing, e.g. "minecraft:the_end". */
    public List<String> disabledDimensions = new ArrayList<>();

    /** Most entries a player's item filter may have (the server cuts longer lists). */
    public int maxFilterEntries = dev.lumenmc.autoshulker.logic.ItemFilter.MAX_ENTRIES;

    public int filterLimit() { return Math.max(0, Math.min(maxFilterEntries, 1000)); }

    public static ServerConfig get() { return current; }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("lumenautoshulker-server.json"); }

    /** True while the file on disk could not be parsed: it is never overwritten until a load succeeds. */
    private static boolean brokenOnDisk;
    private static boolean loadedOnce;

    /** Loads the file. Returns false when it is broken: the previous settings stay (defaults on the first load) and the file is left alone. */
    public static synchronized boolean load() {
        Path f = file();
        try {
            if (dev.lumenmc.autoshulker.logic.ConfigMigration.migrate(f.getParent(), "autoshulker-server.json", "lumenautoshulker-server.json"))
                LumenAutoShulker.LOGGER.info("Copied the old autoshulker-server.json to {}", f);
        } catch (IOException e) {
            LumenAutoShulker.LOGGER.error("Could not migrate the old server config", e);
        }
        if (!Files.exists(f)) {
            current = new ServerConfig();
            brokenOnDisk = false;
            loadedOnce = true;
            save();
            return true;
        }
        try {
            ServerConfig c = GSON.fromJson(Files.readString(f), ServerConfig.class);
            if (c == null) throw new IllegalStateException("empty file");
            if (c.disabledDimensions == null) c.disabledDimensions = new ArrayList<>();
            current = c;
            brokenOnDisk = false;
            loadedOnce = true;
            return true;
        } catch (IOException | RuntimeException e) {
            brokenOnDisk = true;
            if (!loadedOnce) current = new ServerConfig();
            loadedOnce = true;
            LumenAutoShulker.LOGGER.error("Broken {}, using {} and leaving the file untouched (fix it, then /autoshulker reload)", f,
                    "the previous settings or defaults", e);
            return false;
        }
    }

    /** Writes the config. Refuses (returns false) while the file on disk is broken, so the user's text is never overwritten. */
    public static synchronized boolean save() {
        if (brokenOnDisk) {
            LumenAutoShulker.LOGGER.error("Not saving: {} is broken. Fix it and run /autoshulker reload.", file());
            return false;
        }
        try {
            Files.writeString(file(), GSON.toJson(current));
            return true;
        } catch (IOException e) {
            LumenAutoShulker.LOGGER.error("Could not save config", e);
            return false;
        }
    }

    public boolean activeIn(String dimensionId) { return enabled && !disabledDimensions.contains(dimensionId); }
}
