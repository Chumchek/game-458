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

/** Displays the top-10 local high scores stored in SharedPreferences. */
public class LeaderboardScreen implements Screen {

    private final MainGame game;
    private SpriteBatch batch;
    private Stage stage;
    private Texture background;
    private BitmapFont titleFont;
    private BitmapFont rowFont;
    private BitmapFont btnFont;
    private Texture btnUpTex;
    private Texture btnDownTex;

    public LeaderboardScreen(MainGame game) {
        this.game = game;
    }

    /** Reads the top-N scores from preferences and returns them sorted descending. */
    public static int[] loadScores() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int[] scores = new int[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_SCORE_PREFIX + i, 0);
        }
        return scores;
    }

    /** Inserts a new score and saves the top-10 back to preferences. */
    public static void submitScore(int newScore) {
        int[] scores = loadScores();
        // find insertion point
        int insertAt = Constants.LEADERBOARD_SIZE; // no insert by default
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            if (newScore > scores[i]) {
                insertAt = i;
                break;
            }
        }
        if (insertAt < Constants.LEADERBOARD_SIZE) {
            // shift lower scores down
            for (int i = Constants.LEADERBOARD_SIZE - 1; i > insertAt; i--) {
                scores[i] = scores[i - 1];
            }
            scores[insertAt] = newScore;
            Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
            for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
                prefs.putInteger(Constants.PREF_SCORE_PREFIX + i, scores[i]);
            }
            prefs.flush();
        }
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        background = game.assets.get(Constants.ASSET_BG_MENU, Texture.class);

        stage = new Stage(new FitViewport(Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT));
        Gdx.input.setInputProcessor(stage);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(Constants.FONT_SCALE_TITLE);

        rowFont = new BitmapFont();
        rowFont.getData().setScale(Constants.FONT_SCALE_BTN);

        btnFont = new BitmapFont();
        btnFont.getData().setScale(Constants.FONT_SCALE_BTN);

        btnUpTex   = MainMenuScreen.createColorTexture(0.15f, 0.15f, 0.45f, 0.9f);
        btnDownTex = MainMenuScreen.createColorTexture(0.3f,  0.3f,  0.7f,  0.9f);

        int[] scores = loadScores();

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.YELLOW);
        Label.LabelStyle rowStyle   = new Label.LabelStyle(rowFont,   Color.WHITE);
        Label.LabelStyle grayStyle  = new Label.LabelStyle(rowFont,   Color.GRAY);

        TextButton.TextButtonStyle backStyle = MainMenuScreen.makeBtnStyle(btnFont, btnUpTex, btnDownTex);
        TextButton backBtn = new TextButton("BACK", backStyle);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game));
                dispose();
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(new Label("LEADERBOARD", titleStyle)).padBottom(30f).row();

        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            String text = (i + 1) + ".  " + (scores[i] > 0 ? scores[i] : "---");
            Label lbl = new Label(text, scores[i] > 0 ? rowStyle : grayStyle);
            table.add(lbl).padBottom(6f).row();
        }

        table.add(backBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT).padTop(20f).row();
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
        rowFont.dispose();
        btnFont.dispose();
        btnUpTex.dispose();
        btnDownTex.dispose();
    }
}
