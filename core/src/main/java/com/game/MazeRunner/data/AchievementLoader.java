package com.game.MazeRunner.data;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.TreeSet;
import java.util.regex.Pattern;
/**
 * Loads achievements from assets/achievements.properties.
 * Each achievement needs an id, a title and an event.
 * IDs can contain lowercase letters, digits and underscores.
 * Event names are checked for format but aren't verified against EventBus.
 */
public final class AchievementLoader {
    /** The file name inside assets. */
    private static final String FILE = "achievements.properties";
    /** The end of a title key. The id is the text before it. */
    private static final String TITLE_SUFFIX = ".title";
    /** The end of an event key. The id is the text before it. */
    private static final String EVENT_SUFFIX = ".event";
    /** Ids are lowercase letters, digits and underscores. */
    private static final Pattern ID = Pattern.compile("[a-z0-9_]+");
    /** Event names start with a capital letter, then capitals, digits or underscores. */
    private static final Pattern EVENT_NAME = Pattern.compile("[A-Z][A-Z0-9_]*");
    /**
     * One achievement, as written in the file.
     * @param id          the short name from the file, such as first_key
     * @param title       the text shown when the achievement unlocks
     * @param unlockEvent the event that unlocks it, such as KEY_COLLECTED
     */
    public record Achievement(String id, String title, String unlockEvent) {
    }
    /** Prevents creating instances of this class. */
    private AchievementLoader() {
    }
    /**
     * Loads achievements from the assets folder.
     * TODO: Handle libGDX errors that may occur while opening the file.
     * @return the achievements, sorted by id
     * @throws BadFormatException if the file is missing or can't be read
     */
    public static List<Achievement> loadAsset() {
        FileHandle handle = Gdx.files.internal(FILE);
        if (!handle.exists()) {
            throw new BadFormatException("Achievements file not found in assets: " + FILE);
        }
        try (InputStream in = handle.read()) {
            return read(in);
        } catch (IOException e) {
            throw new BadFormatException("Failed to read " + FILE, e);
        }
    }
    /**
     * Reads achievements from a stream and validates their contents.
     * An empty file is allowed. The stream isn't closed here.
     * TODO: Handle invalid Unicode escapes.
     * TODO: Duplicate keys are silently overwritten by Properties.
     * @param in the input stream
     * @return the achievements, sorted by id
     * @throws BadFormatException if the file contains invalid achievement data
     */
    public static List<Achievement> read(InputStream in) {
        Properties props = new Properties();
        try {
            props.load(in);
        } catch (IOException e) {
            throw new BadFormatException("Unable to parse achievements stream.", e);
        }
        // Collect achievement ids from the property keys.
        TreeSet<String> ids = new TreeSet<>();
        for (String key : props.stringPropertyNames()) {
            if (key.endsWith(TITLE_SUFFIX)) {
                ids.add(key.substring(0, key.length() - TITLE_SUFFIX.length()));
            } else if (key.endsWith(EVENT_SUFFIX)) {
                ids.add(key.substring(0, key.length() - EVENT_SUFFIX.length()));
            } else {
                throw new BadFormatException("Unknown key '" + key + "'. Keys must end in .title or .event.");
            }
        }
        List<Achievement> result = new ArrayList<>();
        // TreeSet keeps the ids in alphabetical order, so the result is sorted too.
        for (String id : ids) {
            // Check the id format.
            if (!ID.matcher(id).matches()) {
                throw new BadFormatException(
                    "Achievement id '" + id + "' may only use lowercase letters, digits and underscores.");
            }
            // The title has to exist and contain text.
            String title = props.getProperty(id + TITLE_SUFFIX);
            if (title == null || title.isBlank()) {
                throw new BadFormatException("Achievement '" + id + "' needs a non-empty .title.");
            }
            String event = props.getProperty(id + EVENT_SUFFIX);
            if (event == null) {
                throw new BadFormatException("Achievement '" + id + "' needs an .event.");
            }
            // Check the event name format.
            String eventName = event.trim();
            if (!EVENT_NAME.matcher(eventName).matches()) {
                throw new BadFormatException("Achievement '" + id + "' has event '" + eventName
                    + "'. Event names use capital letters, digits and underscores.");
            }
            result.add(new Achievement(id, title.trim(), eventName));
        }
        return List.copyOf(result);
    }
}
