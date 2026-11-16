package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;
import java.awt.Color;

/**
 * A game object responsible for displaying the numeric life count on the screen.
 */
public class NumericLifeCounter extends GameObject {

    private final TextRenderable textRenderable;

    /**
     * Constructs a new NumericLifeCounter.
     *
     * @param bottomLeftCorner Position of the counter on the screen.
     * @param dimensions    Dimensions of the counter.
     * @param initialLives  The starting number of lives to display.
     */
    public NumericLifeCounter(Vector2 bottomLeftCorner, Vector2 dimensions, int initialLives) {
        super(bottomLeftCorner, dimensions, null);

        this.textRenderable = new TextRenderable(String.valueOf(initialLives));

        this.renderer().setRenderable(this.textRenderable);

        updateLives(initialLives);
    }

    /**
     * Updates the counter's text and color based on the current number of lives.
     *
     * @param currentLives The updated number of lives remaining.
     */
    public void updateLives(int currentLives) {
        this.textRenderable.setString(String.valueOf(currentLives));

        if (currentLives >= 3) {
            this.textRenderable.setColor(Color.green);
        } else if (currentLives == 2) {
            this.textRenderable.setColor(Color.yellow);
        } else if (currentLives == 1) {
            this.textRenderable.setColor(Color.red);
        }
    }
}