package bricker.gameobjects;

import bricker.brick_strategies.CollisionStrategy;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A game object extension representing a brick placed in the game grid.
 */
public class Brick extends GameObject {
    private final CollisionStrategy collisionEvent;
    private final int row;
    private final int col;

    /**
     * Constructs a brick and places it according to its grid row, column, and spacing.
     *
     * @param dimensions     dimensions of the brick
     * @param renderable     sprite for the brick
     * @param row            the grid row to place the brick in
     * @param col            the grid column to place the brick in
     * @param rowDistancing  vertical spacing between brick rows
     * @param colDistancing  horizontal spacing between brick columns
     * @param collisionEvent strategy executed when this brick is hit
     */
    public Brick(Vector2 dimensions,
                 Renderable renderable,
                 int row, int col, float rowDistancing, float colDistancing,
                 CollisionStrategy collisionEvent) {
        super(Vector2.ZERO, dimensions, renderable);

        this.collisionEvent = collisionEvent;
        this.row = row;
        this.col = col;

        float xLoc = (dimensions.x() + colDistancing) * col;
        float yLoc = (dimensions.y() + rowDistancing) * row;
        this.setTopLeftCorner(new Vector2(xLoc, yLoc));
    }

    /**
     * Called on collision; executes the brick's {@link CollisionStrategy}.
     *
     * @param other     the object hitting the brick
     * @param collision information about the collision,
     *                  may be null when triggered by explosion
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        collisionEvent.onCollision(this, other);
    }

    /**
     * Returns this brick's row index in the brick grid.
     *
     * @return the 0-based grid row
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns this brick's column index in the brick grid.
     *
     * @return the 0-based grid column
     */
    public int getCol() {
        return col;
    }
}
