package com.game.MazeRunner.data;

import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Tests that all shipped maps are valid.
 */
class ShippedMapsTest {
    /**
     * Checks whether all shipped maps can be loaded and validated.
     * The paths start one level up because tests run from the core folder.
     */
    @Test
    void everyShippedMapIsPlayable() throws Exception {
        // The names are listed by hand, so a new map has to be added here to be checked.
        List<String> maps = List.of("maze_01.properties", "maze_02.properties", "small_01.properties");
        for (String name : maps) {
            MazeLayout maze = new LevelReader().readFromPath(Path.of("../assets/maps", name));
            assertDoesNotThrow(() -> MapValidator.validate(maze), name + " failed validation");
        }
    }
}
