package bricker.main;

import bricker.brick_strategies.BasicCollisionStrategy;
import bricker.brick_strategies.CollisionStrategy;
import bricker.gameobjects.*;
import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.*;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import danogl.util.Counter;
import java.awt.event.KeyEvent;

import java.util.Random;

/**
 * a bricker specific extension of {@code GameManager}
 */
public class BrickerGameManager extends GameManager {
    private static final float WALL_THICKNESS = 10;
    private static final float PADDLE_DIST_FROM_BOTTOM = 30;
    private static final float BALL_SPEED = 200 ;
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
    private final int bricksPerRow;
    private final int bricksRowNum;
    private final int initialLives;
    private int numLives;
    private Ball ball;
    private final Vector2 windowSize;
    private WindowController windowController;
    private UserInputListener inputListener;
    private NumericLifeCounter numericCounter;
    private GraphicLifeCounter graphicCounter;
    private danogl.util.Counter bricksRemaining;

    /**
     * Constructs a new Bricker game manager with the given window settings.
     *
     * @param windowTitle      the title displayed on the game window
     * @param windowDimensions the width and height of the game window, in pixels
     */
    public BrickerGameManager(String windowTitle, Vector2 windowDimensions,
                              int bricksPerRow, int bricksRowNum , int initialLives) {
        super(windowTitle, windowDimensions);
        this.bricksPerRow = bricksPerRow;
        this.bricksRowNum = bricksRowNum;
        this.initialLives = initialLives;
        this.windowSize = windowDimensions;

    }

    /**
     * Initializes a new game: sets the background, creates the walls,
     * and places the ball and the paddle in the window.
     *
     * @param imageReader      used to load the images of the background, ball and paddle
     * @param soundReader      used to load the ball's collision sound
     * @param inputListener    provides keyboard input for moving the paddle
     * @param windowController controls the game window and provides its dimensions
     */
    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener,
                               WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        //set bricksRemaining in order to know how many bricks are there at any given time to check for win
        this.bricksRemaining = new Counter(bricksPerRow * bricksRowNum);

        //set window controller
        this.windowController = windowController;

        this.numLives = this.initialLives;

        // set background
        setBackground(imageReader, windowSize);

        // set walls
        setWalls(windowSize);

        // creating ball
        createBall(imageReader, soundReader, windowSize);

        //creating paddle
        createPaddle(imageReader, inputListener, windowSize);

        //creating bricks
        createBricks(imageReader, windowSize);

        //creating numeric counter
        createNumericCounter();

        //creating graphic counter
        createGraphicCounter(imageReader);

