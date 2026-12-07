package com.game.MazeRunner.data;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class MapValidatorTest {
    /**
     * Each string is one row. The digits are the course type codes:
     * 0 free, 1 wall, 2 entry, 3 exit, 4 trap, 5 enemy, 6 key.
     */
    private static final String[] PLAYABLE = {
        "1111111",
        "2006401",
        "1111101",
        "1111103",
        "1111111"
    };
    /** Turns rows of digits into a MazeLayout through the real parser. */
    private static MazeLayout parseGrid(String... rows) {
        List<String> lines = new ArrayList<>();
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                lines.add(x + "," + y + " = " + rows[y].charAt(x));
            }
        }
        String text = String.join("\n", lines);
        return new LevelReader().read(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }
    @Test
    void acceptsPlayableMap() {
        MazeLayout maze = parseGrid(PLAYABLE);
        assertDoesNotThrow(() -> MapValidator.validate(maze));
    }
    @Test
    void rejectsEntryNotOnBorder() {
        // The entry moved from (0,1) to (1,1), which is inside the walls
        MazeLayout maze = parseGrid(
            "1111111",
            "1206001",
            "1111101",
            "1111103",
            "1111111"
        );
        assertThrows(BadFormatException.class, () -> MapValidator.validate(maze));
    }
    @Test
    void rejectsExitNotOnBorder() {
        // The exit moved from (6,3) to (5,3), which is inside the walls
        MazeLayout maze = parseGrid(
            "1111111",
            "2006001",
            "1111101",
            "1111130",
            "1111111"
        );
        assertThrows(BadFormatException.class, () -> MapValidator.validate(maze));
    }
    @Test
    void rejectsExitBlockedByWall() {
        // The wall at (5,2) cuts the only corridor to the exit
        MazeLayout maze = parseGrid(
            "1111111",
            "2006001",
            "1111111",
            "1111103",
            "1111111"
        );
        assertThrows(BadFormatException.class, () -> MapValidator.validate(maze));
    }
    @Test
    void rejectsKeyWithNoPath() {
        // The key at (2,3) is walled in on all four sides; the exit is still reachable
        MazeLayout maze = parseGrid(
            "1111111",
            "2000001",
            "1111101",
            "1161103",
            "1111111"
        );
        assertThrows(BadFormatException.class, () -> MapValidator.validate(maze));
    }
}
