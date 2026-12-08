package dev.lumenmc.autoshulker;

import static org.junit.jupiter.api.Assertions.*;

import dev.lumenmc.autoshulker.logic.ConfigMigration;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigMigrationTest {
    @Test
    void copiesOnceAndKeepsOld(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve("old.json"), "{\"a\":1}");
        assertTrue(ConfigMigration.migrate(dir, "old.json", "new.json"));
        assertEquals("{\"a\":1}", Files.readString(dir.resolve("new.json")));
        assertTrue(Files.exists(dir.resolve("old.json")));
        Files.writeString(dir.resolve("new.json"), "{\"a\":2}");
        assertFalse(ConfigMigration.migrate(dir, "old.json", "new.json"));
        assertEquals("{\"a\":2}", Files.readString(dir.resolve("new.json")));
    }

    @Test
    void noOldFileDoesNothing(@TempDir Path dir) throws IOException {
        assertFalse(ConfigMigration.migrate(dir, "old.json", "new.json"));
        assertFalse(Files.exists(dir.resolve("new.json")));
    }

    @Test
    void backupBrokenKeepsTheUserText(@TempDir Path dir) throws IOException {
        Path f = dir.resolve("c.json");
        assertNull(ConfigMigration.backupBroken(f));
        Files.writeString(f, "{ broken");
        Path one = ConfigMigration.backupBroken(f);
        Path two = ConfigMigration.backupBroken(f);
        assertNotEquals(one, two);
        assertEquals("{ broken", Files.readString(one));
        assertEquals("{ broken", Files.readString(two));
    }
}
