package com.game.MazeRunner.data;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * @author Maryamkhanim Babayeva
 * Reads and parses map files into a MazeLayout.
 * Checks the coordinates, cell types, and required cells.
 * MapValidator handles the map's reachability checks.
 */
public class LevelReader {
    /**
     * Loads a map from the game's assets folder.
     * @param fileName the file name, such as maze_01.properties
     * @return the parsed map
     * @throws BadFormatException if the file is missing, can't be read, or breaks a rule
     */
    public MazeLayout loadAssetMap(String fileName) {
        // Maps are in assets/maps. MapCatalog uses the same folder name.
        FileHandle handle = Gdx.files.internal("maps/" + fileName);
        if (!handle.exists()) {
            throw new BadFormatException("Map file not found in assets/maps: " + fileName);
        }
        try (InputStream in = handle.read()) {
            return read(in);
        } catch (IOException e) {
            throw new BadFormatException("Failed to read map file: " + fileName, e);
        }
    }
    /**
     * Reads a map from a file path.
     * @param path the file to read
     * @return the parsed map
     * @throws BadFormatException if the file is missing, can't be read, or breaks a rule
     */
    public MazeLayout readFromPath(Path path) {
        if (!Files.exists(path)) {
            throw new BadFormatException("Map file not found: " + path);
        }
        try (InputStream in = Files.newInputStream(path)) {
            return read(in);
        } catch (IOException e) {
            throw new BadFormatException("Failed to read map file: " + path, e);
        }
    }
    /**
     * Reads a map from a stream. The stream isn't closed here, so whoever opened it closes it.
     * @param input the stream to read, in UTF-8
     * @return the parsed map, with the entry, exits and keys filled in
     * @throws BadFormatException if a line is wrong, a number is invalid, a cell is listed twice or
     *                            not at all, there is more than one entry, or there is no exit
     */
    public MazeLayout read(InputStream input) {
        // Collected while reading. The grid is built at the end, once the size is known.
        Map<MazeLayout.Point, CellKind> cells = new HashMap<>();
        List<MazeLayout.Point> exits = new ArrayList<>();
        List<MazeLayout.Point> keys = new ArrayList<>();
        MazeLayout.Point start = null;
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        int lineNumber = 0;
        try {
            String raw;
            while ((raw = reader.readLine()) != null) {
                lineNumber++;
                // Remove the comment and the spaces around what's left. Skip the line if nothing is left.
                String line = stripComment(raw).trim();
                if (line.isEmpty()) {
                    continue;
                }
                // The left side of the = is the cell. The right side is the type.
                int equals = line.indexOf('=');
                if (equals < 0) {
                    throw new BadFormatException("Line " + lineNumber + ": expected 'x,y = type'.");
                }
                MazeLayout.Point cell = parseCoordinate(line.substring(0, equals).trim(), lineNumber);
                CellKind kind = parseType(line.substring(equals + 1).trim(), lineNumber);
                // A negative number is outside the grid, so reject it here.
                if (cell.x() < 0 || cell.y() < 0) {
                    throw new BadFormatException("Line " + lineNumber + ": coordinates can't be negative.");
                }
                // put() returns the old kind if this cell was already in the map.
                if (cells.put(cell, kind) != null) {
                    throw new BadFormatException("Line " + lineNumber + ": cell " + cell + " is listed twice.");
                }
                // Keep track of the entry, the exits and the keys. A second entry is an error.
                if (kind == CellKind.START) {
                    if (start != null) {
                        throw new BadFormatException("Line " + lineNumber + ": a map needs exactly one entry (type 2).");
                    }
                    start = cell;
                } else if (kind == CellKind.EXIT) {
                    exits.add(cell);
                } else if (kind == CellKind.KEY) {
                    keys.add(cell);
                }
            }
        } catch (IOException e) {
            throw new BadFormatException("Unable to read map stream.", e);
        }
        // These checks need the whole file, so they run after the loop.
        if (cells.isEmpty()) {
            throw new BadFormatException("Map has no cells.");
        }
        if (start == null) {
            throw new BadFormatException("Map is missing an entry (type 2).");
        }
        if (exits.isEmpty()) {
            throw new BadFormatException("Map is missing an exit (type 3).");
        }
        // The size comes from the largest x and y.
        int width = 0;
        int height = 0;
        for (MazeLayout.Point cell : cells.keySet()) {
            width = Math.max(width, cell.x() + 1);
            height = Math.max(height, cell.y() + 1);
        }
        // Build the grid and check for missing cells.
        CellKind[][] grid = new CellKind[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                CellKind kind = cells.get(new MazeLayout.Point(x, y));
                if (kind == null) {
                    throw new BadFormatException("Cell (" + x + "," + y + ") is not listed. Every cell must be listed.");
                }
                grid[y][x] = kind;
            }
        }
        return new MazeLayout(width, height, grid, start, exits, keys);
    }
    /** Removes everything from the first # to the end of the line. */
    private static String stripComment(String line) {
        int hash = line.indexOf('#');
        return hash >= 0 ? line.substring(0, hash) : line;
    }
    /**
     * Parses cell coordinates from the given text.
     * @param text the coordinates in x,y format
     * @param lineNumber the line number in the map file
     * @return the parsed point
     */
    private static MazeLayout.Point parseCoordinate(String text, int lineNumber) {
        String[] parts = text.split(",", -1);
        if (parts.length != 2) {
            throw new BadFormatException("Line " + lineNumber + ": the key must be 'x,y', got '" + text + "'.");
        }
        int x = parseInt(parts[0].trim(), "x", lineNumber);
        int y = parseInt(parts[1].trim(), "y", lineNumber);
        return new MazeLayout.Point(x, y);
    }
    /**
     * Converts a type number into its corresponding CellKind.
     * @param text       the text right of the =, already trimmed
     * @param lineNumber the line the text came from, for error messages
     * @return the matching kind
     */
    private static CellKind parseType(String text, int lineNumber) {
        int code = parseInt(text, "type", lineNumber);
        try {
            return CellKind.fromCode(code);
        } catch (BadFormatException e) {
            throw new BadFormatException("Line " + lineNumber + ": " + e.getMessage(), e);
        }
    }
    /**
     * Parses an integer and reports an error if the value is invalid.
     * @param text       the text to read
     * @param what       the field name, such as x, y or type
     * @param lineNumber the line the text came from, for error messages
     * @return the number
     */
    private static int parseInt(String text, String what, int lineNumber) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new BadFormatException(
                "Line " + lineNumber + ": " + what + " must be a whole number, got '" + text + "'.", e);
        }
    }
}
