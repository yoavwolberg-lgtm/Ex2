package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

/**
 * A game object responsible for displaying the graphical life count (hearts) on the screen.
 * Observes a shared {@link Counter} and adds or removes heart sprites automatically.
 */
public class GraphicLifeCounter extends GameObject {
    private static final float HEART_GAP = 5f;

    private final GameObjectCollection gameObjectsCollection;
    private final Vector2 bottomLeftCorner;
    private final Vector2 dimensions;
    private final Renderable heartImage;
    private final Counter livesCounter;
    private final int maxLives;
    private final GameObject[] hearts;
    private int currentLivesDisplayed;

    /**
     * Constructs a new GraphicLifeCounter.
     *
     * @param widgetBottomLeftCorner position of the first heart on the screen
     * @param widgetDimensions       dimensions of a single heart
     * @param gameObjectsCollection  the engine's collection to add/remove hearts from
     * @param widgetRenderable       the image renderable for the hearts
     * @param livesCounter           shared counter holding the player's current lives
     * @param maxLives               maximum number of hearts to display
     */
    public GraphicLifeCounter(Vector2 widgetBottomLeftCorner,
                              Vector2 widgetDimensions,
                              GameObjectCollection gameObjectsCollection,
                              Renderable widgetRenderable,
                              Counter livesCounter,
                              int maxLives) {
        super(widgetBottomLeftCorner, widgetDimensions, null);

        this.gameObjectsCollection = gameObjectsCollection;
        this.bottomLeftCorner = widgetBottomLeftCorner;
        this.dimensions = widgetDimensions;
        this.heartImage = widgetRenderable;
        this.livesCounter = livesCounter;
        this.maxLives = maxLives;
        this.hearts = new GameObject[maxLives];
        this.currentLivesDisplayed = 0;

        syncHearts();
    }

    /**
     * Checks whether the shared lives counter changed and updates the displayed hearts.
     *
     * @param deltaTime time since the last frame
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (livesCounter.value() != currentLivesDisplayed) {
            syncHearts();
        }
    }

    private void syncHearts() {
        int targetLives = Math.max(0, Math.min(livesCounter.value(), maxLives));

        while (currentLivesDisplayed > targetLives) {
            currentLivesDisplayed--;
            gameObjectsCollection.removeGameObject(hearts[currentLivesDisplayed], Layer.UI);
            hearts[currentLivesDisplayed] = null;
        }

        while (currentLivesDisplayed < targetLives) {
            createAndAddHeart(currentLivesDisplayed);
            currentLivesDisplayed++;
        }
    }

    private void createAndAddHeart(int index) {
        float xLoc = bottomLeftCorner.x() + index * (dimensions.x() + HEART_GAP);
        Vector2 heartPos = new Vector2(xLoc, bottomLeftCorner.y());
        GameObject heart = new GameObject(heartPos, dimensions, heartImage);
        hearts[index] = heart;
        gameObjectsCollection.addGameObject(heart, Layer.UI);
    }
}
