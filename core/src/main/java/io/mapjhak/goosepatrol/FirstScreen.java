package io.mapjhak.goosepatrol;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** First screen of the application. Displayed after the application is created. */
public class FirstScreen implements Screen {
    GameManager gameManager = new GameManager();

    @Override
    public void show() {
        
    }

    @Override
    public void render(float delta) {
        // Draw your screen here. "delta" is the time since last render in seconds.
        delta = Math.min(delta, 1f / 30f);

        ScreenUtils.clear(Color.ORANGE);
        viewport.apply();
        OrthographicCamera camera = (OrthographicCamera) viewport.getCamera();
        float halfW = viewport.getWorldWidth() / 2;
        float halfH = viewport.getWorldHeight() / 2;
        float camX = studentEntity.getCentre().x;
        float camY = studentEntity.getCentre().y;
        camera.position.set(MathUtils.clamp(camX, halfW, campusMap.getWidth() - halfW), MathUtils.clamp(camY, halfH, campusMap.getHeight() - halfH), 0);
        camera.update();
        campusMap.render(camera);

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        studentEntity.draw(spriteBatch);
        for (Projectile activeProjectile : projectiles) activeProjectile.draw(spriteBatch);
        spriteBatch.end();
    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;

        // Resize your screen here. The parameters represent the new window size.
        viewport.update(width, height, true);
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
        campusMap.dispose();
        spriteBatch.dispose();
        studentEntity.getSprite().getTexture().dispose();
    }
}
