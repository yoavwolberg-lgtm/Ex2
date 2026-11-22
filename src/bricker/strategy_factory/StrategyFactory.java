package bricker.strategy_factory;

import bricker.brick_strategies.BasicCollisionStrategy;
import bricker.brick_strategies.CollisionStrategy;
import bricker.brick_strategies.ExplodingBrick;
import bricker.brick_strategies.ExtraLife;
import bricker.brick_strategies.ExtraPaddle;
import bricker.brick_strategies.ExtraPucks;
import bricker.gameobjects.Brick;
import danogl.collisions.GameObjectCollection;
import danogl.gui.ImageReader;
import danogl.gui.Sound;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.util.Random;

/**
 * Factory responsible for randomly selecting and creating brick {@link CollisionStrategy}
 * instances according to the game's probability distribution
 * (1/2 basic, 1/8 for each of the 4 special behaviors).
 */
public class StrategyFactory {
    private static final int TOTAL_OUTCOMES = 8;
    private static final int BASIC_STRATEGY_BOUND = 4;
    private static final int EXTRA_PADDLE_CHOICE = 4;
    private static final int EXPLODING_BRICK_CHOICE = 5;
    private static final int EXTRA_PUCKS_CHOICE = 6;
    private static final String PUCK_IMAGE_PATH = "assets/mockBall.png";
    private static final String PADDLE_IMAGE_PATH = "assets/paddle.png";
    private static final String HEART_IMAGE_PATH = "assets/heart.png";
    private static final String BALL_SOUND_PATH = "assets/blop.wav";
    private static final String EXPLOSION_SOUND_PATH = "assets/explosion.wav";

    private final GameObjectCollection gameObjects;
    private final UserInputListener inputListener;
    private final Vector2 windowSize;
    private final Counter bricksRemaining;
    private final Counter livesCounter;
    private final Counter extraPaddleCounter;
    private final Brick[][] bricksGrid;
    private final float ballDiameter;
    private final float ballSpeed;
    private final Vector2 paddleDimensions;
    private final Vector2 heartDimensions;
    private final int maxLives;
    private final String mainPaddleTag;
    private final String projectileTag;
    private final Renderable puckImage;
    private final Renderable paddleImage;
    private final Renderable heartImage;
    private final Sound ballCollisionSound;
    private final Sound explosionSound;
    private final Random random;

    /**
     * Constructs a StrategyFactory with all dependencies needed to create brick collision
     * strategies.
     *
     * @param gameObjects      the game's object collection
     * @param imageReader      reader used to load strategy sprites (puck, paddle, heart)
     * @param soundReader      reader used to load strategy sounds (collision, explosion)
     * @param inputListener    listener for player keyboard input (used by extra paddles)
     * @param windowSize       dimensions of the game window
     * @param bricksRemaining  shared counter tracking remaining bricks
     * @param livesCounter     shared counter tracking remaining player lives
     * @param bricksGrid       2D grid of all bricks (used by exploding bricks)
     * @param ballDiameter     diameter of the regular ball
     * @param ballSpeed        speed of the regular ball and pucks
     * @param paddleDimensions dimensions of the paddle
     * @param heartDimensions  dimensions of the falling heart
     * @param maxLives         maximum number of lives the player can hold
     * @param mainPaddleTag    tag identifying the original player paddle
     * @param projectileTag    tag identifying balls and pucks
     */
    public StrategyFactory(GameObjectCollection gameObjects,
                           ImageReader imageReader,
                           SoundReader soundReader,
                           UserInputListener inputListener,
                           Vector2 windowSize,
                           Counter bricksRemaining,
                           Counter livesCounter,
                           Brick[][] bricksGrid,
                           float ballDiameter,
                           float ballSpeed,
                           Vector2 paddleDimensions,
                           Vector2 heartDimensions,
                           int maxLives,
                           String mainPaddleTag,
                           String projectileTag) {
        this.gameObjects = gameObjects;
        this.inputListener = inputListener;
        this.windowSize = windowSize;
        this.bricksRemaining = bricksRemaining;
        this.livesCounter = livesCounter;
        this.extraPaddleCounter = new Counter(0);
        this.bricksGrid = bricksGrid;
        this.ballDiameter = ballDiameter;
        this.ballSpeed = ballSpeed;
        this.paddleDimensions = paddleDimensions;
        this.heartDimensions = heartDimensions;
        this.maxLives = maxLives;
        this.mainPaddleTag = mainPaddleTag;
        this.projectileTag = projectileTag;
        this.puckImage = imageReader.readImage(PUCK_IMAGE_PATH, true);
        this.paddleImage = imageReader.readImage(PADDLE_IMAGE_PATH, true);
        this.heartImage = imageReader.readImage(HEART_IMAGE_PATH, true);
        this.ballCollisionSound = soundReader.readSound(BALL_SOUND_PATH);
        this.explosionSound = soundReader.readSound(EXPLOSION_SOUND_PATH);
        this.random = new Random();
    }

    /**
     * Randomly chooses and returns a {@link CollisionStrategy}:
     * 1/2 basic, 1/8 extra paddle, 1/8 exploding brick, 1/8 extra pucks, 1/8 extra life.
     *
     * @return a newly created {@code CollisionStrategy} instance
     */
    public CollisionStrategy createStrategy() {
        int choice = random.nextInt(TOTAL_OUTCOMES);
        if (choice < BASIC_STRATEGY_BOUND) {
            return new BasicCollisionStrategy(gameObjects, bricksRemaining);
        }
        if (choice == EXTRA_PADDLE_CHOICE) {
            return new ExtraPaddle(gameObjects, bricksRemaining, paddleImage,
                    paddleDimensions, inputListener, windowSize, extraPaddleCounter,
                    projectileTag);
        }
        if (choice == EXPLODING_BRICK_CHOICE) {
            return new ExplodingBrick(gameObjects, bricksRemaining,
                    bricksGrid, explosionSound);
        }
        if (choice == EXTRA_PUCKS_CHOICE) {
            return new ExtraPucks(gameObjects, bricksRemaining, puckImage,
                    ballCollisionSound, ballDiameter, ballSpeed, windowSize.y(),
                    projectileTag);
        }
        return new ExtraLife(gameObjects, bricksRemaining, heartImage,
                heartDimensions, livesCounter, maxLives, windowSize.y(), mainPaddleTag);
    }
}
