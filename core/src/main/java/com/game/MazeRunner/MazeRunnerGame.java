package com.game.MazeRunner;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.game.MazeRunner.data.GameScreen;

public class MazeRunnerGame extends Game {
    @Override
    public void create() {
        Gdx.graphics.setWindowedMode(1024, 768);
        setScreen(new GameScreen());
    }
}
