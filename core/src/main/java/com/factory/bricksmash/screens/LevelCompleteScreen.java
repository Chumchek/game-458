package com.factory.bricksmash.screens;

import com.badlogic.gdx.Gdx;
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

public class LevelCompleteScreen implements Screen {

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

    public LevelCompleteScreen(MainGame game, int level, int score) {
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

        boolean hasNextLevel = level < Constants.TOTAL_LEVELS;

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.YELLOW);
        Label.LabelStyle infoStyle  = new Label.LabelStyle(infoFont,  Color.WHITE);
        TextButton.TextButtonStyle btnStyle = MainMenuScreen.makeBtnStyle(btnFont, btnUpTex, btnDownTex);

        TextButton nextBtn = hasNextLevel ? new TextButton("NEXT LEVEL", btnStyle) : null;
        TextButton menuBtn = new TextButton("MAIN MENU", btnStyle);

        if (nextBtn != null) {
            nextBtn.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent event, Actor actor) {
                    game.setScreen(new GameScreen(game, level + 1, score));
                    dispose();
                }
            });
        }
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
                dispose();
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(new Label("LEVEL CLEAR!", titleStyle)).padBottom(20f).row();
        table.add(new Label("Level: " + level, infoStyle)).padBottom(8f).row();
        table.add(new Label("Score: " + score, infoStyle)).padBottom(30f).row();

        if (nextBtn != null) {
            table.add(nextBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT)
                    .padBottom(Constants.BTN_PAD).row();
        } else {
            Label.LabelStyle goldStyle = new Label.LabelStyle(infoFont, Color.GOLD);
            table.add(new Label("YOU BEAT ALL LEVELS!", goldStyle)).padBottom(20f).row();
        }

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
