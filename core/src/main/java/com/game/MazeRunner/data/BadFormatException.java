package com.game.MazeRunner.data;

/**
 * @author Maryamkhanim Babayeva
 * Thrown when a map file, achievements file, or another value has invalid data.
 * The message should clearly describe the problem.
 */
public class BadFormatException extends RuntimeException {
    /**
     * Creates an exception with a message.
     * @param message the reason, in plain words
     */
    public BadFormatException(String message) {
        super(message);
    }
    /**
     * Creates an exception with a message and its original cause.
     * @param message the reason, in plain words
     * @param cause   the original error
     */
    public BadFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
