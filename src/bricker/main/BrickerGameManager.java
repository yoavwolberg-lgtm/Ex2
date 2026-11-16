package bricker.main;

import bricker.brick_strategies.BasicCollisionStrategy;
import bricker.brick_strategies.BrickAnnihilator;
import bricker.gameobjects.Brick;
import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.*;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import bricker.gameobjects.Ball;
import bricker.gameobjects.Paddle;

import java.util.Random;

/**
 * a bricker specific extension of {@code GameManager}
 */
public class BrickerGameManager extends GameManager implements BrickAnnihilator {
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
    private final int bricksPerRow;
    private final int bricksRowNum;

    /**
     * Constructs a new Bricker game manager with the given window settings.
     *
     * @param windowTitle      the title displayed on the game window
     * @param windowDimensions the width and height of the game window, in pixels
     */
    public BrickerGameManager(String windowTitle, Vector2 windowDimensions,
                              int bricksPerRow, int bricksRowNum) {
        super(windowTitle, windowDimensions);
        this.bricksPerRow = bricksPerRow;
        this.bricksRowNum = bricksRowNum;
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

        Vector2 windowSize = windowController.getWindowDimensions();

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
    }

    /**
     * removes the brick and updates the brick number.
     *
     * @param brick the brick to remove
     */
    @Override
    public void annihilate(Brick brick) {
        gameObjects().removeGameObject(brick, Layer.STATIC_OBJECTS);
    }

    private void createBall(ImageReader imageReader,
                            SoundReader soundReader,
                            Vector2 windowSize) {
        Renderable ballImage =
                imageReader.readImage("assets/ball.png", true);
        Sound collisionSound = soundReader.readSound("assets/blop.wav");
        GameObject ball = new Ball(Vector2.ZERO,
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
        for (int row = 0; row < bricksRowNum; row++) {
            for (int col = 0; col < bricksPerRow; col++) {
                GameObject brick =
                        new Brick(new Vector2(brickWidth, BRICK_HEIGHT),
                                brickImage, row, col,
                                BRICK_ROW_DISTANCING, BRICK_COL_DISTANCING,
                                new BasicCollisionStrategy(this));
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

    public static void main(String[] args) {
        int bricksPerRow = 8;
        int bricksRowNum = 7;
        if (args.length == 2) {
            bricksPerRow = Integer.parseInt(args[0]);
            bricksRowNum = Integer.parseInt(args[1]);
        }
        new BrickerGameManager("title", new Vector2(700, 500),
                bricksPerRow, bricksRowNum).run();
    }
}
