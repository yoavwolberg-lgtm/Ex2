package bricker.brick_strategies;

import bricker.gameobjects.Brick;

/**
 * object that can remove a brick from the game
 */
public interface BrickAnnihilator {
    /**
     * removes the brick.
     *
     * @param brick the brick to remove
     */
    void annihilate(Brick brick);
}
