package com.game.MazeRunner.data;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
/**
 * Finds available maps and checks whether they are valid.
 * Invalid maps are also included with their error messages.
 */
public final class MapCatalog {
    /** Folder containing the map files. */
    private static final String MAPS_FOLDER = "maps";
    /**
     * The result of checking one map file.
     * @param fileName the file name, such as maze_01.properties
     * @param valid    true if the map passes every check
     * @param error    the reason it failed, or null if it passed
     */
    public record Entry(String fileName, boolean valid, String error) {
    }
    /** Prevents creating instances of this class. */
    private MapCatalog() {
    }
    /**
     * Returns all map files with their validation results, sorted by name.
     * @return a list of map entries
     */
    public static List<Entry> listMaps() {
        List<Entry> entries = new ArrayList<>();
        FileHandle folder = Gdx.files.internal(MAPS_FOLDER);
        if (!folder.exists()) {
            return entries;
        }
        // list(".properties") returns only the files with that ending.
        for (FileHandle file : folder.list(".properties")) {
            entries.add(checkFile(file));
        }
        // Sorted by name, so the menu order stays the same.
        entries.sort(Comparator.comparing(Entry::fileName));
        return entries;
    }
    /**
     * Loads and validates a map.
     * @param fileName the name of the map file
     * @return the loaded map
     * @throws BadFormatException if the map is invalid or cannot be loaded
     */
    public static MazeLayout load(String fileName) {
        // The reader runs first, so a file it can't parse never reaches the validator.
        MazeLayout maze = new LevelReader().loadAssetMap(fileName);
        MapValidator.validate(maze);
        return maze;
    }
    /** Checks one file. A file that can't be read is marked as failed. */
    private static Entry checkFile(FileHandle file) {
        // TODO: a libGDX error while opening the file isn't caught here, so one bad file can stop the menu.
        try (InputStream in = file.read()) {
            return check(file.name(), in);
        } catch (IOException e) {
            return new Entry(file.name(), false, "Could not read file: " + e.getMessage());
        }
    }
    /**
     *  Checks a map using the provided input stream.
     *  @param fileName the name of the map file
     *  @param in the input stream to read
     *  @return the validation result
     */
    static Entry check(String fileName, InputStream in) {
        try {
            MazeLayout maze = new LevelReader().read(in);
            MapValidator.validate(maze);
            return new Entry(fileName, true, null);
        } catch (BadFormatException e) {
            return new Entry(fileName, false, e.getMessage());
        }
    }
}
