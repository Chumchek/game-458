package com.factory.bricksmash.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.factory.bricksmash.Constants;
import com.factory.bricksmash.MainGame;

public class MainMenuScreen implements Screen {

    private final MainGame game;
    private SpriteBatch batch;
    private Stage stage;
    private Texture background;
    private BitmapFont titleFont;
    private BitmapFont btnFont;
    private Texture btnUpTex;
    private Texture btnDownTex;

    public MainMenuScreen(MainGame game) {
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
        titleFont.setColor(Color.YELLOW);

        btnFont = new BitmapFont();
        btnFont.getData().setScale(Constants.FONT_SCALE_BTN);

        btnUpTex   = createColorTexture(0.15f, 0.15f, 0.45f, 0.9f);
        btnDownTex = createColorTexture(0.3f,  0.3f,  0.7f,  0.9f);

        TextButton.TextButtonStyle btnStyle = makeBtnStyle(btnFont, btnUpTex, btnDownTex);

        TextButton playBtn  = new TextButton("PLAY",        btnStyle);
        TextButton settBtn  = new TextButton("SETTINGS",    btnStyle);
        TextButton lbBtn    = new TextButton("LEADERBOARD", btnStyle);

        playBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new LevelSelectScreen(game));
                dispose();
            }
        });
        settBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new SettingsScreen(game, MainMenuScreen.this));
                dispose();
            }
        });
        lbBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new LeaderboardScreen(game));
                dispose();
            }
        });

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.YELLOW);
        Label titleLabel = new Label("BRICK SMASH", titleStyle);

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(titleLabel).padBottom(50f).row();
        table.add(playBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT)
                .padBottom(Constants.BTN_PAD).row();
        table.add(settBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT)
                .padBottom(Constants.BTN_PAD).row();
        table.add(lbBtn).width(Constants.BTN_WIDTH).height(Constants.BTN_HEIGHT).row();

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
        btnFont.dispose();
        btnUpTex.dispose();
        btnDownTex.dispose();
    }

    // --- Helpers ---

    static Texture createColorTexture(float r, float g, float b, float a) {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(r, g, b, a);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    static TextButton.TextButtonStyle makeBtnStyle(BitmapFont font, Texture up, Texture down) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = Color.WHITE;
        style.up   = new TextureRegionDrawable(new TextureRegion(up));
        style.down = new TextureRegionDrawable(new TextureRegion(down));
        style.over = style.down;
        return style;
    }
}
