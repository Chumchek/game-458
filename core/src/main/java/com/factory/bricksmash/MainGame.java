package com.factory.bricksmash;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.factory.bricksmash.screens.SplashScreen;

/** Main application entry point shared by all platforms. */
public class MainGame extends Game {

    public AssetManager assets;

    /** Level chosen from LevelSelectScreen (1-based). */
    public int selectedLevel = 1;

    /** Accumulated score carried across levels within one play session. */
    public int sessionScore = 0;

    /** Reference to the active GameScreen so PauseScreen can resume it. */
    public com.factory.bricksmash.screens.GameScreen activeGameScreen;

    @Override
    public void create() {
        assets = new AssetManager();
        assets.load(Constants.ASSET_BG_MENU, Texture.class);
        setScreen(new SplashScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose();
        assets.dispose();
    }
}
