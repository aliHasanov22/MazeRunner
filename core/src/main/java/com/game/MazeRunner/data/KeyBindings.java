package com.game.MazeRunner.data;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
/**
 *Stores key bindings for game actions.
 * Bindings are loaded from a properties file and saved in local storage.
 * Missing or invalid keys use their default bindings.
 * TODO: GameScreen still handles keyboard input directly instead of using this class.
 */
public final class KeyBindings {
    /** The actions a key can be bound to. */
    public enum Action { UP, DOWN, LEFT, RIGHT, SPRINT, PAUSE }
    /** The file name in local storage. */
    private static final String LOCAL_FILE = "keybindings.properties";
    /** The key names the file accepts, with the libGDX code for each one. */
    private static final Map<String, Integer> KEY_CODES = Map.ofEntries(
        Map.entry("UP", Input.Keys.UP),
        Map.entry("DOWN", Input.Keys.DOWN),
        Map.entry("LEFT", Input.Keys.LEFT),
        Map.entry("RIGHT", Input.Keys.RIGHT),
        Map.entry("W", Input.Keys.W),
        Map.entry("A", Input.Keys.A),
        Map.entry("S", Input.Keys.S),
        Map.entry("D", Input.Keys.D),
        Map.entry("SHIFT_LEFT", Input.Keys.SHIFT_LEFT),
        Map.entry("ESCAPE", Input.Keys.ESCAPE)
    );
    /** The key name each action uses when nothing else is set. */
    private static final Map<Action, String> DEFAULT_NAMES = Map.of(
        Action.UP, "UP",
        Action.DOWN, "DOWN",
        Action.LEFT, "LEFT",
        Action.RIGHT, "RIGHT",
        Action.SPRINT, "SHIFT_LEFT",
        Action.PAUSE, "ESCAPE"
    );
    /** The key name for each action. Every value is one of the names in KEY_CODES. */
    private final Map<Action, String> names;
    /** Copies the given bindings. */
    private KeyBindings(Map<Action, String> names) {
        this.names = new EnumMap<>(names);
    }
    /**
     * Returns the default bindings: arrow keys to move, Shift to sprint, Escape to pause.
     * @return new bindings with every action set to its default
     */
    public static KeyBindings defaults() {
        return new KeyBindings(DEFAULT_NAMES);
    }
    /**
     * Returns the libGDX key code for the key bound to an action.
     * @param action the action to look up
     * @return the key code, such as Input.Keys.UP
     */
    public int keyFor(Action action) {
        return KEY_CODES.get(names.get(action));
    }
    /**
     *  Reads key bindings from a properties file.
     *  Missing or invalid values keep their default bindings.
     *  The input stream isn't closed here.
     *  @param in the stream to read
     *  @return the loaded bindings
     */
    public static KeyBindings read(InputStream in) {
        Properties props = new Properties();
        try {
            props.load(in);
        } catch (IOException | IllegalArgumentException e) {
            // IllegalArgumentException comes from a bad Unicode escape in the file.
            return defaults();
        }
        Map<Action, String> result = new EnumMap<>(DEFAULT_NAMES);
        for (Action action : Action.values()) {
            String value = props.getProperty(fileKey(action));
            if (value == null) {
                continue;
            }
            // Ignore spaces and letter case in key names.
            String name = value.trim().toUpperCase(Locale.ROOT);
            if (KEY_CODES.containsKey(name)) {
                result.put(action, name);
            }
        }
        return new KeyBindings(result);
    }
    /**
     * Saves the current bindings to a properties file.
     * The output stream isn't closed here.
     * @param out the stream to write to
     * @throws IOException if writing fails
     */
    public void write(OutputStream out) throws IOException {
        Properties props = new Properties();
        for (Action action : Action.values()) {
            props.setProperty(fileKey(action), names.get(action));
        }
        props.store(out, "Key bindings. See KeyBindings for the format.");
    }
    /**
     * Loads saved bindings from local storage.
     * Returns the default bindings if the file doesn't exist or can't be read.
     * TODO: Handle libGDX exceptions that may occur while reading the file.
     * @return the saved bindings, or the defaults
     */
    public static KeyBindings loadFromLocal() {
        FileHandle file = Gdx.files.local(LOCAL_FILE);
        if (!file.exists()) {
            return defaults();
        }
        try (InputStream in = file.read()) {
            return read(in);
        } catch (IOException e) {
            return defaults();
        }
    }
    /**
     *
     * Saves the current bindings to local storage.
     * @throws IOException if the file can't be written
     */
    public void saveToLocal() throws IOException {
        FileHandle file = Gdx.files.local(LOCAL_FILE);
        try (OutputStream out = file.write(false)) {
            write(out);
        }
    }
    /**
     * Returns the name an action uses in the file, such as sprint.
     * @param action the action
     * @return the lowercase name of the action
     */
    private static String fileKey(Action action) {
        return action.name().toLowerCase(Locale.ROOT);
    }
}
