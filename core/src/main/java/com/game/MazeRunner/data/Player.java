package com.game.MazeRunner.data;

public final class Player {

    private int roomX;
    private int roomY;

    public Player(MazeLayout maze) {
        roomX = roomIndex(maze.start().x(), maze.width() / 2);
        roomY = roomIndex(maze.start().y(), maze.height() / 2);
    }

    public int roomX() {
        return roomX;
    }

    public int roomY() {
        return roomY;
    }

    /** Moves one room if no wall blocks the way. dx and dy are -1, 0 or 1. */
    public boolean tryMove(int dx, int dy, MazeLayout maze) {
        int roomCols = maze.width() / 2;
        int roomRows = maze.height() / 2;
        int nx = roomX + dx;
        int ny = roomY + dy;
        if (nx < 0 || ny < 0 || nx >= roomCols || ny >= roomRows) {
            return false;
        }
        // The wall between two rooms sits halfway between them in the grid
        int wallX = 2 * roomX + 1 + dx;
        int wallY = 2 * roomY + 1 + dy;
        if (maze.cellAt(wallX, wallY) == CellKind.WALL) {
            return false;
        }
        roomX = nx;
        roomY = ny;
        return true;
    }

    public boolean isAtExit(MazeLayout maze) {
        return roomX == roomIndex(maze.exit().x(), maze.width() / 2)
            && roomY == roomIndex(maze.exit().y(), maze.height() / 2);
    }

    private static int roomIndex(int gridCoord, int roomCount) {
        return Math.min(gridCoord / 2, roomCount - 1);
    }
}
