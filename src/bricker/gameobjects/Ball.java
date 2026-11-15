package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * a game object extension for a ball object.
 */
public class Ball extends GameObject {
    private final Sound collisionSound;

    /**
     * constructs a ball.
     *
     * @param topLeftCorner  top left corner location
     * @param dimensions     dimensions of the paddle
     * @param renderable     the sprite for the ball
     * @param collisionSound the sound of ball collision
     */
    public Ball(Vector2 topLeftCorner, Vector2 dimensions,
                Renderable renderable, Sound collisionSound) {
        super(topLeftCorner, dimensions, renderable);

        this.collisionSound = collisionSound;
    }

    /**
     * called when the ball collides with another object,
     * handles the physics.
     *
     * @param other     the object the ball hit
     * @param collision information about the collision
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        Vector2 newVel = getVelocity().flipped(collision.getNormal());
        this.setVelocity(newVel);
        collisionSound.play();
    }
}
