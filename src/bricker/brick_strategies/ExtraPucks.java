package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import bricker.gameobjects.Puck;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.util.Random;

/**
 * Collision strategy that spawns two pucks at the center of the broken brick.
 */
public class ExtraPucks extends BasicCollisionStrategy {
    private static final int NUM_PUCKS = 2;
    private static final float PUCK_SIZE_FACTOR = 0.75f;

    private final Renderable puckImage;
    private final Sound collisionSound;
    private final float puckDiameter;
    private final float ballSpeed;
    private final float windowHeight;
    private final String projectileTag;
    private final Random random;

    /**
     * Constructs an extra-pucks collision strategy.
     *
     * @param gameObjects     the collection of game objects in the game
     * @param bricksRemaining counter tracking the remaining bricks
     * @param puckImage       sprite for the spawned pucks
     * @param collisionSound  sound played when a puck collides
     * @param ballDiameter    diameter of the regular ball (pucks are 3/4 of this size)
     * @param ballSpeed       speed of the spawned pucks
     * @param windowHeight    height of the game window for out-of-bounds removal
     * @param projectileTag   tag given to the spawned pucks
     */
    public ExtraPucks(GameObjectCollection gameObjects,
                      Counter bricksRemaining,
                      Renderable puckImage,
                      Sound collisionSound,
                      float ballDiameter,
                      float ballSpeed,
                      float windowHeight,
                      String projectileTag) {
        super(gameObjects, bricksRemaining);
        this.puckImage = puckImage;
        this.collisionSound = collisionSound;
        this.puckDiameter = ballDiameter * PUCK_SIZE_FACTOR;
        this.ballSpeed = ballSpeed;
        this.windowHeight = windowHeight;
        this.projectileTag = projectileTag;
        this.random = new Random();
    }

    /**
     * Removes the brick and spawns two pucks at its center with random velocities.
     *
     * @param brick the brick being hit
     * @param other the object hitting the brick
     */
    @Override
    public void onCollision(Brick brick, GameObject other) {
        if (!removeBrick(brick)) {
            return;
        }
        Vector2 puckDimensions = new Vector2(puckDiameter, puckDiameter);
        for (int i = 0; i < NUM_PUCKS; i++) {
            Puck puck = new Puck(Vector2.ZERO, puckDimensions,
                    puckImage, collisionSound, getGameObjects(), windowHeight);
            puck.setCenter(brick.getCenter());
            puck.setVelocity(generatePuckVelocity());
            puck.setTag(projectileTag);
            getGameObjects().addGameObject(puck);
        }
    }

    private Vector2 generatePuckVelocity() {
        double angle = random.nextDouble() * Math.PI;
        float velocityX = (float) Math.cos(angle) * ballSpeed;
        float velocityY = (float) Math.sin(angle) * ballSpeed;
        return new Vector2(velocityX, velocityY);
    }
}
