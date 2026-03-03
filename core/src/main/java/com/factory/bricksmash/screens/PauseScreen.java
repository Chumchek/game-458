package com.factory.bricksmash.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.factory.bricksmash.Constants;
import com.factory.bricksmash.MainGame;

/** Pause overlay. Holds a reference to the GameScreen so it can be resumed. */
public class PauseScreen implements Screen {

    private final MainGame game;
    private final GameScreen gameScreen; // kept alive for resume
    private SpriteBatch batch;
    private Stage stage;
    private BitmapFont titleFont;
    private BitmapFont btnFont;
    private Texture btnUpTex;
    private Texture btnDownTex;
    private Texture overlayTex;

    public PauseScreen(MainGame game, GameScreen gameScreen) {
        this.game       = game;
        this.gameScreen = gameScreen;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        stage = new Stage(new FitViewport(Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT));
        Gdx.input.setInputProcessor(stage);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(Constants.FONT_SCALE_TITLE);

        btnFont = new BitmapFont();
        btnFont.getData().setScale(Constants.FONT_SCALE_BTN);

        btnUpTex   = MainMenuScreen.createColorTexture(0.15f, 0.15f, 0.45f, 0.9f);
        btnDownTex = MainMenuScreen.createColorTexture(0.3f,  0.3f,  0.7f,  0.9f);
        overlayTex = MainMenuScreen.createColorTexture(0f,    0f,    0f,    0.65f);

        TextButton.TextButtonStyle btnStyle = MainMenuScreen.makeBtnStyle(btnFont, btnUpTex, btnDownTex);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.YELLOW);
        Label titleLabel = new Label("PAUSED", titleStyle);

        TextButton resumeBtn = new TextButton("RESUME", btnStyle);
        TextButton settBtn   = new TextButton("SETTINGS", btnStyle);
        TextButton menuBtn   = new TextButton("MAIN MENU", btnStyle);

        resumeBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(gameScreen);  // resume – do NOT dispose gameScreen
                dispose();
            }
        });
        settBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new SettingsScreen(game, PauseScreen.this));
                dispose();
            }
        });
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
                gameScreen.dispose();  // discard the running game
                dispose();
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(titleLabel).padBottom(40f).row();
        table.add(resumeBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT)
                .padBottom(Constants.BTN_PAD).row();
        table.add(settBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT)
                .padBottom(Constants.BTN_PAD).row();
        table.add(menuBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT).row();

        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        stage.getViewport().apply();
        batch.setProjectionMatrix(stage.getViewport().getCamera().combined);
        batch.begin();
        // Semi-transparent dark overlay
        batch.draw(overlayTex, 0, 0, Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT);
        batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        stage.dispose();
        batch.dispose();
        titleFont.dispose();
        btnFont.dispose();
        btnUpTex.dispose();
        btnDownTex.dispose();
        overlayTex.dispose();
    }
}
