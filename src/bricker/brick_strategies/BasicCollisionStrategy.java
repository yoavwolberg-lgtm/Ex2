package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.util.Counter;

/**
 * Basic collision strategy that removes the hit brick and updates the remaining brick counter.
 */
public class BasicCollisionStrategy implements CollisionStrategy {
    private final GameObjectCollection gameObjects;
    private final Counter bricksRemaining;

    /**
     * Constructs the basic collision strategy.
     *
     * @param gameObjects     the collection of game objects in the game
     * @param bricksRemaining counter tracking the remaining bricks
     */
    public BasicCollisionStrategy(GameObjectCollection gameObjects,
                                  Counter bricksRemaining) {
        this.gameObjects = gameObjects;
        this.bricksRemaining = bricksRemaining;
    }

    /**
     * Returns the game object collection for subclasses that need to spawn objects.
     *
     * @return the game's {@code GameObjectCollection}
     */
    protected GameObjectCollection getGameObjects() {
        return gameObjects;
    }

    /**
     * Removes the brick from the game and decrements the remaining brick counter
     * only if the brick was still present in the game.
     *
     * @param brick the brick to remove
     * @return {@code true} if the brick was removed, {@code false} if it was already gone
     */
    protected boolean removeBrick(Brick brick) {
        if (gameObjects.removeGameObject(brick, Layer.STATIC_OBJECTS)) {
            bricksRemaining.decrement();
            return true;
        }
        return false;
    }

    /**
     * Removes the brick from the game and decrements the remaining brick counter.
     *
     * @param brick the brick being hit
     * @param other the object hitting the brick
     */
    @Override
    public void onCollision(Brick brick, GameObject other) {
        removeBrick(brick);
    }
}
