package com.game.MazeRunner.data;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
/**
 * @author Maryamkhanim Babayeva
 * Tests reading and parsing map files.
 * MapValidatorTest covers map validation and reachability.
 */
class LevelReaderTest {
    /**
     * A small valid map, 5 columns by 3 rows:
     *   #####
     *   S.#.E
     *   #.T.#
     * The entry is on the left, the exit is on the right, and the trap is on the only path between them.
     */
    private static final List<String> VALID = List.of(
        "0,0 = 1", "1,0 = 1", "2,0 = 1", "3,0 = 1", "4,0 = 1",
        "0,1 = 2", "1,1 = 0", "2,1 = 1", "3,1 = 0", "4,1 = 3",
        "0,2 = 1", "1,2 = 0", "2,2 = 4", "3,2 = 0", "4,2 = 1"
    );
    /**
     * Parses the given map lines.
     * @param lines the lines of a map file
     * @return the parsed map
     */
    private static MazeLayout parse(List<String> lines) {
        String text = String.join("\n", lines);
        return new LevelReader().read(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }
    /** Returns a mutable copy of the valid map lines. */
    private static List<String> copyOfValid() {
        return new ArrayList<>(VALID);
    }
    /** Checks the dimensions, positions and cell types of a valid map. */
    @Test
    void readsValidMap() {
        MazeLayout maze = parse(VALID);

        assertEquals(5, maze.width());
        assertEquals(3, maze.height());
        assertEquals(new MazeLayout.Point(0, 1), maze.start());
        assertEquals(List.of(new MazeLayout.Point(4, 1)), maze.exits());
        assertEquals(CellKind.WALL, maze.cellAt(2, 1));
        assertEquals(CellKind.TRAP, maze.cellAt(2, 2));
    }
    /** Checks that full-line comments, inline comments and blank lines are ignored. */
    @Test
    void ignoresCommentsAndBlankLines() {
        List<String> lines = copyOfValid();
        lines.set(1, "1,0 = 1  # inline comment");
        lines.add("");
        lines.add(0, "# header comment");

        MazeLayout maze = parse(lines);
        assertEquals(5, maze.width());
    }
    /** Checks that missing cells are rejected. */
    @Test
    void rejectsMissingCell() {
        List<String> lines = copyOfValid();
        lines.remove("3,2 = 0");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }
    /** Checks that an invalid cell type is rejected. */
    @Test
    void rejectsTypeOutOfRange() {
        List<String> lines = copyOfValid();
        lines.set(1, "1,0 = 9");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }
    /** Checks that duplicate cell coordinates are rejected. */
    @Test
    void rejectsDuplicateCell() {
        List<String> lines = copyOfValid();
        lines.add("1,0 = 0");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }
    /** Checks that a map cannot have multiple entry points. */
    @Test
    void rejectsSecondEntry() {
        List<String> lines = copyOfValid();
        lines.set(1, "1,0 = 2");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }
    /** Checks that a map must have at least one exit. */
    @Test
    void rejectsMissingExit() {
        List<String> lines = copyOfValid();
        lines.set(9, "4,1 = 1");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }
    /** Checks that coordinates must be numeric. */
    @Test
    void rejectsNonNumericCoordinate() {
        List<String> lines = copyOfValid();
        lines.set(1, "a,0 = 1");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }
    /** The line has a cell but no = and no type. */
    @Test
    void rejectsLineWithoutEquals() {
        List<String> lines = copyOfValid();
        lines.set(1, "1,0 1");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }
    /** Checks that negative coordinates are rejected. */
    @Test
    void rejectsNegativeCoordinate() {
        List<String> lines = copyOfValid();
        lines.add("-1,0 = 1");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }
    /** Checks that key positions are correctly read from the map. */
    @Test
    void readsKeys() {
        List<String> lines = copyOfValid();
        lines.set(6, "1,1 = 6");
        MazeLayout maze = parse(lines);
        assertEquals(List.of(new MazeLayout.Point(1, 1)), maze.keys());
    }
}
