package bricker.main;

import danogl.GameManager;
import danogl.GameObject;
import danogl.gui.ImageReader;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import gameobjects.Ball;

public class BrickerGameManager extends GameManager {
    public BrickerGameManager(String windowTitle, Vector2 windowDimensions) {
        super(windowTitle, windowDimensions);
    }

    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener,
                               WindowController windowController) {
        // creating ball
        super.initializeGame(imageReader, soundReader, inputListener, windowController);

        Renderable ballImage = imageReader.readImage("assets/ball.png", true);
        GameObject ball = new Ball(Vector2.ZERO, new Vector2(20, 20), ballImage);
        this.gameObjects().addGameObject(ball);
        ball.setVelocity(Vector2.DOWN.mult(200));
        ball.setCenter(windowController.getWindowDimensions().mult(0.5f));

        //creating paddles
        float[] paddlesY = {windowController.getWindowDimensions().y() - 30, 30};
        Renderable paddleImage =
                imageReader.readImage("assets/paddle.png", true);
        for (float y : paddlesY) {
            GameObject paddle =
                    new GameObject(Vector2.ZERO, new Vector2(100, 15), paddleImage);
            this.gameObjects().addGameObject(paddle);
            paddle.setCenter(new Vector2(windowController.getWindowDimensions().x() / 2, y));
        }
    }

    public static void main(String[] args) {
        new BrickerGameManager("title", new Vector2(700, 500)).run();
    }
}
