package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;

/**
 * A game object extension for a paddle object.
 */
public class Paddle extends GameObject {
    private static final float SPEED = 300;
    private final UserInputListener inputListener;
    private final Vector2 windowSize;

    /**
     * Constructs a player's paddle.
     *
     * @param topLeftCorner top left corner location
     * @param dimensions    dimensions of the paddle
     * @param paddleImage   the sprite for the paddle
     * @param inputListener allows to check input
     * @param windowSize    the dimensions of the game window
     */
    public Paddle(Vector2 topLeftCorner, Vector2 dimensions,
                  Renderable paddleImage,
                  UserInputListener inputListener,
                  Vector2 windowSize) {
        super(topLeftCorner, dimensions, paddleImage);

        this.inputListener = inputListener;
        this.windowSize = windowSize;
    }

    /**
     * Called every frame, allows moving the paddle.
     *
     * @param deltaTime time since last frame
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        move();
        clampToWindow();
    }

    private void move() {
        Vector2 moveDir = Vector2.ZERO;

        if (inputListener.isKeyPressed(KeyEvent.VK_LEFT)) {
            moveDir = moveDir.add(Vector2.LEFT.mult(SPEED));
        }
        if (inputListener.isKeyPressed(KeyEvent.VK_RIGHT)) {
            moveDir = moveDir.add(Vector2.RIGHT.mult(SPEED));
        }
        setVelocity(moveDir);
    }

    private void clampToWindow() {
        float maxX = windowSize.x() - getDimensions().x();
        float x = Math.clamp(getTopLeftCorner().x(), 0, maxX);
        setTopLeftCorner(new Vector2(x, getTopLeftCorner().y()));
    }
}
