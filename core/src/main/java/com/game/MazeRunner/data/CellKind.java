package com.game.MazeRunner.data;

/**
 * @author Maryamkhanim Babayeva
 * Represents the types of cells used in a map.
 * Each type has a corresponding number stored in the map file.
 * Key uses code 6, which is also used in the map files and tests.
 */
public enum CellKind {
    /**
     * Walkable floor.
     */
    OPEN(0),
    /**
     * Wall.Blocks movement.
     */
    WALL(1),
    /**
     * Player starting position.
     */
    START(2),
    /** Maze exit.A map needs at least one. */
    EXIT(3),
    /** Trap (TODO: not implemented) . */
    TRAP(4),
    /** Enemy (TODO: not implemented) . */
    ENEMY(5),
    /** Key (TODO: not implemented) . */
    KEY(6);
    private final int code;
    /** Stores the number for this kind. */
    CellKind(int code) {
        this.code = code;
    }
    /**
     * Returns the number this kind has in map files.
     * @return the code, from 0 to 6
     */
    public int code() {
        return code;
    }
    /**
     * Finds the kind that has a given number.
     * @param code the number read from a map file
     * @return the matching kind
     * @throws BadFormatException if no kind has that number
     */
    public static CellKind fromCode(int code) {
        for (CellKind kind : values()) {
            if (kind.code == code) {
                return kind;
            }
        }
        throw new BadFormatException("Unknown cell type " + code + ".");
    }
}
