package io.mapjhak.goosepatrol;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** First screen of the application. Displayed after the application is created. */
public class FirstScreen implements Screen {
    GameManager gameManager;
    SpriteBatch batch;
    FitViewport viewport;
    @Override
    public void show() {
        batch = new SpriteBatch();
        viewport = new FitViewport(400, 300);

        gameManager = new GameManager(
            new Student(new Vector2(200.0f, 150.0f)),
            new Array<>(),
            new HiddenEventManager(),
            viewport
        );
    }

    @Override
    public void render(float delta) {
        gameManager.tick(delta);
        gameManager.render(batch);

        // DEBUG CODE REMOVE LATER

        System.out.println("STUDENT COORDINATES: " + gameManager.getStudent().getCentre());
        System.out.println("MOUSE COORDINATES: " + Gdx.input.getX() + ", " + Gdx.input.getY());
        System.out.println("PROJECTED COORDINATES: " + viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY())));
        System.out.println();

        // DEBUG CODE END
    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;

        // Resize your screen here. The parameters represent the new window size.
        viewport.update(width, height, true);
        gameManager.setViewport(viewport);
    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void hide() {
        // This method is called when another screen replaces this one.
    }

    @Override
    public void dispose() {
        // Destroy screen's assets here.
    }
}