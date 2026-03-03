package com.factory.bricksmash.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.factory.bricksmash.Constants;
import com.factory.bricksmash.MainGame;

public class GameOverScreen implements Screen {

    private final MainGame game;
    private final int level;
    private final int score;
    private SpriteBatch batch;
    private Stage stage;
    private Texture background;
    private BitmapFont titleFont;
    private BitmapFont infoFont;
    private BitmapFont btnFont;
    private Texture btnUpTex;
    private Texture btnDownTex;

    public GameOverScreen(MainGame game, int level, int score) {
        this.game  = game;
        this.level = level;
        this.score = score;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        background = game.assets.get(Constants.ASSET_BG_MENU, Texture.class);

        stage = new Stage(new FitViewport(Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT));
        Gdx.input.setInputProcessor(stage);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(Constants.FONT_SCALE_TITLE);

        infoFont = new BitmapFont();
        infoFont.getData().setScale(Constants.FONT_SCALE_BTN);

        btnFont = new BitmapFont();
        btnFont.getData().setScale(Constants.FONT_SCALE_BTN);

        btnUpTex   = MainMenuScreen.createColorTexture(0.15f, 0.15f, 0.45f, 0.9f);
        btnDownTex = MainMenuScreen.createColorTexture(0.3f,  0.3f,  0.7f,  0.9f);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int highScore = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.RED);
        Label.LabelStyle infoStyle  = new Label.LabelStyle(infoFont,  Color.WHITE);
        Label.LabelStyle goldStyle  = new Label.LabelStyle(infoFont,  Color.YELLOW);

        TextButton.TextButtonStyle btnStyle = MainMenuScreen.makeBtnStyle(btnFont, btnUpTex, btnDownTex);

        TextButton retryBtn = new TextButton("RETRY",     btnStyle);
        TextButton menuBtn  = new TextButton("MAIN MENU", btnStyle);

        retryBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new GameScreen(game, level, 0));
                dispose();
            }
        });
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
                dispose();
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(new Label("GAME OVER", titleStyle)).padBottom(30f).row();
        table.add(new Label("SCORE:  " + score, infoStyle)).padBottom(10f).row();
        table.add(new Label("BEST:   " + highScore,
                score >= highScore ? goldStyle : infoStyle)).padBottom(30f).row();
        table.add(retryBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT)
                .padBottom(Constants.BTN_PAD).row();
        table.add(menuBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT).row();

        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.getViewport().apply();
        batch.setProjectionMatrix(stage.getViewport().getCamera().combined);
        batch.begin();
        batch.draw(background, 0, 0, Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT);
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
        infoFont.dispose();
        btnFont.dispose();
        btnUpTex.dispose();
        btnDownTex.dispose();
    }
}
