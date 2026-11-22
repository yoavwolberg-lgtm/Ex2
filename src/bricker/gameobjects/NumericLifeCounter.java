package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Counter;
import danogl.util.Vector2;
import java.awt.Color;

/**
 * A game object responsible for displaying the numeric life count on the screen.
 * Observes a shared {@link Counter} and updates its text and color automatically.
 */
public class NumericLifeCounter extends GameObject {
    private static final int GREEN_MIN_LIVES = 3;
    private static final int YELLOW_LIVES = 2;

    private final TextRenderable textRenderable;
    private final Counter livesCounter;
    private int displayedLives;

    /**
     * Constructs a new NumericLifeCounter.
     *
     * @param bottomLeftCorner position of the counter on the screen
     * @param dimensions       dimensions of the counter
     * @param livesCounter     shared counter holding the player's current lives
     */
    public NumericLifeCounter(Vector2 bottomLeftCorner,
                              Vector2 dimensions,
                              Counter livesCounter) {
        super(bottomLeftCorner, dimensions, null);
        this.livesCounter = livesCounter;
        this.textRenderable = new TextRenderable("");
        this.renderer().setRenderable(this.textRenderable);
        syncDisplay();
    }

    /**
     * Checks whether the shared lives counter changed and refreshes the display if needed.
     *
     * @param deltaTime time since the last frame
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (livesCounter.value() != displayedLives) {
            syncDisplay();
        }
    }

    private void syncDisplay() {
        displayedLives = livesCounter.value();
        textRenderable.setString(String.valueOf(displayedLives));

        if (displayedLives >= GREEN_MIN_LIVES) {
            textRenderable.setColor(Color.green);
        } else if (displayedLives == YELLOW_LIVES) {
            textRenderable.setColor(Color.yellow);
        } else {
            textRenderable.setColor(Color.red);
        }
    }
}
