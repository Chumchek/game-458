package com.factory.bricksmash.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.factory.bricksmash.Constants;
import com.factory.bricksmash.MainGame;

/** Loading screen: waits for AssetManager and transitions to MainMenuScreen. */
public class SplashScreen implements Screen {

    private final MainGame game;
    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;
    private FitViewport viewport;
    private float elapsed;

    public SplashScreen(MainGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT, camera);
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(Constants.FONT_SCALE_BTN);
        elapsed = 0f;
    }

    @Override
    public void render(float delta) {
        elapsed += delta;
        game.assets.update();
        float progress = game.assets.getProgress();

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.15f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Title
        font.getData().setScale(Constants.FONT_SCALE_TITLE);
        font.draw(batch, "BRICK SMASH",
                Constants.VIRTUAL_WIDTH / 2f - 180f,
                Constants.VIRTUAL_HEIGHT / 2f + 60f);

        // Loading bar outline (drawn next frame via font for simplicity)
        font.getData().setScale(Constants.FONT_SCALE_SMALL);
        font.draw(batch,
                "Loading... " + (int)(progress * 100) + "%",
                Constants.VIRTUAL_WIDTH / 2f - 100f,
                Constants.VIRTUAL_HEIGHT / 2f - 20f);

        batch.end();

        boolean assetsReady = game.assets.isFinished();
        boolean minTimeElapsed = elapsed >= Constants.SPLASH_MIN_DURATION;
        if (assetsReady && minTimeElapsed) {
            game.setScreen(new MainMenuScreen(game));
            dispose();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
