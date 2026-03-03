package com.factory.bricksmash.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.factory.bricksmash.Constants;
import com.factory.bricksmash.LevelData;
import com.factory.bricksmash.MainGame;

/** Core gameplay screen: ball, paddle, bricks. */
public class GameScreen implements Screen {

    // States
    private enum GameState { READY, PLAYING, PAUSED, TRANSITIONING }

    private final MainGame game;
    private final int level;
    private int score;

    // Rendering
    private OrthographicCamera camera;
    private FitViewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shape;
    private BitmapFont hudFont;
    private Stage stage;

    // Paddle/ball
    private float paddleX;
    private float ballX, ballY;
    private float ballVX, ballVY;
    private boolean ballLaunched;

    // Bricks: [row][col] = remaining health; 0 = destroyed
    private int[][] brickHealth;
    private int[][] brickType;   // original type for color/score lookup
    private int bricksRemaining;

    // Lives
    private int lives;

    // State machine
    private GameState state;
    private float transitionTimer;

    // HUD textures (created via Pixmap, not files)
    private com.badlogic.gdx.graphics.Texture btnUpTex;
    private com.badlogic.gdx.graphics.Texture btnDownTex;
    private BitmapFont btnFont;

    public GameScreen(MainGame game, int level, int initialScore) {
        this.game  = game;
        this.level = level;
        this.score = initialScore;
        this.lives = Constants.INITIAL_LIVES;
    }

    // -------------------------------------------------------------------------
    // Screen lifecycle
    // -------------------------------------------------------------------------

