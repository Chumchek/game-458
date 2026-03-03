package com.factory.bricksmash;

public class Constants {

    // --- Viewport ---
    public static final float VIRTUAL_WIDTH  = 800f;
    public static final float VIRTUAL_HEIGHT = 480f;

    // --- Ball ---
    public static final float BALL_DIAMETER     = 14f;
    public static final float BALL_INITIAL_SPEED = 300f;

    // --- Paddle ---
    public static final float PADDLE_WIDTH  = 110f;
    public static final float PADDLE_HEIGHT = 14f;
    public static final float PADDLE_Y      = 30f;   // y of paddle bottom-left corner

    // --- Brick grid ---
    public static final int   BRICK_COLS       = 10;
    public static final int   BRICK_ROWS       = 6;
    public static final float BRICK_WIDTH      = 70f;
    public static final float BRICK_HEIGHT     = 22f;
    public static final float BRICK_PAD_X      = 5f;
    public static final float BRICK_PAD_Y      = 4f;
    // totalGridWidth = COLS*WIDTH + (COLS-1)*PAD_X = 10*70 + 9*5 = 745
    public static final float BRICK_AREA_LEFT  = 27.5f;  // (800 - 745) / 2
    public static final float BRICK_AREA_TOP   = 450f;   // y of top-most brick row top edge

    // --- Brick type IDs ---
    public static final int BRICK_NONE  = 0;
    public static final int BRICK_RED   = 1;  // 1 hit
    public static final int BRICK_BLUE  = 2;  // 2 hits
    public static final int BRICK_GREEN = 3;  // 3 hits
    public static final int BRICK_GOLD  = 4;  // 1 hit, bonus points

    // --- Score per hit ---
    public static final int SCORE_RED   = 10;
    public static final int SCORE_BLUE  = 20;
    public static final int SCORE_GREEN = 30;
    public static final int SCORE_GOLD  = 50;

    // --- Game rules ---
    public static final int INITIAL_LIVES  = 3;
    public static final int TOTAL_LEVELS   = 10;

    // --- Timing ---
    public static final float SPLASH_MIN_DURATION   = 1.5f;
    public static final float RESULT_DELAY_SECONDS  = 2.0f;  // delay before showing result screen

    // --- Asset paths ---
    public static final String ASSET_BG_MENU = "backgrounds/menu_bg.png";

    // --- SharedPreferences keys ---
    public static final String PREFS_NAME          = "BrickSmashPrefs";
    public static final String PREF_HIGH_SCORE     = "highScore";
    public static final String PREF_MUSIC_ON       = "musicOn";
    public static final String PREF_SFX_ON         = "sfxOn";
    public static final String PREF_UNLOCKED_LEVEL = "unlockedLevel";
    public static final String PREF_SCORE_PREFIX   = "lbScore";   // + index 0-9

    // --- Leaderboard ---
    public static final int LEADERBOARD_SIZE = 10;

    // --- UI layout ---
    public static final float BTN_WIDTH  = 300f;
    public static final float BTN_HEIGHT = 60f;
    public static final float BTN_PAD    = 18f;

    // --- Font scales ---
    public static final float FONT_SCALE_TITLE = 3.5f;
    public static final float FONT_SCALE_BTN   = 2.2f;
    public static final float FONT_SCALE_SMALL = 1.6f;
    public static final float FONT_SCALE_HUD   = 1.8f;
}
