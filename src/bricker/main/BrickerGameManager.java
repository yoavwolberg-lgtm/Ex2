package bricker.main;

import bricker.gameobjects.*;
import bricker.strategy_factory.StrategyFactory;
import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.*;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;
import java.util.Random;

/**
 * Bricker-specific extension of {@link GameManager} responsible for initializing the game,
 * creating game objects, and monitoring win/loss conditions each frame.
 */
public class BrickerGameManager extends GameManager {
    private static final float WALL_THICKNESS = 10;
    private static final float PADDLE_DIST_FROM_BOTTOM = 30;
    private static final float BALL_SPEED = 200;
    private static final float BALL_DIAMETER = 20;
    private static final float PADDLE_HEIGHT = 15;
    private static final float PADDLE_WIDTH = 100;
    private static final float BRICK_HEIGHT = 15;
    private static final float BRICK_MIN_WIDTH = 0.1f;
    private static final float BRICK_ROW_DISTANCING = 8;
    private static final float BRICK_COL_DISTANCING = 8;
    private static final float NUMERICAL_DISPLAY_X_POSITION = 20;
    private static final float NUMERICAL_DISPLAY_X_DIMENSION = 20;
    private static final float NUMERICAL_DISPLAY_Y_DIMENSION = 20;
    private static final float FIRST_HEART_X_POSITION = 60;
    private static final float HEART_X_DIMENSION = 20;
    private static final float HEART_Y_DIMENSION = 20;
    private static final float UI_DIST_FROM_BOTTOM = 40;
    private static final int MAX_LIVES = 4;
    private static final String MAIN_PADDLE_TAG = "mainPaddle";
    private static final String WINDOW_TITLE = "Bricker";
    private static final float WINDOW_WIDTH = 700;
    private static final float WINDOW_HEIGHT = 500;
    private static final String BALL_IMAGE_PATH = "assets/ball.png";
    private static final String BALL_SOUND_PATH = "assets/blop.wav";
    private static final String PADDLE_IMAGE_PATH = "assets/paddle.png";
    private static final String BRICK_IMAGE_PATH = "assets/brick.png";
    private static final String BACKGROUND_IMAGE_PATH = "assets/DARK_BG2_small.jpeg";
    private static final String HEART_IMAGE_PATH = "assets/heart.png";
    private static final String PROJECTILE_TAG = "projectile";

    private final int bricksPerRow;
    private final int bricksRowNum;
    private final int initialLives;
    private final Random random;
    private final Vector2 windowSize;
    private Counter livesCounter;
    private Ball ball;
    private WindowController windowController;
    private UserInputListener inputListener;
    private Counter bricksRemaining;

    /**
     * Constructs a new Bricker game manager with the given window and board settings.
     *
     * @param windowTitle      the title displayed on the game window
     * @param windowDimensions the width and height of the game window, in pixels
     * @param bricksPerRow     number of bricks in each row
     * @param bricksRowNum     number of rows of bricks
     * @param initialLives     number of lives the player starts with
     */
    public BrickerGameManager(String windowTitle, Vector2 windowDimensions,
                              int bricksPerRow, int bricksRowNum, int initialLives) {
        super(windowTitle, windowDimensions);
        this.bricksPerRow = bricksPerRow;
        this.bricksRowNum = bricksRowNum;
        this.initialLives = Math.min(initialLives, MAX_LIVES);
        this.windowSize = windowDimensions;
        this.random = new Random();
    }

    /**
     * Initializes a new game: sets the background, walls, ball, paddle, bricks, and life counters.
     *
     * @param imageReader      used to load game sprites
     * @param soundReader      used to load game sound effects
     * @param inputListener    provides keyboard input for moving the paddle and win shortcut
     * @param windowController controls the game window and provides its dimensions
     */
    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener,
                               WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        this.bricksRemaining = new Counter(bricksPerRow * bricksRowNum);
        this.windowController = windowController;
        this.inputListener = inputListener;
        this.livesCounter = new Counter(this.initialLives);

