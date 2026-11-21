package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import bricker.gameobjects.FallingHeart;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

/**
 * Collision strategy that drops a falling heart from the center of the broken brick.
 */
public class ExtraLife extends BasicCollisionStrategy {
    private static final float HEART_FALL_SPEED = 100f;

    private final Renderable heartImage;
    private final Vector2 heartDimensions;
    private final Counter livesCounter;
    private final int maxLives;
    private final float windowHeight;
    private final String mainPaddleTag;

    /**
     * Constructs an extra-life collision strategy.
     *
     * @param gameObjects     the collection of game objects in the game
     * @param bricksRemaining counter tracking the remaining bricks
     * @param heartImage      sprite for the falling heart
     * @param heartDimensions dimensions of the falling heart (matching UI hearts)
     * @param livesCounter    shared player lives counter
     * @param maxLives        maximum allowed player lives
     * @param windowHeight    height of the game window
     * @param mainPaddleTag   tag identifying the original player paddle
     */
    public ExtraLife(GameObjectCollection gameObjects,
                     Counter bricksRemaining,
                     Renderable heartImage,
                     Vector2 heartDimensions,
                     Counter livesCounter,
                     int maxLives,
                     float windowHeight,
                     String mainPaddleTag) {
        super(gameObjects, bricksRemaining);
        this.heartImage = heartImage;
        this.heartDimensions = heartDimensions;
        this.livesCounter = livesCounter;
        this.maxLives = maxLives;
        this.windowHeight = windowHeight;
        this.mainPaddleTag = mainPaddleTag;
    }

    /**
     * Removes the brick and spawns a falling heart moving straight down from its center.
     *
     * @param brick the brick being hit
     * @param other the object hitting the brick
     */
    @Override
    public void onCollision(Brick brick, GameObject other) {
        if (!removeBrick(brick)) {
            return;
        }
        FallingHeart heart = new FallingHeart(
                Vector2.ZERO, heartDimensions, heartImage,
                getGameObjects(), livesCounter, maxLives,
                windowHeight, mainPaddleTag);
        heart.setCenter(brick.getCenter());
        heart.setVelocity(Vector2.DOWN.mult(HEART_FALL_SPEED));
        getGameObjects().addGameObject(heart);
    }
}
