package com.game.MazeRunner.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;
/**
 * Generates random mazes and saves them as map files.
 * The characters are '#' for wall, '.' for floor, 'S' for entry, 'E' for exit,
 * 'K' for key, 'T' for trap and 'M' for enemy.
 */
public final class MazeGenerator {
    /** Movement directions: right, left, down and up. */
    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    /** Prevents creating instances of this class. */
    private MazeGenerator() {
    }
    /**
     * Generates a random maze with the requested objects.
     * @param cols number of room columns
     * @param rows number of room rows
     * @param keyCount number of keys to place
     * @param trapCount number of traps to place
     * @param enemyCount number of enemies to place
     * @param seed seed used for random generation
     * @return the generated grid
     * @throws IllegalArgumentException if the dimensions or object counts are invalid
     */
    public static char[][] generate(int cols, int rows, int keyCount, int trapCount, int enemyCount, long seed) {
        // Check the numbers before building anything.
        if (cols < 1 || rows < 1) {
            throw new IllegalArgumentException("cols and rows must be at least 1.");
        }
        if (keyCount < 0 || trapCount < 0 || enemyCount < 0) {
            throw new IllegalArgumentException("Object counts can't be negative.");
        }
        int width = cols * 2 + 1;
        int height = rows * 2 + 1;
        char[][] grid = new char[height][width];
        for (char[] row : grid) {
            Arrays.fill(row, '#');
        }
        // Use the seed to make generation repeatable.
        Random rnd = new Random(seed);
        boolean[][] visited = new boolean[rows][cols];
        Deque<int[]> stack = new ArrayDeque<>();
        // Start from the top-left room.
        visited[0][0] = true;
        grid[1][1] = '.';
        stack.push(new int[]{0, 0});
        while (!stack.isEmpty()) {
            int[] cur = stack.peek();
            // Find unvisited neighbouring rooms.
            List<int[]> options = new ArrayList<>();
            for (int[] d : DIRS) {
                int nx = cur[0] + d[0];
                int ny = cur[1] + d[1];
                if (nx >= 0 && ny >= 0 && nx < cols && ny < rows && !visited[ny][nx]) {
                    options.add(new int[]{nx, ny});
                }
            }
            if (options.isEmpty()) {
                // Backtrack when there are no unvisited neighbours.
                stack.pop();
                continue;
            }
            int[] n = options.get(rnd.nextInt(options.size()));
            visited[n[1]][n[0]] = true;
            // Open the wall between the two rooms, then the new room.
            grid[cur[1] + n[1] + 1][cur[0] + n[0] + 1] = '.';
            grid[n[1] * 2 + 1][n[0] * 2 + 1] = '.';
            stack.push(n);
        }
        // Add some loops to the maze.
        braid(grid, rnd, 0.7);
        // Entry on the left border, in the top row of rooms. Exit on the right border, in the bottom row.
        grid[1][0] = 'S';
        grid[height - 2][width - 1] = 'E';
        // Collect rooms available for objects.
        List<int[]> rooms = new ArrayList<>();
        for (int y = 1; y < height - 1; y += 2) {
            for (int x = 1; x < width - 1; x += 2) {
                if ((x == 1 && y == 1) || (x == width - 2 && y == height - 2)) {
                    continue;
                }
                rooms.add(new int[]{x, y});
            }
        }
        // Stop if there aren't enough rooms for everything.
        int needed = keyCount + trapCount + enemyCount;
        if (needed > rooms.size()) {
            throw new IllegalArgumentException(
                "Asked for " + needed + " objects, but only " + rooms.size() + " rooms are free.");
        }
        // Shuffle the rooms, then hand them out in order: keys, traps, enemies.
        Collections.shuffle(rooms, rnd);
        int next = place(grid, rooms, 0, keyCount, 'K');
        next = place(grid, rooms, next, trapCount, 'T');
        place(grid, rooms, next, enemyCount, 'M');
        return grid;
    }
    /**
     * Places a symbol in the selected rooms.
     * @param grid   the grid to change
     * @param rooms  the shuffled list of rooms, as x and y pairs
     * @param from   the index of the first room to use
     * @param count  how many rooms to fill
     * @param symbol the character to write, such as K
     * @return the index of the first room after the ones used
     */
    private static int place(char[][] grid, List<int[]> rooms, int from, int count, char symbol) {
        for (int i = 0; i < count; i++) {
            int[] p = rooms.get(from + i);
            grid[p[1]][p[0]] = symbol;
        }
        return from + count;
    }
    /**
     * Opens walls at some dead ends to create loops.
     * @param grid the maze grid
     * @param rnd random number generator
     * @param chance probability of opening a wall
     */
    private static void braid(char[][] grid, Random rnd, double chance) {
        int height = grid.length;
        int width = grid[0].length;
        for (int y = 1; y < height - 1; y += 2) {
            for (int x = 1; x < width - 1; x += 2) {
                // Process only selected dead ends.
                if (openNeighbours(grid, x, y) != 1 || rnd.nextDouble() > chance) {
                    continue;
                }
                // Find walls that connect to another room.
                List<int[]> walls = new ArrayList<>();
                for (int[] d : DIRS) {
                    int wx = x + d[0];
                    int wy = y + d[1];
                    int rx = x + 2 * d[0];
                    int ry = y + 2 * d[1];
                    // The room on the far side of the wall has to be inside the border.
                    boolean insideRooms = rx >= 1 && ry >= 1 && rx < width - 1 && ry < height - 1;
                    if (insideRooms && grid[wy][wx] == '#') {
                        walls.add(new int[]{wx, wy});
                    }
                }
                if (!walls.isEmpty()) {
                    // Open one of those walls at random.
                    int[] w = walls.get(rnd.nextInt(walls.size()));
                    grid[w[1]][w[0]] = '.';
                }
            }
        }
    }
    /**
     * Counts the open sides of a room. Walls and the border count as closed.
     * @param grid the grid to read
     * @param x    the room's column
     * @param y    the room's row
     * @return how many of the four sides are open
     */
    private static int openNeighbours(char[][] grid, int x, int y) {
        int count = 0;
        for (int[] d : DIRS) {
            if (grid[y + d[1]][x + d[0]] == '.') {
                count++;
            }
        }
        return count;
    }
    /**
     * Saves the generated maze as a map file.
     * @param grid the maze grid
     * @param file destination file
     * @throws IOException if the file cannot be written
     */
    public static void save(char[][] grid, Path file) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                sb.append(x).append(',').append(y)
                    .append(" = ").append(codeFor(grid[y][x])).append('\n');
            }
        }
        Files.createDirectories(file.getParent());
        Files.writeString(file, sb.toString());
    }
    /**
     * Converts a maze character into its corresponding cell code.
     * @param c the character used while building the grid
     * @return the number from CellKind
     */
    private static int codeFor(char c) {
        return switch (c) {
            case '#' -> CellKind.WALL.code();
            case 'S' -> CellKind.START.code();
            case 'E' -> CellKind.EXIT.code();
            case 'K' -> CellKind.KEY.code();
            case 'T' -> CellKind.TRAP.code();
            case 'M' -> CellKind.ENEMY.code();
            default -> CellKind.OPEN.code();
        };
    }
    /**
     * Generates and saves the default game maps.
     * @param args not used
     * @throws IOException if the maps cannot be saved
     */
    public static void main(String[] args) throws IOException {
        save(generate(13, 13, 3, 4, 2, 12345L), Path.of("assets/maps/maze_01.properties"));
        save(generate(9, 9, 2, 3, 1, 777L), Path.of("assets/maps/maze_02.properties"));
        System.out.println("Written: maze_01 and maze_02");
    }
}
