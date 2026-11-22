package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import bricker.gameobjects.TemporaryPaddle;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

/**
 * Collision strategy that spawns a temporary extra paddle at the center of the screen,
 * provided no extra paddle is currently active.
 */
public class ExtraPaddle extends BasicCollisionStrategy {
    private final Renderable paddleImage;
    private final Vector2 paddleDimensions;
    private final UserInputListener inputListener;
    private final Vector2 windowSize;
    private final Counter extraPaddleCounter;
    private final String projectileTag;

    /**
     * Constructs an extra-paddle collision strategy.
     *
     * @param gameObjects        the collection of game objects in the game
     * @param bricksRemaining    counter tracking the remaining bricks
     * @param paddleImage        sprite for the extra paddle
     * @param paddleDimensions   dimensions of the extra paddle
     * @param inputListener      listener for player keyboard input
     * @param windowSize         dimensions of the game window
     * @param extraPaddleCounter shared counter tracking whether an extra paddle is active
     * @param projectileTag      tag of the objects (balls and pucks) that count as hits
     */
    public ExtraPaddle(GameObjectCollection gameObjects,
                       Counter bricksRemaining,
                       Renderable paddleImage,
                       Vector2 paddleDimensions,
                       UserInputListener inputListener,
                       Vector2 windowSize,
                       Counter extraPaddleCounter,
                       String projectileTag) {
        super(gameObjects, bricksRemaining);
        this.paddleImage = paddleImage;
        this.paddleDimensions = paddleDimensions;
        this.inputListener = inputListener;
        this.windowSize = windowSize;
        this.extraPaddleCounter = extraPaddleCounter;
        this.projectileTag = projectileTag;
    }

    /**
     * Removes the brick and spawns a temporary paddle at the center of the screen
     * if no extra paddle is currently present.
     *
     * @param brick the brick being hit
     * @param other the object hitting the brick
     */
    @Override
    public void onCollision(Brick brick, GameObject other) {
        if (!removeBrick(brick)) {
            return;
        }
        if (extraPaddleCounter.value() == 0) {
            TemporaryPaddle tempPaddle = new TemporaryPaddle(
                    Vector2.ZERO,
                    paddleDimensions,
                    paddleImage,
                    inputListener,
                    windowSize,
                    getGameObjects(),
                    extraPaddleCounter,
                    projectileTag);
            tempPaddle.setCenter(windowSize.mult(0.5f));
            extraPaddleCounter.increment();
            getGameObjects().addGameObject(tempPaddle);
        }
    }
}
