package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.collisions.GameObjectCollection;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

/**
 * A temporary extra paddle spawned by the extra-paddle brick strategy.
 * Moves with the player's input and disappears after {@value #MAX_HITS} collisions.
 */
public class TemporaryPaddle extends Paddle {
    private static final int MAX_HITS = 4;

    private final GameObjectCollection gameObjects;
    private final Counter extraPaddleCounter;
    private final String collidableTag;
    private int hitsCount;

    /**
     * Constructs a new TemporaryPaddle.
     *
     * @param topLeftCorner      initial top-left corner position
     * @param dimensions         dimensions of the paddle
     * @param paddleImage        sprite for the paddle
     * @param inputListener      listener for player keyboard input
     * @param windowSize         dimensions of the game window
     * @param gameObjects        collection to remove this paddle from after
     *                           {@value #MAX_HITS} hits
     * @param extraPaddleCounter shared counter tracking active temporary paddles
     * @param collidableTag      tag of the objects (balls and pucks) that count as hits
     */
    public TemporaryPaddle(Vector2 topLeftCorner,
                           Vector2 dimensions,
                           Renderable paddleImage,
                           UserInputListener inputListener,
                           Vector2 windowSize,
                           GameObjectCollection gameObjects,
                           Counter extraPaddleCounter,
                           String collidableTag) {
        super(topLeftCorner, dimensions, paddleImage, inputListener, windowSize);
        this.gameObjects = gameObjects;
        this.extraPaddleCounter = extraPaddleCounter;
        this.hitsCount = 0;
        this.collidableTag = collidableTag;
    }

    /**
     * Allows collisions only with projectiles.
     *
     * @param other the other game object
     * @return {@code true} if {@code other} is a projectile
     */
    @Override
    public boolean shouldCollideWith(GameObject other) {
        return this.collidableTag.equals(other.getTag()) &&
                super.shouldCollideWith(other);
    }

    /**
     * Counts collisions and removes the temporary paddle once it reaches {@value #MAX_HITS} hits.
     *
     * @param other     the object colliding with the paddle
     * @param collision collision details
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        hitsCount++;
        if (hitsCount >= MAX_HITS && gameObjects.removeGameObject(this)) {
            extraPaddleCounter.decrement();
        }
    }
}
