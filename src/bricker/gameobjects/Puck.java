package bricker.gameobjects;

import danogl.collisions.GameObjectCollection;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A puck ball spawned by the extra-pucks brick strategy.
 * Behaves like a regular ball, but removes itself when it falls below the window
 * without affecting the player's lives.
 */
public class Puck extends Ball {
    private final GameObjectCollection gameObjects;
    private final float windowHeight;

    /**
     * Constructs a new Puck.
     *
     * @param topLeftCorner  initial top-left corner position
     * @param dimensions     dimensions of the puck
     * @param renderable     sprite for the puck
     * @param collisionSound sound played on collision
     * @param gameObjects    collection to remove the puck from when out of bounds
     * @param windowHeight   height of the game window
     */
    public Puck(Vector2 topLeftCorner, Vector2 dimensions,
                Renderable renderable, Sound collisionSound,
                GameObjectCollection gameObjects, float windowHeight) {
        super(topLeftCorner, dimensions, renderable, collisionSound);
        this.gameObjects = gameObjects;
        this.windowHeight = windowHeight;
    }

    /**
     * Updates the puck each frame and removes it from the game if it exits the bottom edge.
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
