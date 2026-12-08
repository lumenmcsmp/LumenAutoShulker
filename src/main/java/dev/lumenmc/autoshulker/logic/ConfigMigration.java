package dev.lumenmc.autoshulker.logic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** One-time config copy from the pre-rename file names (AutoShulker, before 0.2.0). The old file is kept. */
public final class ConfigMigration {
    private ConfigMigration() {}

    /** Copies dir/oldName to dir/newName only when the old one exists and the new one does not. True if it copied. */
    public static boolean migrate(Path dir, String oldName, String newName) throws IOException {
        Path from = dir.resolve(oldName);
        Path to = dir.resolve(newName);
        if (Files.exists(to) || !Files.isRegularFile(from)) return false;
        Files.copy(from, to);
        return true;
    }
}