        setBackground(imageReader, windowSize);
        setWalls(windowSize);
        createBall(imageReader, soundReader, windowSize);
        createPaddle(imageReader, inputListener, windowSize);
        createBricks(imageReader, soundReader, inputListener, windowSize);
        createNumericCounter();
        createGraphicCounter(imageReader);
    }

    /**
     * Called once per frame to update game objects and check win/loss conditions.
     *
     * @param deltaTime time, in seconds, since the last frame
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        checkForGameLost();
        checkForGameWon();
    }

    private void checkForGameWon() {
        if (bricksRemaining.value() == 0 || inputListener.isKeyPressed(KeyEvent.VK_W)) {
            String prompt = "You win! Play again?";
            if (windowController.openYesNoDialog(prompt)) {
                windowController.resetGame();
            } else {
                windowController.closeWindow();
            }
        }
    }

    private void checkForGameLost() {
        double ballHeight = ball.getCenter().y();
        if (ballHeight > windowSize.y()) {
            livesCounter.decrement();
            if (livesCounter.value() <= 0) {
                String prompt = "You lose! Play again?";
                if (windowController.openYesNoDialog(prompt)) {
                    windowController.resetGame();
                } else {
                    windowController.closeWindow();
                }
            } else {
                Vector2 windowCenter = this.windowSize.mult(0.5f);
                this.ball.setCenter(windowCenter);
                this.ball.setVelocity(generateBallVelocity());
            }
        }
    }

    private void createBall(ImageReader imageReader,
                            SoundReader soundReader,
                            Vector2 windowSize) {
        Renderable ballImage =
                imageReader.readImage(BALL_IMAGE_PATH, true);
        Sound collisionSound = soundReader.readSound(BALL_SOUND_PATH);
        this.ball = new Ball(Vector2.ZERO,
                new Vector2(BALL_DIAMETER, BALL_DIAMETER),
                ballImage, collisionSound);
        this.ball.setTag(PROJECTILE_TAG);
        this.gameObjects().addGameObject(ball);
        ball.setCenter(windowSize.mult(0.5f));
        ball.setVelocity(generateBallVelocity());
    }

    private Vector2 generateBallVelocity() {
        float dirX = 1;
        float dirY = 1;
        if (random.nextBoolean()) {
            dirX *= -1;
        }
        if (random.nextBoolean()) {
            dirY *= -1;
        }
        return new Vector2(dirX, dirY).normalized().mult(BALL_SPEED);
    }

    private void createPaddle(ImageReader imageReader,
                              UserInputListener inputListener,
                              Vector2 windowSize) {
        Renderable paddleImage =
                imageReader.readImage(PADDLE_IMAGE_PATH, true);
        GameObject paddle =
                new Paddle(Vector2.ZERO,
                        new Vector2(PADDLE_WIDTH, PADDLE_HEIGHT),
                        paddleImage,
                        inputListener,
                        windowSize);
        paddle.setTag(MAIN_PADDLE_TAG);
        this.gameObjects().addGameObject(paddle);
        Vector2 loc =
                new Vector2(windowSize.x() / 2, windowSize.y() - PADDLE_DIST_FROM_BOTTOM);
        paddle.setCenter(loc);
    }

    private void createBricks(ImageReader imageReader,
                              SoundReader soundReader,
                              UserInputListener inputListener,
                              Vector2 windowSize) {
        float horizontalSpacePerBrick =
                (windowSize.x() + BRICK_COL_DISTANCING) / bricksPerRow;

        float brickWidth =
                Math.max(horizontalSpacePerBrick - BRICK_COL_DISTANCING, BRICK_MIN_WIDTH);

        Renderable brickImage =
                imageReader.readImage(BRICK_IMAGE_PATH, false);
        Brick[][] bricksGrid = new Brick[bricksRowNum][bricksPerRow];
        StrategyFactory strategyFactory = new StrategyFactory(
                this.gameObjects(),
                imageReader,
                soundReader,
                inputListener,
                windowSize,
                this.bricksRemaining,
                this.livesCounter,
                bricksGrid,
                BALL_DIAMETER,
                BALL_SPEED,
                new Vector2(PADDLE_WIDTH, PADDLE_HEIGHT),
                new Vector2(HEART_X_DIMENSION, HEART_Y_DIMENSION),
                MAX_LIVES,
                MAIN_PADDLE_TAG,
                PROJECTILE_TAG);

        for (int row = 0; row < bricksRowNum; row++) {
            for (int col = 0; col < bricksPerRow; col++) {
                Brick brick = new Brick(
                        new Vector2(brickWidth, BRICK_HEIGHT),
                        brickImage, row, col,
                        BRICK_ROW_DISTANCING, BRICK_COL_DISTANCING,
                        strategyFactory.createStrategy());
                bricksGrid[row][col] = brick;
                this.gameObjects().addGameObject(brick, Layer.STATIC_OBJECTS);
            }
        }
    }

    private void setBackground(ImageReader imageReader, Vector2 windowSize) {
        Renderable backgroundImage =
                imageReader.readImage(BACKGROUND_IMAGE_PATH, false);
        GameObject background = new GameObject(Vector2.ZERO, windowSize, backgroundImage);
        this.gameObjects().addGameObject(background, Layer.BACKGROUND);
        background.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
    }

    private void setWalls(Vector2 windowSize) {
        GameObject leftWall =
                new GameObject(new Vector2(-WALL_THICKNESS, 0),
                        new Vector2(WALL_THICKNESS, windowSize.y()), null);
        this.gameObjects().addGameObject(leftWall, Layer.STATIC_OBJECTS);

        GameObject rightWall =
                new GameObject(new Vector2(windowSize.x(), 0),
                        new Vector2(WALL_THICKNESS, windowSize.y()), null);
        this.gameObjects().addGameObject(rightWall, Layer.STATIC_OBJECTS);

        GameObject topWall =
                new GameObject(new Vector2(0, -WALL_THICKNESS),
                        new Vector2(windowSize.x(), WALL_THICKNESS), null);
        this.gameObjects().addGameObject(topWall, Layer.STATIC_OBJECTS);
    }

    private void createNumericCounter() {
        NumericLifeCounter numericCounter = new NumericLifeCounter(
                new Vector2(NUMERICAL_DISPLAY_X_POSITION, windowSize.y() - UI_DIST_FROM_BOTTOM),
                new Vector2(NUMERICAL_DISPLAY_X_DIMENSION, NUMERICAL_DISPLAY_Y_DIMENSION),
                this.livesCounter
        );
        this.gameObjects().addGameObject(numericCounter, Layer.UI);
    }

    private void createGraphicCounter(ImageReader imageReader) {
        Renderable heartImage = imageReader.readImage(HEART_IMAGE_PATH, true);

        GraphicLifeCounter graphicCounter = new GraphicLifeCounter(
                new Vector2(FIRST_HEART_X_POSITION, windowSize.y() - UI_DIST_FROM_BOTTOM),
                new Vector2(HEART_X_DIMENSION, HEART_Y_DIMENSION),
                this.gameObjects(),
                heartImage,
                this.livesCounter,
                MAX_LIVES
        );
        this.gameObjects().addGameObject(graphicCounter, Layer.UI);
    }

    /**
     * Entry point for running the Bricker game.
     *
     * @param args optional arguments: {@code [bricksPerRow, bricksRowNum, initialLives]}
     */
    public static void main(String[] args) {
        int bricksPerRow = 8;
        int bricksRowNum = 7;
        int initialLives = 3;
        if (args.length == 3) {
            bricksPerRow = Integer.parseInt(args[0]);
            bricksRowNum = Integer.parseInt(args[1]);
            initialLives = Integer.parseInt(args[2]);
        }
        new BrickerGameManager(WINDOW_TITLE, new Vector2(WINDOW_WIDTH, WINDOW_HEIGHT),
                bricksPerRow, bricksRowNum, initialLives).run();
    }
}
