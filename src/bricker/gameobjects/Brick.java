package bricker.gameobjects;

import bricker.brick_strategies.CollisionStrategy;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * a game object extension for a brick object.
 */
public class Brick extends GameObject {
    private int row;
    private int col;
    private CollisionStrategy collisionEvent;

    /**
     * constructs a brick.
     *
     * @param topLeftCorner  top left corner location
     * @param dimensions     dimensions of the paddle
     * @param renderable     the sprite for the paddle
     * @param row            the grid row to place the brick in
     * @param col            the grid column to place the brick in
     * @param collisionEvent a strategy for a collision event
     */
    public Brick(Vector2 topLeftCorner, Vector2 dimensions,
                 Renderable renderable,
                 int row, int col, CollisionStrategy collisionEvent) {
        super(topLeftCorner, dimensions, renderable);

        this.row = row;
        this.col = col;
        this.collisionEvent = collisionEvent;
    }

    /**
     * called on collision, executes the {@code collisionEvent} strategy.
     *
     * @param other     the object hitting the brick
     * @param collision information about the collision
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        collisionEvent.onCollision(this, other);
    }
}
