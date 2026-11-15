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
    private CollisionStrategy collisionEvent;

    /**
     * constructs a brick,
     * and places it as specified by row,col, and the distancing.
     *
     * @param dimensions     dimensions of the paddle
     * @param renderable     the sprite for the paddle
     * @param row            the grid row to place the brick in
     * @param col            the grid column to place the brick in
     * @param rowDistancing  the distance between the brick's grid rows
     * @param colDistancing  the distance between the brick's grid columns
     * @param collisionEvent a strategy for a collision event
     */
    public Brick(Vector2 dimensions,
                 Renderable renderable,
                 int row, int col, float rowDistancing, float colDistancing,
                 CollisionStrategy collisionEvent) {
        super(Vector2.ZERO, dimensions, renderable);

        this.collisionEvent = collisionEvent;

        float xLoc = (dimensions.x() + colDistancing) * col;
        float yLoc = (dimensions.y() + rowDistancing) * row;
        this.setTopLeftCorner(new Vector2(xLoc, yLoc));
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
