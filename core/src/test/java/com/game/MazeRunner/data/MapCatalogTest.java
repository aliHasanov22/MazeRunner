package com.game.MazeRunner.data;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Tests the single-file check that the map menu uses. These tests don't need the game running.
 * listMaps and load do need it, so they aren't covered here.
 */
class MapCatalogTest {
    /**
     * A 3 by 3 map. The entry is on the left, the exit is on the right, and the middle cell
     * connects them.
     */
    private static final String VALID = String.join("\n",
        "0,0 = 1", "1,0 = 1", "2,0 = 1",
        "0,1 = 2", "1,1 = 0", "2,1 = 3",
        "0,2 = 1", "1,2 = 1", "2,2 = 1"
    );
    /**
     * Runs the check on a string, as if it were a map file named test.properties.
     * @param text the contents of the map
     * @return the entry the menu would get for this text
     */
    private static MapCatalog.Entry checkText(String text) {
        return MapCatalog.check("test.properties",
            new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }
    /** A good map is marked valid, has no error, and keeps the file name it was given. */
    @Test
    void validMapIsMarkedValid() {
        MapCatalog.Entry entry = checkText(VALID);
        assertTrue(entry.valid());
        assertNull(entry.error());
        assertEquals("test.properties", entry.fileName());
    }
    /**
     * Turns the middle cell into a wall, so the exit can't be reached. The test only checks that an
     * error exists, not what it says.
     */
    @Test
    void blockedExitIsMarkedInvalidWithMessage() {
        MapCatalog.Entry entry = checkText(VALID.replace("1,1 = 0", "1,1 = 1"));
        assertFalse(entry.valid());
        assertNotNull(entry.error());
    }
    /**
     * Changes the entry at (0,1) into a free cell. The reader rejects a map with no entry, and the
     * error text should mention it.
     */
    @Test
    void missingEntryIsMarkedInvalid() {
        MapCatalog.Entry entry = checkText(VALID.replace("0,1 = 2", "0,1 = 0"));
        assertFalse(entry.valid());
        assertTrue(entry.error().contains("entry"));
    }
}