        //sets input listener
        this.inputListener = inputListener;
    }


    /**
     * Called once per frame. Any logic is put here.
     * Note that the time that passes between subsequent calls to this method is not constant.
     * @param deltaTime The time, in seconds, that passed since the last invocation
     *                  of this method (i.e., since the last frame). This is useful
     *                  for either accumulating the total time that passed since some
     *                  event, or for physics integration (i.e., multiply this by
     *                  the acceleration to get an estimate of the added velocity or
     *                  by the velocity to get an estimate of the difference in position).
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        checkForGameLost();
        checkForGameWon();
    }
    // checks if the game has been won meaning all bricks annihilated or w key pressed;
    private void checkForGameWon() {
        if (bricksRemaining.value() == 0 || inputListener.isKeyPressed(KeyEvent.VK_W)) {
            String prompt =  "You win! Play again?";
            if (windowController.openYesNoDialog(prompt)) {
                windowController.resetGame();
            }
            else {
                windowController.closeWindow();
            }
        }
    }

    // when losing the ball, decreases numLives and checks if game should end.
    private void checkForGameLost() {
        double ballHeight = ball.getCenter().y();
        if (ballHeight > windowSize.y()){
            numLives --;
            // check if out of lives
            if (numLives == 0) {
                String prompt = "You lose! Play again?";
                if (windowController.openYesNoDialog(prompt)) {
                    windowController.resetGame();
                }
                else {
                    windowController.closeWindow();
                }
            }

            // if lives remaining
            if (this.numLives > 0) {
                Vector2 windowCenter = this.windowController.getWindowDimensions().mult(0.5f);
                this.ball.setCenter(windowCenter);
                this.ball.setVelocity(generateBallVelocity());
                numericCounter.updateLives(numLives);
                graphicCounter.updateLives(numLives);
            }
        }
    }

    private void createBall(ImageReader imageReader,
                            SoundReader soundReader,
                            Vector2 windowSize) {
        Renderable ballImage =
                imageReader.readImage("assets/ball.png", true);
        Sound collisionSound = soundReader.readSound("assets/blop.wav");
        this.ball = new Ball(Vector2.ZERO,
                new Vector2(BALL_DIAMETER, BALL_DIAMETER),
                ballImage, collisionSound);
        this.gameObjects().addGameObject(ball);
        ball.setCenter(windowSize.mult(0.5f));
        ball.setVelocity(generateBallVelocity());
    }

    //returns random diagonal direction at BALL_SPEED
    private Vector2 generateBallVelocity() {
        float dirX = 1;
        float dirY = 1;
        Random rand = new Random();
        if (rand.nextBoolean()) {
            dirX *= -1;
        }
        if (rand.nextBoolean()) {
            dirY *= -1;
        }
        return new Vector2(dirX, dirY).normalized().mult(BALL_SPEED);
    }

    private void createPaddle(ImageReader imageReader,
                              UserInputListener inputListener,
                              Vector2 windowSize) {
        Renderable paddleImage =
                imageReader.readImage("assets/paddle.png", true);
        GameObject paddle =
                new Paddle(Vector2.ZERO,
                        new Vector2(PADDLE_WIDTH, PADDLE_HEIGHT),
                        paddleImage,
                        inputListener,
                        windowSize);
        this.gameObjects().addGameObject(paddle);
        Vector2 loc =
                new Vector2(windowSize.x() / 2, windowSize.y() - PADDLE_DIST_FROM_BOTTOM);
        paddle.setCenter(loc);
    }

    private void createBricks(ImageReader imageReader, Vector2 windowSize) {
        //brick+space from next brick
        float horizontalSpacePerBrick =
                (windowSize.x() + BRICK_COL_DISTANCING) / bricksPerRow;

        float brickWidth =
                Math.max(horizontalSpacePerBrick - BRICK_COL_DISTANCING, BRICK_MIN_WIDTH);

        Renderable brickImage =
                imageReader.readImage("assets/brick.png", false);
        CollisionStrategy basicStrategy =
                new BasicCollisionStrategy(this.gameObjects(), this.bricksRemaining);
        for (int row = 0; row < bricksRowNum; row++) {
            for (int col = 0; col < bricksPerRow; col++) {
                GameObject brick =
                        new Brick(new Vector2(brickWidth, BRICK_HEIGHT),
                                brickImage, row, col,
                                BRICK_ROW_DISTANCING, BRICK_COL_DISTANCING,
                                basicStrategy);
                this.gameObjects().addGameObject(brick, Layer.STATIC_OBJECTS);
            }
        }
    }

    private void setBackground(ImageReader imageReader, Vector2 windowSize) {
        Renderable backgroundImage =
                imageReader.readImage("assets/DARK_BG2_small.jpeg", false);
        GameObject background = new GameObject(Vector2.ZERO, windowSize, backgroundImage);
        this.gameObjects().addGameObject(background, Layer.BACKGROUND);
        background.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);//irrelevant for this game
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
        this.numericCounter = new NumericLifeCounter(
                new Vector2(NUMERICAL_DISPLAY_X_POSITION, windowSize.y() - 40),
                new Vector2(NUMERICAL_DISPLAY_X_DIMENSION, NUMERICAL_DISPLAY_Y_DIMENSION),
                this.initialLives
        );
        this.gameObjects().addGameObject(this.numericCounter, Layer.UI);
    }

    private void createGraphicCounter(ImageReader imageReader) {
        Renderable heartImage = imageReader.readImage("assets/heart.png", true);

        this.graphicCounter = new GraphicLifeCounter(
                new Vector2(FIRST_HEART_X_POSITION, windowSize.y() - 40),
                new Vector2(HEART_X_DIMENSION, HEART_Y_DIMENSION),
                this.gameObjects(),
                heartImage,
                this.initialLives
        );
        this.gameObjects().addGameObject(this.graphicCounter, Layer.UI);
    }

    public static void main(String[] args) {
        int bricksPerRow = 3;
        int bricksRowNum = 4;
        int initialLives = 3;
        if (args.length == 3) {
            bricksPerRow = Integer.parseInt(args[0]);
            bricksRowNum = Integer.parseInt(args[1]);
            initialLives = Integer.parseInt(args[2]);
        }
        new BrickerGameManager("title", new Vector2(700, 500),
                bricksPerRow, bricksRowNum , initialLives).run();
    }
}
