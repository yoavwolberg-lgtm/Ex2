package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import danogl.GameObject;

public class BasicCollisionStrategy implements CollisionStrategy {
    private final BrickAnnihilator brickAnnihilator;

    /**
     * constructs the collision strategy.
     *
     * @param brickAnnihilator a remover for the bricks
     */
    public BasicCollisionStrategy(BrickAnnihilator brickAnnihilator) {
        this.brickAnnihilator = brickAnnihilator;
    }

    /**
     * does nothing for now.
     *
     * @param brick the brick being hit
     * @param other the object hitting the brick
     */
    @Override
    public void onCollision(Brick brick, GameObject other) {
        brickAnnihilator.annihilate(brick);
    }
}
