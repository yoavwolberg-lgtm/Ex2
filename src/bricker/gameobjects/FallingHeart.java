package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.collisions.GameObjectCollection;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

/**
 * A falling heart power-up dropped by an extra-life brick.
 * Collides only with the main paddle to grant an extra life (up to {@code maxLives}),
 * and removes itself if it falls below the window.
 */
public class FallingHeart extends GameObject {
    private final GameObjectCollection gameObjects;
    private final Counter livesCounter;
    private final int maxLives;
    private final float windowHeight;
    private final String mainPaddleTag;

    /**
     * Constructs a falling heart object.
     *
     * @param topLeftCorner initial top-left corner position
     * @param dimensions    dimensions of the heart
     * @param renderable    heart sprite
     * @param gameObjects   collection to remove this heart from when collected or out of bounds
     * @param livesCounter  shared player lives counter
     * @param maxLives      maximum allowed player lives
     * @param windowHeight  height of the game window
     * @param mainPaddleTag tag identifying the original player paddle
     */
    public FallingHeart(Vector2 topLeftCorner, Vector2 dimensions,
                        Renderable renderable,
                        GameObjectCollection gameObjects,
                        Counter livesCounter,
                        int maxLives,
                        float windowHeight,
                        String mainPaddleTag) {
        super(topLeftCorner, dimensions, renderable);
        this.gameObjects = gameObjects;
        this.livesCounter = livesCounter;
        this.maxLives = maxLives;
        this.windowHeight = windowHeight;
        this.mainPaddleTag = mainPaddleTag;
    }

    /**
     * Allows collisions only with the original player paddle.
     *
     * @param other the other game object
     * @return {@code true} if {@code other} is the main paddle
     */
    @Override
    public boolean shouldCollideWith(GameObject other) {

        return mainPaddleTag.equals(other.getTag()) && super.shouldCollideWith(other);
    }

    /**
     * Grants one life (up to {@code maxLives}) and removes the heart on collision with the
     * main paddle.
     *
     * @param other     the object collided with (main paddle)
     * @param collision collision details
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if (gameObjects.removeGameObject(this) && livesCounter.value() < maxLives) {
            livesCounter.increment();
        }
    }

    /**
     * Removes the heart if it exits the bottom edge of the window.
     *
     * @param deltaTime time since the last frame
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (getTopLeftCorner().y() > windowHeight) {
            gameObjects.removeGameObject(this);
        }
    }
}
