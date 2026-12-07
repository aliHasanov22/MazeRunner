package com.game.MazeRunner.data;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Checks that three broken map files are rejected.
 * The files are in src/test/resources/invalid, so the game's map menu never lists them. Each test
 * runs a file through the same steps as MapCatalog.load (the reader, then the validator), except
 * that the file comes from the test classpath instead of assets/maps.
 * The tests check that a BadFormatException is thrown. They don't check which rule failed.
 */
class InvalidMapFilesTest {
    /**
     * Reads one broken map from the test resources, then parses and validates it.
     * If the file is missing, the test fails with a message that names it.
     *
     * @param fileName a file name inside src/test/resources/invalid
     * @throws IOException if the stream can't be closed
     */
    private static void loadAndValidate(String fileName) throws IOException {
        try (InputStream in = InvalidMapFilesTest.class.getResourceAsStream("/invalid/" + fileName)) {
            assertNotNull(in, "Missing test resource: " + fileName);
            MazeLayout maze = new LevelReader().read(in);
            MapValidator.validate(maze);
        }
    }
    /**
     * The wall at (2,1) cuts the only path from the entry to the exit. The reader accepts the file,
     * so the validator is the part that rejects it.
     */
    @Test
    void rejectsExitBlockedByWall() {
        assertThrows(BadFormatException.class,
            () -> loadAndValidate("broken_01_exit_blocked.properties"));
    }
    /**
     * The key at (2,0) has walls on its left, its right and below it, and the edge of the map above it.
     * The exit is still reachable, so only the key rule fails.
     */
    @Test
    void rejectsKeyWalledOff() {
        assertThrows(BadFormatException.class,
            () -> loadAndValidate("broken_02_key_walled_off.properties"));
    }
    /**
     * Type 7 at (3,1) doesn't exist. The reader rejects that line, so the validator never runs.
     */
    @Test
    void rejectsUnknownTypeCode() {
        assertThrows(BadFormatException.class,
            () -> loadAndValidate("broken_03_unknown_type.properties"));
    }
}
