package com.game.MazeRunner.data;

import java.util.List;
import java.util.Objects;
/**
 * @author Maryamkhanim Babayeva
 * Stores the grid, start position, exits and keys of a maze.
 * LevelReader creates it and MapValidator checks it.
 * Coordinates start at (0, 0) in the top-left corner.
 */
public class MazeLayout {
    /**
     * A position on the grid. x is the column and y is the row.
     * @param x the column, counted from 0 at the left
     * @param y the row, counted from 0 at the top
     */
    public record Point(int x, int y) {
    }
    /** Number of columns. */
    private final int width;
    /** Number of rows. */
    private final int height;
    /** The cell kinds, as grid[y][x]. This is a private copy. */
    private final CellKind[][] grid;
    /** The entry position. */
    private final Point start;
    /** Every exit position, in file order. */
    private final List<Point> exits;
    /** Every key position, in file order. */
    private final List<Point> keys;
    /**
     * Creates a map from the data read by LevelReader.
     * The grid is copied so changes to the original array don't affect the map.
     * TODO: BadFormatException is used here, but IllegalArgumentException would be
     * more appropriate for errors caused by incorrect code.
     * @param width  the number of columns, must be positive
     * @param height the number of rows, must be positive
     * @param grid   the cell kinds, as grid[y][x], with height rows of width cells each
     * @param start  the entry position, must be inside the grid
     * @param exits  every exit position, can't be null or empty, and each must be inside the grid
     * @param keys   every key position, can't be null, and each must be inside the grid. May be empty.
     * @throws BadFormatException if a size is not positive, the grid doesn't match the size, the exits
     * are null or empty, the keys are null, or a position is outside the grid
     * @throws NullPointerException if the grid or the entry is null, or a list contains a null
     */
    public MazeLayout(
        int width,
        int height,
        CellKind[][] grid,
        Point start,
        List<Point> exits,
        List<Point> keys
    ) {
        if (width <= 0 || height <= 0) {
            throw new BadFormatException("Maze layout width or height must be positive.");
        }
        Objects.requireNonNull(grid, "Grid can't be null");
        if (grid.length != height) {
            throw new BadFormatException("Maze layout height must be equal to grid.length.");
        }
        this.width = width;
        this.height = height;
        this.grid = new CellKind[height][width];
        for (int y = 0; y < height; y++) {
            if (grid[y] == null || grid[y].length != width) {
                throw new BadFormatException("Row " + y + " width doesn't match map width.");
            }
            System.arraycopy(grid[y], 0, this.grid[y], 0, width);
        }
        this.start = Objects.requireNonNull(start, "Start point can't be null");
        if (exits == null || exits.isEmpty()) {
            throw new BadFormatException("Map needs at least one exit.");
        }
        // List.copyOf also throws if a list holds a null.
        this.exits = List.copyOf(exits);
        if (keys == null) {
            throw new BadFormatException("Keys can't be null.");
        }
        this.keys = List.copyOf(keys);
        validPointInBounds(this.start, "Start");
        for (Point exit : this.exits) {
            validPointInBounds(exit, "Exit");
        }
        for (Point key : this.keys) {
            validPointInBounds(key, "Key");
        }
    }
    /**
     * Returns the number of columns.
     * @return the width, in cells
     */
    public int width() {
        return width;
    }
    /**
     * Returns the number of rows.
     * @return the height, in cells
     */
    public int height() {
        return height;
    }
    /**
     * Returns the kind of the cell at a position.
     * @param x the column, from 0 at the left
     * @param y the row, from 0 at the top
     * @return the kind of the cell at (x, y)
     * @throws IndexOutOfBoundsException if (x, y) is outside the grid
     */
    public CellKind cellAt(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new IndexOutOfBoundsException("Coordinates (" + x + ", " + y + ") out of bounds for " +
                width + "x" + height
            );
        }
        return grid[y][x];
    }
    /**
     * Returns a copy of the grid. Changing the copy doesn't change the map.
     * @return a new array, indexed as [y][x]
     */
    public CellKind[][] copyGrid() {
        CellKind[][] copy = new CellKind[height][width];
        for (int y = 0; y < height; y++) {
            System.arraycopy(grid[y], 0, copy[y], 0, width);
        }
        return copy;
    }
    /**
     * Returns the entry, where the player starts.
     * @return the entry position
     */
    public Point start() {
        return start;
    }
    /**
     * Returns the first exit.
     * Player checks only this exit, so the other exits can't end the game yet.
     * TODO: check every exit in Player.
     * @return the first exit position
     */
    public Point exit() {
        return exits.get(0);
    }
    /**
     * Returns every exit, in file order. The list is never empty and can't be changed.
     * @return the exit positions
     */
    public List<Point> exits() {
        return exits;
    }
    /**
     * Returns every key, in file order. The list is empty if the map has no keys.
     * @return the key positions
     */
    public List<Point> keys() {
        return keys;
    }
    /**
     * Throws if a position is outside the grid.
     * @param p    the position to check
     * @param name the word used in the message, such as Start or Exit
     * @throws BadFormatException if the position is outside the grid
     */
    private void validPointInBounds(Point p, String name) {
        if (p.x() < 0 || p.x() >= width || p.y() < 0 || p.y() >= height) {
            throw new BadFormatException(name + " position out of bounds: " + p);
        }
    }
}
