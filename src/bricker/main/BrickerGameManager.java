package bricker.main;

import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.*;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import gameobjects.Ball;
import gameobjects.Paddle;

import java.awt.*;

public class BrickerGameManager extends GameManager {

    public BrickerGameManager(String windowTitle, Vector2 windowDimensions) {
        super(windowTitle, windowDimensions);
    }

    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener,
                               WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);

        Vector2 windowSize = windowController.getWindowDimensions();

        // set background
        Renderable backgroundImage =
                imageReader.readImage("assets/DARK_BG2_small.jpeg", false);
        setBackground(backgroundImage, windowSize);

        // set walls
        setWalls(windowSize);

        // creating ball
        Renderable ballImage =
                imageReader.readImage("assets/ball.png", true);
        Sound collisionSound = soundReader.readSound("assets/blop.wav");
        GameObject ball =
                new Ball(Vector2.ZERO, new Vector2(20, 20), ballImage, collisionSound);
        this.gameObjects().addGameObject(ball);
        ball.setVelocity(Vector2.DOWN.mult(400));
        ball.setCenter(windowSize.mult(0.5f));

        //creating paddles
        float[] paddlesY = {windowSize.y() - 30, 30};
        Renderable paddleImage =
                imageReader.readImage("assets/paddle.png", true);
        for (float y : paddlesY) {
            GameObject paddle =
                    new Paddle(Vector2.ZERO,
                            new Vector2(100, 15),
                            paddleImage,
                            inputListener,
                            windowSize);
            this.gameObjects().addGameObject(paddle);
            paddle.setCenter(new Vector2(windowSize.x() / 2, y));
        }
    }

    private void setBackground(Renderable backgroundImage, Vector2 windowSize) {
        GameObject background = new GameObject(Vector2.ZERO, windowSize, backgroundImage);
        this.gameObjects().addGameObject(background, Layer.BACKGROUND);
        background.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);//irrelevant for this game
    }

    private void setWalls(Vector2 windowSize) {
        final float thickness = 10;

        GameObject leftWall =
                new GameObject(new Vector2(-thickness, 0),
                        new Vector2(thickness, windowSize.y()), null);
        this.gameObjects().addGameObject(leftWall, Layer.STATIC_OBJECTS);

        GameObject rightWall =
                new GameObject(new Vector2(windowSize.x(), 0),
                        new Vector2(thickness, windowSize.y()), null);
        this.gameObjects().addGameObject(rightWall, Layer.STATIC_OBJECTS);

        GameObject topWall =
                new GameObject(new Vector2(0, -thickness),
                        new Vector2(windowSize.x(), thickness), null);
        this.gameObjects().addGameObject(topWall, Layer.STATIC_OBJECTS);
    }

    public static void main(String[] args) {
        new BrickerGameManager("title", new Vector2(700, 500)).run();
    }
}