    @Override
    public void show() {
        camera   = new OrthographicCamera();
        viewport = new FitViewport(Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT, camera);
        batch    = new SpriteBatch();
        shape    = new ShapeRenderer();

        hudFont = new BitmapFont();
        hudFont.getData().setScale(Constants.FONT_SCALE_HUD);
        hudFont.setColor(Color.WHITE);

        btnFont = new BitmapFont();
        btnFont.getData().setScale(1.8f);

        btnUpTex   = MainMenuScreen.createColorTexture(0.5f, 0.1f, 0.1f, 0.85f);
        btnDownTex = MainMenuScreen.createColorTexture(0.8f, 0.2f, 0.2f, 0.9f);

        stage = new Stage(new FitViewport(Constants.VIRTUAL_WIDTH, Constants.VIRTUAL_HEIGHT));

        TextButton pauseBtn = new TextButton("PAUSE", MainMenuScreen.makeBtnStyle(btnFont, btnUpTex, btnDownTex));
        pauseBtn.setSize(100f, 36f);
        pauseBtn.setPosition(Constants.VIRTUAL_WIDTH - 110f, Constants.VIRTUAL_HEIGHT - 44f);
        pauseBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (state == GameState.PLAYING || state == GameState.READY) {
                    game.activeGameScreen = GameScreen.this;
                    game.setScreen(new PauseScreen(game, GameScreen.this));
                }
            }
        });
        stage.addActor(pauseBtn);
        Gdx.input.setInputProcessor(stage);

        initLevel();
        game.activeGameScreen = this;
    }

    private void initLevel() {
        int[][] data = LevelData.getLevel(level);
        brickHealth = new int[Constants.BRICK_ROWS][Constants.BRICK_COLS];
        brickType   = new int[Constants.BRICK_ROWS][Constants.BRICK_COLS];
        bricksRemaining = 0;

        for (int r = 0; r < Constants.BRICK_ROWS; r++) {
            for (int c = 0; c < Constants.BRICK_COLS; c++) {
                int type = data[r][c];
                brickType[r][c]   = type;
                brickHealth[r][c] = initialHealth(type);
                if (type != Constants.BRICK_NONE) bricksRemaining++;
            }
        }

        resetBall();
        transitionTimer = 0f;
        state = GameState.READY;
    }

    private void resetBall() {
        paddleX = (Constants.VIRTUAL_WIDTH - Constants.PADDLE_WIDTH) / 2f;
        ballX   = paddleX + (Constants.PADDLE_WIDTH  - Constants.BALL_DIAMETER) / 2f;
        ballY   = Constants.PADDLE_Y + Constants.PADDLE_HEIGHT + 1f;
        ballVX  = 0f;
        ballVY  = 0f;
        ballLaunched = false;
    }

    // -------------------------------------------------------------------------
    // Render / update
    // -------------------------------------------------------------------------

    @Override
    public void render(float delta) {
        update(delta);
        draw();
        stage.act(delta);
        stage.draw();
    }

    private void update(float delta) {
        // Back-button / escape → pause
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACK) ||
                Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (state == GameState.PLAYING || state == GameState.READY) {
                game.activeGameScreen = this;
                game.setScreen(new PauseScreen(game, this));
                return;
            }
        }

        if (state == GameState.TRANSITIONING) {
            transitionTimer += delta;
            if (transitionTimer >= Constants.RESULT_DELAY_SECONDS) {
                performTransition();
            }
            return;
        }

        if (state != GameState.READY && state != GameState.PLAYING) return;

        handleInput();
        if (ballLaunched) moveBall(delta);
    }

    private void handleInput() {
        if (!Gdx.input.isTouched()) return;

        // Unproject touch → world coordinates
        Vector2 touch = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        paddleX = touch.x - Constants.PADDLE_WIDTH / 2f;
        paddleX = MathUtils.clamp(paddleX, 0f, Constants.VIRTUAL_WIDTH - Constants.PADDLE_WIDTH);

        if (!ballLaunched && state == GameState.READY) {
            launchBall();
        }

        if (!ballLaunched) {
            ballX = paddleX + (Constants.PADDLE_WIDTH - Constants.BALL_DIAMETER) / 2f;
        }
    }

    private void launchBall() {
        ballLaunched = true;
        state        = GameState.PLAYING;
        // Launch slightly to the right and steeply upward
        ballVX =  Constants.BALL_INITIAL_SPEED * 0.35f;
        ballVY =  Constants.BALL_INITIAL_SPEED;
    }

    private void moveBall(float delta) {
        ballX += ballVX * delta;
        ballY += ballVY * delta;

        // --- Wall collisions ---
        if (ballX <= 0f) {
            ballX  = 0f;
            ballVX = Math.abs(ballVX);
        }
        if (ballX + Constants.BALL_DIAMETER >= Constants.VIRTUAL_WIDTH) {
            ballX  = Constants.VIRTUAL_WIDTH - Constants.BALL_DIAMETER;
            ballVX = -Math.abs(ballVX);
        }
        if (ballY + Constants.BALL_DIAMETER >= Constants.VIRTUAL_HEIGHT) {
            ballY  = Constants.VIRTUAL_HEIGHT - Constants.BALL_DIAMETER;
            ballVY = -Math.abs(ballVY);
        }

        // --- Ball lost (below screen) ---
        if (ballY < -Constants.BALL_DIAMETER * 2) {
            lives--;
            Gdx.app.log("GameScreen", "Ball lost. Lives remaining: " + lives);
            if (lives <= 0) {
                beginTransition(false);
            } else {
                resetBall();
            }
            return;
        }

        // --- Paddle collision ---
        float paddleTop = Constants.PADDLE_Y + Constants.PADDLE_HEIGHT;
        if (ballVY < 0
                && ballY <= paddleTop
                && ballY + Constants.BALL_DIAMETER >= Constants.PADDLE_Y
                && ballX + Constants.BALL_DIAMETER >= paddleX
                && ballX <= paddleX + Constants.PADDLE_WIDTH) {

            float hitFrac = MathUtils.clamp(
                    (ballX + Constants.BALL_DIAMETER / 2f - paddleX) / Constants.PADDLE_WIDTH,
                    0.05f, 0.95f);
            float angleDeg = (hitFrac - 0.5f) * 150f;  // -75° .. +75° from vertical
            float speed    = (float) Math.sqrt(ballVX * ballVX + ballVY * ballVY);
            ballVX = speed * MathUtils.sinDeg(angleDeg);
            ballVY = Math.abs(speed * MathUtils.cosDeg(angleDeg));
            ballY  = paddleTop + 0.5f;
        }

        // --- Brick collisions ---
        checkBrickCollisions();

        // --- Level complete? ---
        if (bricksRemaining <= 0) {
            beginTransition(true);
        }
    }

    private void checkBrickCollisions() {
        for (int r = 0; r < Constants.BRICK_ROWS; r++) {
            for (int c = 0; c < Constants.BRICK_COLS; c++) {
                if (brickHealth[r][c] <= 0) continue;

                float bx = Constants.BRICK_AREA_LEFT + c * (Constants.BRICK_WIDTH + Constants.BRICK_PAD_X);
                float by = Constants.BRICK_AREA_TOP - Constants.BRICK_HEIGHT
                        - r * (Constants.BRICK_HEIGHT + Constants.BRICK_PAD_Y);

                // AABB overlap test
                if (ballX + Constants.BALL_DIAMETER <= bx) continue;
                if (ballX >= bx + Constants.BRICK_WIDTH)  continue;
                if (ballY + Constants.BALL_DIAMETER <= by) continue;
                if (ballY >= by + Constants.BRICK_HEIGHT)  continue;

                // Determine dominant overlap axis for bounce direction
                float overlapL = (ballX + Constants.BALL_DIAMETER) - bx;
                float overlapR = (bx + Constants.BRICK_WIDTH) - ballX;
                float overlapT = (ballY + Constants.BALL_DIAMETER) - by;
                float overlapB = (by + Constants.BRICK_HEIGHT) - ballY;

                float minH = Math.min(overlapL, overlapR);
                float minV = Math.min(overlapT, overlapB);

                if (minH < minV) {
                    ballVX = (overlapL < overlapR) ? -Math.abs(ballVX) : Math.abs(ballVX);
                    ballX  = (overlapL < overlapR) ? (bx - Constants.BALL_DIAMETER) : (bx + Constants.BRICK_WIDTH);
                } else {
                    ballVY = (overlapT < overlapB) ? -Math.abs(ballVY) : Math.abs(ballVY);
                    ballY  = (overlapT < overlapB) ? (by - Constants.BALL_DIAMETER) : (by + Constants.BRICK_HEIGHT);
                }

                // Damage brick
                brickHealth[r][c]--;
                score += scoreFor(brickType[r][c]);
                if (brickHealth[r][c] <= 0) {
                    bricksRemaining--;
                    Gdx.app.log("GameScreen", "Brick destroyed. Remaining: " + bricksRemaining);
                }
                return; // one brick per frame
            }
        }
    }

    private void beginTransition(boolean levelComplete) {
        state = GameState.TRANSITIONING;
        transitionTimer = 0f;
        // store result in a flag
        this.transitionWin = levelComplete;

        // Update high score immediately
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int hi = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        if (score > hi) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, score);
            prefs.flush();
        }
        if (levelComplete) {
            // Unlock next level
            int unlocked = prefs.getInteger(Constants.PREF_UNLOCKED_LEVEL, 1);
            if (level >= unlocked && level < Constants.TOTAL_LEVELS) {
                prefs.putInteger(Constants.PREF_UNLOCKED_LEVEL, level + 1);
                prefs.flush();
            }
        } else {
            LeaderboardScreen.submitScore(score);
        }
    }

    private boolean transitionWin = false;

    private void performTransition() {
        if (transitionWin) {
            game.setScreen(new LevelCompleteScreen(game, level, score));
        } else {
            game.setScreen(new GameOverScreen(game, level, score));
        }
        dispose();
    }

    // -------------------------------------------------------------------------
    // Draw
    // -------------------------------------------------------------------------

    private void draw() {
        Gdx.gl.glClearColor(0.04f, 0.04f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        camera.update();

        // --- Bricks ---
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shape.setProjectionMatrix(camera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);

        for (int r = 0; r < Constants.BRICK_ROWS; r++) {
            for (int c = 0; c < Constants.BRICK_COLS; c++) {
                if (brickHealth[r][c] <= 0) continue;
                float bx = Constants.BRICK_AREA_LEFT + c * (Constants.BRICK_WIDTH + Constants.BRICK_PAD_X);
                float by = Constants.BRICK_AREA_TOP - Constants.BRICK_HEIGHT
                        - r * (Constants.BRICK_HEIGHT + Constants.BRICK_PAD_Y);

                float healthFrac = (float) brickHealth[r][c] / initialHealth(brickType[r][c]);
                Color base = brickColor(brickType[r][c]);
                shape.setColor(base.r * healthFrac + 0.1f, base.g * healthFrac + 0.1f,
                        base.b * healthFrac + 0.1f, 1f);
                shape.rect(bx + 1f, by + 1f, Constants.BRICK_WIDTH - 2f, Constants.BRICK_HEIGHT - 2f);
            }
        }

        // --- Paddle ---
        shape.setColor(0.3f, 0.6f, 1.0f, 1f);
        shape.rect(paddleX, Constants.PADDLE_Y, Constants.PADDLE_WIDTH, Constants.PADDLE_HEIGHT);

        // --- Ball ---
        shape.setColor(1f, 1f, 0.3f, 1f);
        float cx = ballX + Constants.BALL_DIAMETER / 2f;
        float cy = ballY + Constants.BALL_DIAMETER / 2f;
        shape.circle(cx, cy, Constants.BALL_DIAMETER / 2f, 16);

        shape.end();

        // --- HUD text ---
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        hudFont.draw(batch, "LVL " + level, 10f, Constants.VIRTUAL_HEIGHT - 6f);
        hudFont.draw(batch, "SCORE " + score,
                Constants.VIRTUAL_WIDTH / 2f - 70f, Constants.VIRTUAL_HEIGHT - 6f);
        for (int i = 0; i < lives; i++) {
            hudFont.draw(batch, "♥", 10f + i * 28f, 20f);
        }

        // Overlay messages
        if (state == GameState.READY) {
            hudFont.getData().setScale(2.5f);
            hudFont.draw(batch, "TAP TO LAUNCH",
                    Constants.VIRTUAL_WIDTH / 2f - 130f, Constants.VIRTUAL_HEIGHT / 2f - 20f);
            hudFont.getData().setScale(Constants.FONT_SCALE_HUD);
        }
        if (state == GameState.TRANSITIONING) {
            hudFont.getData().setScale(2.5f);
            String msg = transitionWin ? "LEVEL CLEAR!" : "GAME OVER";
            hudFont.draw(batch, msg,
                    Constants.VIRTUAL_WIDTH / 2f - 120f, Constants.VIRTUAL_HEIGHT / 2f - 20f);
            hudFont.getData().setScale(Constants.FONT_SCALE_HUD);
        }

        batch.end();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static int initialHealth(int type) {
        switch (type) {
            case Constants.BRICK_RED:   return 1;
            case Constants.BRICK_BLUE:  return 2;
            case Constants.BRICK_GREEN: return 3;
            case Constants.BRICK_GOLD:  return 1;
            default: return 0;
        }
    }

    private static int scoreFor(int type) {
        switch (type) {
            case Constants.BRICK_RED:   return Constants.SCORE_RED;
            case Constants.BRICK_BLUE:  return Constants.SCORE_BLUE;
            case Constants.BRICK_GREEN: return Constants.SCORE_GREEN;
            case Constants.BRICK_GOLD:  return Constants.SCORE_GOLD;
            default: return 0;
        }
    }

    private static Color brickColor(int type) {
        switch (type) {
            case Constants.BRICK_RED:   return new Color(0.9f, 0.2f, 0.2f, 1f);
            case Constants.BRICK_BLUE:  return new Color(0.2f, 0.3f, 0.9f, 1f);
            case Constants.BRICK_GREEN: return new Color(0.1f, 0.8f, 0.2f, 1f);
            case Constants.BRICK_GOLD:  return new Color(1.0f, 0.8f, 0.1f, 1f);
            default:                    return Color.GRAY;
        }
    }

    // -------------------------------------------------------------------------
    // Remaining Screen methods
    // -------------------------------------------------------------------------

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause()  {}
    @Override public void resume() { Gdx.input.setInputProcessor(stage); }
    @Override public void hide()   {}

    @Override
    public void dispose() {
        if (game.activeGameScreen == this) game.activeGameScreen = null;
        stage.dispose();
        batch.dispose();
        shape.dispose();
        hudFont.dispose();
        btnFont.dispose();
        btnUpTex.dispose();
        btnDownTex.dispose();
    }

    // Expose current score so LevelCompleteScreen can carry it forward
    public int getScore() { return score; }
}
