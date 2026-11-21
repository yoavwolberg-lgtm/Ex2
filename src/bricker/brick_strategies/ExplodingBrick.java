package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.Sound;
import danogl.util.Counter;

/**
 * Collision strategy for an exploding brick that breaks its orthogonal neighbors.
 */
public class ExplodingBrick extends BasicCollisionStrategy {
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final Brick[][] bricksGrid;
    private final Sound explosionSound;

    /**
     * Constructs an exploding brick collision strategy.
     *
     * @param gameObjects     the collection of game objects in the game
     * @param bricksRemaining counter tracking the remaining bricks
     * @param bricksGrid      2D grid of all bricks in the game
     * @param explosionSound  sound played when the brick explodes
     */
    public ExplodingBrick(GameObjectCollection gameObjects,
                          Counter bricksRemaining,
                          Brick[][] bricksGrid,
                          Sound explosionSound) {
        super(gameObjects, bricksRemaining);
        this.bricksGrid = bricksGrid;
        this.explosionSound = explosionSound;
    }

    /**
     * Removes the brick, plays the explosion sound, and triggers collisions on
     * its 4  neighbors (up, down, left, right).
     *
     * @param brick the exploding brick being hit
     * @param other the object hitting the brick
     */
    @Override
    public void onCollision(Brick brick, GameObject other) {
        if (!removeBrick(brick)) {
            return;
        }
        explosionSound.play();

        int row = brick.getRow();
        int col = brick.getCol();
        bricksGrid[row][col] = null;

        for (int[] dir : DIRECTIONS) {
            int neighborRow = row + dir[0];
            int neighborCol = col + dir[1];
            if (isInBounds(neighborRow, neighborCol) &&
                    bricksGrid[neighborRow][neighborCol] != null) {
                bricksGrid[neighborRow][neighborCol].onCollisionEnter(brick, null);
            }
        }
    }

    private boolean isInBounds(int row, int col) {
        return row >= 0 && row < bricksGrid.length &&
               col >= 0 && col < bricksGrid[row].length;
    }
}
