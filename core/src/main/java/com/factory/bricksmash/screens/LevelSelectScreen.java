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

/** Shows a grid of 10 level buttons; locked levels are grayed out. */
public class LevelSelectScreen implements Screen {

    private final MainGame game;
    private SpriteBatch batch;
    private Stage stage;
    private Texture background;
    private BitmapFont titleFont;
    private BitmapFont btnFont;
    private BitmapFont lockedFont;
    private Texture btnUpTex;
    private Texture btnDownTex;
    private Texture btnLockedTex;

    public LevelSelectScreen(MainGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        background = game.assets.get(Constants.ASSET_BG_MENU, Texture.class);

        stage = new Stage(new FitViewport(Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT));
        Gdx.input.setInputProcessor(stage);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(Constants.FONT_SCALE_TITLE);

        btnFont = new BitmapFont();
        btnFont.getData().setScale(Constants.FONT_SCALE_BTN);

        lockedFont = new BitmapFont();
        lockedFont.getData().setScale(Constants.FONT_SCALE_BTN);
        lockedFont.setColor(Color.DARK_GRAY);

        btnUpTex     = MainMenuScreen.createColorTexture(0.15f, 0.15f, 0.45f, 0.9f);
        btnDownTex   = MainMenuScreen.createColorTexture(0.3f,  0.3f,  0.7f,  0.9f);
        btnLockedTex = MainMenuScreen.createColorTexture(0.2f,  0.2f,  0.2f,  0.7f);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int unlockedLevel = prefs.getInteger(Constants.PREF_UNLOCKED_LEVEL, 1);

        TextButton.TextButtonStyle openStyle   = MainMenuScreen.makeBtnStyle(btnFont,    btnUpTex,     btnDownTex);
        TextButton.TextButtonStyle lockedStyle = MainMenuScreen.makeBtnStyle(lockedFont, btnLockedTex, btnLockedTex);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.YELLOW);
        Label title = new Label("SELECT LEVEL", titleStyle);

        Table levelGrid = new Table();
        levelGrid.center();
        for (int i = 0; i < Constants.TOTAL_LEVELS; i++) {
            final int lvl = i + 1;
            boolean locked = lvl > unlockedLevel;
            TextButton btn = new TextButton(locked ? ("" + lvl + " X") : ("" + lvl),
                    locked ? lockedStyle : openStyle);

            if (!locked) {
                btn.addListener(new ChangeListener() {
                    @Override public void changed(ChangeEvent event, Actor actor) {
                        game.selectedLevel = lvl;
                        game.sessionScore  = 0;
                        game.setScreen(new GameScreen(game, lvl, 0));
                        dispose();
                    }
                });
            }

            levelGrid.add(btn).width(120f).height(60f).pad(8f);
            if ((i + 1) % 5 == 0) levelGrid.row();
        }

        TextButton backBtn = new TextButton("BACK", openStyle);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
                dispose();
            }
        });

        Table root = new Table();
        root.setFillParent(true);
        root.center();
        root.add(title).padBottom(30f).row();
        root.add(levelGrid).row();
        root.add(backBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT).padTop(20f).row();

        stage.addActor(root);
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
        btnFont.dispose();
        lockedFont.dispose();
        btnUpTex.dispose();
        btnDownTex.dispose();
        btnLockedTex.dispose();
    }
}
