package com.game.MazeRunner.data;

import com.badlogic.gdx.Input;
import com.game.MazeRunner.data.KeyBindings.Action;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Tests KeyBindings without a running game: reading text, falling back to defaults, and writing
 * and reading back.
 * Saving to and loading from the local file aren't tested here, because they need libGDX running.
 */
class KeyBindingsTest {
    /**
     * Reads bindings from a string, as if it were the contents of the file.
     * @param text the file contents
     * @return the bindings read from the text
     */
    private static KeyBindings read(String text) {
        return KeyBindings.read(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }
    /**
     * Checks the defaults for up, down, sprint and pause. Left and right aren't checked.
     */
    @Test
    void defaultsUseArrowsShiftAndEscape() {
        KeyBindings keys = KeyBindings.defaults();
        assertEquals(Input.Keys.UP, keys.keyFor(Action.UP));
        assertEquals(Input.Keys.DOWN, keys.keyFor(Action.DOWN));
        assertEquals(Input.Keys.SHIFT_LEFT, keys.keyFor(Action.SPRINT));
        assertEquals(Input.Keys.ESCAPE, keys.keyFor(Action.PAUSE));
    }
    /** An empty file has no lines, so up keeps its default. */
    @Test
    void emptyFileGivesDefaults() {
        assertEquals(Input.Keys.UP, read("").keyFor(Action.UP));
    }
    /** A value in the file replaces the default. Here up changes from the arrow key to W. */
    @Test
    void readsCustomValue() {
        assertEquals(Input.Keys.W, read("up = W").keyFor(Action.UP));
    }
    /**
     * Key names ignore case, so "a" is read as A. The action name on the left still has to be
     * lowercase, because Properties keys are case-sensitive. This test doesn't cover that part.
     */
    @Test
    void namesAreCaseInsensitive() {
        assertEquals(Input.Keys.A, read("left = a").keyFor(Action.LEFT));
    }
    /** BANANA isn't a key the game knows, so up keeps its default. */
    @Test
    void unknownKeyNameFallsBackToDefault() {
        assertEquals(Input.Keys.UP, read("up = BANANA").keyFor(Action.UP));
    }
    /** Only up is in the file, so down keeps its default. */
    @Test
    void missingActionUsesDefault() {
        assertEquals(Input.Keys.DOWN, read("up = W").keyFor(Action.DOWN));
    }
    /** jump isn't an action, so that line is skipped and up keeps its default. */
    @Test
    void unknownActionIsIgnored() {
        assertEquals(Input.Keys.UP, read("jump = SPACE").keyFor(Action.UP));
    }
    /**
     * Writes pause and sprint to a stream, then reads them back. This checks that the saved format
     * can be read again. The local file isn't involved.
     * @throws IOException if writing to the stream fails
     */
    @Test
    void writeThenReadKeepsValues() throws IOException {
        KeyBindings original = read("pause = W\nsprint = D");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        original.write(out);
        KeyBindings copy = KeyBindings.read(new ByteArrayInputStream(out.toByteArray()));
        assertEquals(Input.Keys.W, copy.keyFor(Action.PAUSE));
        assertEquals(Input.Keys.D, copy.keyFor(Action.SPRINT));
    }
}
