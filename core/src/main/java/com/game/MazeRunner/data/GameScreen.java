package com.game.MazeRunner.data;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
/**
 * @author Maryamkhanim Babayeva (don't commit it)
 * The screen that shows one map and lets the player walk through it.
 * <p>This is a first version. The map name is fixed in {@link #show()}, the keys are
 * fixed in {@link #handleInput()}, and there is no HUD, no lives, and no victory screen yet.
 */
public class GameScreen extends ScreenAdapter {
    /** Share of the window the maze may fill in each direction. 0.9 leaves 5% of margin on each side. */
    private static final float MAZE_SHARE = 0.9f;
    /** Draws every shape on this screen. Freed in dispose(). */
    private final ShapeRenderer shapes = new ShapeRenderer();
    /** Keeps the drawing scaled to the window. Updated in resize(). */
    private final ScreenViewport viewport = new ScreenViewport();
    /** The map being played, checked by MapCatalog before it is stored here. */
    private MazeLayout maze;
    /** Works out where each tile goes and draws walls and markers. */
    private MazeRenderer mazeRenderer;
    /** The player's current room. */
    private Player player;
    /** True after the player reaches the exit. Stops movement. There is no victory screen yet. */
    private boolean escaped;
    /**
     * Loads the map, checks it, and builds the renderer and the player. libGDX calls this
     * when the screen becomes the current screen.
     * <p>Side effect: reads {@code maps/maze_01.properties} from assets. The name is fixed
     * until the map menu passes one in. {@link MapCatalog#load(String)} checks the map, so a
     * broken map stops here.
     * @throws BadFormatException if the map is missing or breaks a validation rule
     */
    @Override
    public void show() {
        maze = MapCatalog.load("maze_01.properties");
        mazeRenderer = new MazeRenderer(maze);
        player = new Player(maze);
    }
    /**
     * Updates the viewport when the window changes size, so the drawing keeps its proportions.
     * @param width the new window width in pixels
     * @param height the new window height in pixels
     */
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
    /**
     * Draws one frame. First it handles the F11 fullscreen toggle and the movement keys,
     * then it draws the maze and the player centred in the window.
     * <p>F11 switches between fullscreen and windowed. Returning to windowed mode always uses
     * a fixed 1024 by 768 window. Slide 14 does not allow a single fixed resolution, so fix
     * this when the team settles window settings.
     * @param delta time since the last frame, in seconds. Not used yet.
     */
    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode(1024, 768);
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }
        handleInput();
        // Clear to the dark background colour before drawing.
        Gdx.gl.glClearColor(
            MazeRenderer.BACKGROUND.r,
            MazeRenderer.BACKGROUND.g,
            MazeRenderer.BACKGROUND.b,
            1f
        );
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        float screenW = viewport.getWorldWidth();
        float screenH = viewport.getWorldHeight();
        // The largest tile that keeps the whole maze inside MAZE_SHARE of the window.
        float tile = mazeRenderer.tileSizeToFit(screenW * MAZE_SHARE, screenH * MAZE_SHARE);
        // Rounded to whole pixels so the grid lines stay crisp.
        float originX = Math.round((screenW - mazeRenderer.pixelWidth(tile)) / 2f);
        float originY = Math.round((screenH - mazeRenderer.pixelHeight(tile)) / 2f);
        mazeRenderer.draw(shapes, originX, originY, tile);
        mazeRenderer.drawPlayer(shapes, originX, originY, tile, player.roomX(), player.roomY());
    }
    /**
     * Moves the player one room for one key press, using fixed keys: arrows or WASD.
     * <p>Only one direction is checked per frame. If several keys go down together, only the
     * first match in the if-chain moves the player. Once the player reaches the exit room of
     * the first exit, {@code escaped} is set, input stops, and "Exit reached!" is printed to
     * the console. That print is temporary.
     */
    private void handleInput() {
        if (escaped) {
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            player.tryMove(-1, 0, maze);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            player.tryMove(1, 0, maze);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            player.tryMove(0, -1, maze);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            player.tryMove(0, 1, maze);
        }
        if (player.isAtExit(maze)) {
            escaped = true;
            System.out.println("Exit reached!");
        }
    }
    /**
     * Frees the GPU resources used by the shape renderer. libGDX calls this when the screen
     * is disposed.
     */
    @Override
    public void dispose() {
        shapes.dispose();
    }
}
