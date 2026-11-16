package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A game object responsible for displaying the graphical life count (hearts) on the screen.
 */
public class GraphicLifeCounter extends GameObject {

    // Gap in pixels between each heart
    private static final float HEART_GAP = 5f;
    // Maximum potential lives for future expansions
    private static final int MAX_LIVES = 10;

    private final GameObjectCollection gameObjectsCollection;
    private final Vector2 bottomLeftCorner;
    private final Vector2 dimensions;
    private final Renderable heartImage;
    private final GameObject[] hearts;
    private int currentLivesDisplayed;

    /**
     * Constructs a new GraphicLifeCounter.
     *
     * @param widgetBottomLeftCorner   Position of the first heart on the screen.
     * @param widgetDimensions      Dimensions of a single heart.
     * @param gameObjectsCollection The engine's collection to add/remove hearts from.
     * @param widgetRenderable      The image renderable for the hearts.
     * @param numOfLives            The initial number of lives to display.
     */
    public GraphicLifeCounter(Vector2 widgetBottomLeftCorner,
                              Vector2 widgetDimensions,
                              GameObjectCollection gameObjectsCollection,
                              Renderable widgetRenderable,
                              int numOfLives) {
        // The manager object itself is invisible, so we pass null for its graphic
        super(widgetBottomLeftCorner, widgetDimensions, null);

        this.gameObjectsCollection = gameObjectsCollection;
        this.bottomLeftCorner = widgetBottomLeftCorner;
        this.dimensions = widgetDimensions;
        this.heartImage = widgetRenderable;
        this.currentLivesDisplayed = numOfLives;

        // Array to hold the explicit references to the heart GameObjects
        this.hearts = new GameObject[MAX_LIVES];

        // Create the initial set of hearts
        for (int i = 0; i < numOfLives; i++) {
            createAndAddHeart(i);
        }
    }

    /**
     * Updates the displayed hearts based on the current number of lives.
     *
     * @param currentLives The updated number of lives remaining.
     */
    public void updateLives(int currentLives) {
        // If a life was lost: remove hearts from the screen
        while (this.currentLivesDisplayed > currentLives && this.currentLivesDisplayed > 0) {
            this.currentLivesDisplayed--;
            // Remove the specific heart from the engine's rendering list
            this.gameObjectsCollection.removeGameObject(this.hearts[this.currentLivesDisplayed], Layer.UI);
            this.hearts[this.currentLivesDisplayed] = null;
        }

        while (this.currentLivesDisplayed < currentLives && this.currentLivesDisplayed < MAX_LIVES) {
            createAndAddHeart(this.currentLivesDisplayed);
            this.currentLivesDisplayed++;
        }
    }

    private void createAndAddHeart(int index) {
        float xLoc = this.bottomLeftCorner.x() + index * (this.dimensions.x() + HEART_GAP);
        Vector2 heartPos = new Vector2(xLoc, this.bottomLeftCorner.y());

        GameObject heart = new GameObject(heartPos, this.dimensions, this.heartImage);

        this.hearts[index] = heart;

        this.gameObjectsCollection.addGameObject(heart, Layer.UI);
    }
}