package gameobjects;

import danogl.GameObject;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;

public class Paddle extends GameObject {
    private static final float SPEED = 300;
    private final UserInputListener inputListener;
    private final Vector2 windowSize;

    public Paddle(Vector2 zero, Vector2 vector2, Renderable paddleImage,
                  UserInputListener inputListener,
                  Vector2 windowSize) {
        super(zero, vector2, paddleImage);

        this.inputListener = inputListener;
        this.windowSize = windowSize;
    }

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
