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

public class SettingsScreen implements Screen {

    private final MainGame game;
    private final Screen previousScreen;
    private SpriteBatch batch;
    private Stage stage;
    private Texture background;
    private BitmapFont titleFont;
    private BitmapFont btnFont;
    private Texture btnUpTex;
    private Texture btnDownTex;
    private Texture btnOnTex;

    private boolean musicOn;
    private boolean sfxOn;
    private TextButton musicBtn;
    private TextButton sfxBtn;

    /** previousScreen is shown when the user presses Back (not disposed here). */
    public SettingsScreen(MainGame game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;
    }

    @Override
    public void show() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        musicOn = prefs.getBoolean(Constants.PREF_MUSIC_ON, true);
        sfxOn   = prefs.getBoolean(Constants.PREF_SFX_ON,   true);

        batch = new SpriteBatch();
        background = game.assets.get(Constants.ASSET_BG_MENU, Texture.class);

        stage = new Stage(new FitViewport(Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT));
        Gdx.input.setInputProcessor(stage);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(Constants.FONT_SCALE_TITLE);

        btnFont = new BitmapFont();
        btnFont.getData().setScale(Constants.FONT_SCALE_BTN);

        btnUpTex  = MainMenuScreen.createColorTexture(0.15f, 0.15f, 0.45f, 0.9f);
        btnDownTex = MainMenuScreen.createColorTexture(0.3f,  0.3f,  0.7f,  0.9f);
        btnOnTex  = MainMenuScreen.createColorTexture(0.1f,  0.5f,  0.2f,  0.9f);

        buildUI();
    }

    private void buildUI() {
        stage.clear();

        TextButton.TextButtonStyle offStyle = MainMenuScreen.makeBtnStyle(btnFont, btnUpTex, btnDownTex);
        TextButton.TextButtonStyle onStyle  = MainMenuScreen.makeBtnStyle(btnFont, btnOnTex, btnDownTex);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.YELLOW);
        Label titleLabel = new Label("SETTINGS", titleStyle);

        BitmapFont labelFont = new BitmapFont();
        labelFont.getData().setScale(Constants.FONT_SCALE_BTN);
        Label.LabelStyle labelStyle = new Label.LabelStyle(labelFont, Color.WHITE);

        musicBtn = new TextButton(musicOn ? "MUSIC: ON" : "MUSIC: OFF", musicOn ? onStyle : offStyle);
        sfxBtn   = new TextButton(sfxOn   ? "SFX:   ON" : "SFX:   OFF", sfxOn   ? onStyle : offStyle);

        musicBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                musicOn = !musicOn;
                Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
                prefs.putBoolean(Constants.PREF_MUSIC_ON, musicOn);
                prefs.flush();
                buildUI();
            }
        });
        sfxBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                sfxOn = !sfxOn;
                Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
                prefs.putBoolean(Constants.PREF_SFX_ON, sfxOn);
                prefs.flush();
                buildUI();
            }
        });

        TextButton backBtn = new TextButton("BACK", offStyle);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(previousScreen);
                dispose();
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(titleLabel).padBottom(40f).row();
        table.add(musicBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT)
                .padBottom(Constants.BTN_PAD).row();
        table.add(sfxBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT)
                .padBottom(Constants.BTN_PAD * 2).row();
        table.add(backBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT).row();

        stage.addActor(table);
        Gdx.input.setInputProcessor(stage);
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
        btnUpTex.dispose();
        btnDownTex.dispose();
        btnOnTex.dispose();
    }
}
