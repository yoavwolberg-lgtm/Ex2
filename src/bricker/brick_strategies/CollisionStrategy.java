package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import danogl.GameObject;

/**
 * strategy interface for a brick's collision event.
 */
public interface CollisionStrategy {
    /**
     * a collision event for a brick.
     *
     * @param brick the brick being hit
     * @param other the object hitting the brick
     */
    void onCollision(Brick brick, GameObject other);
}
