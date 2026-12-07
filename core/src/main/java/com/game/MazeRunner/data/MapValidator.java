package com.game.MazeRunner.data;

import java.util.ArrayDeque;
import java.util.Deque;
/**
 * Validates map layout and checks whether the important cells are reachable.
 * Only walls block movement. At least one exit and all keys must be reachable
 * from the entry. The entry and exits must also be on the map border.
 */
public final class MapValidator {
    /** The four neighbours of a cell: right, left, down and up. */
    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    /** Prevents creating instances of this class. */
    private MapValidator() {
    }
    /**
     * Checks whether the map follows the validation rules.
     * @param maze the map to check
     * @throws BadFormatException if the map is invalid
     */
    public static void validate(MazeLayout maze) {
        requireOnBorder(maze, maze.start(), "Entry");
        for (MazeLayout.Point exit : maze.exits()) {
            requireOnBorder(maze, exit, "Exit");
        }
        // One search from the entry tells us every cell the player can reach.
        boolean[][] reached = floodFrom(maze, maze.start());
        // Only one exit has to be reachable.
        boolean anyExitReachable = false;
        for (MazeLayout.Point exit : maze.exits()) {
            if (reached[exit.y()][exit.x()]) {
                anyExitReachable = true;
            }
        }
        if (!anyExitReachable) {
            throw new BadFormatException("No exit can be reached from the entry.");
        }
        // Every key has to be reachable, or the player could never pick it up.
        for (MazeLayout.Point key : maze.keys()) {
            if (!reached[key.y()][key.x()]) {
                throw new BadFormatException("Key at " + key + " cannot be reached from the entry.");
            }
        }
    }
    /**
     * Throws if a position isn't on the first or last row or column.
     * @param maze the map, used for its size
     * @param p    the position to check
     * @param name the word used in the message, such as Entry or Exit
     * @throws BadFormatException if the position isn't on the border
     */
    private static void requireOnBorder(MazeLayout maze, MazeLayout.Point p, String name) {
        // A border cell has x or y equal to 0, or equal to the last index.
        boolean onBorder = p.x() == 0 || p.y() == 0
            || p.x() == maze.width() - 1 || p.y() == maze.height() - 1;
        if (!onBorder) {
            throw new BadFormatException(name + " at " + p + " must be on the outer border.");
        }
    }
    /**
     * Finds all reachable cells using breadth-first search.
     * @param maze the map to search
     * @param origin the starting position
     * @return a grid showing which cells are reachable
     */
    private static boolean[][] floodFrom(MazeLayout maze, MazeLayout.Point origin) {
        boolean[][] seen = new boolean[maze.height()][maze.width()];
        Deque<MazeLayout.Point> queue = new ArrayDeque<>();
        seen[origin.y()][origin.x()] = true;
        queue.add(origin);
        while (!queue.isEmpty()) {
            MazeLayout.Point p = queue.poll();
            for (int[] d : DIRS) {
                int nx = p.x() + d[0];
                int ny = p.y() + d[1];
                // Skip neighbours outside the map.
                if (nx < 0 || ny < 0 || nx >= maze.width() || ny >= maze.height()) {
                    continue;
                }
                // Skip cells already seen, and walls.
                if (seen[ny][nx] || maze.cellAt(nx, ny) == CellKind.WALL) {
                    continue;
                }
                seen[ny][nx] = true;
                queue.add(new MazeLayout.Point(nx, ny));
            }
        }
        return seen;
    }
}
