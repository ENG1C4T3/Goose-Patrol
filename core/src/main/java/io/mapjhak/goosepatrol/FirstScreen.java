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
    private SpriteBatch spriteBatch;
    private FitViewport viewport;
    private GameMap campusMap;
    private Student studentEntity;
    private StudentController studentController;
    private Array<Projectile> projectiles = new Array<>();

    @Override
    public void show() {
        // Prepare your screen here.
        spriteBatch = new SpriteBatch();
        viewport = new FitViewport(256, 160);
        campusMap = new GameMap("un3-2.tmx", spriteBatch);
        studentEntity = new Student(campusMap.getPlayerSpawn());
        studentEntity.setMovementBounds(new Rectangle(0, 0, campusMap.getWidth(), campusMap.getHeight()));
        studentController = new StudentController(studentEntity, viewport);
    }

    @Override
    public void render(float delta) {
        // Draw your screen here. "delta" is the time since last render in seconds.
        delta = Math.min(delta, 1f / 30f);
        Projectile projectile = studentController.update();
        if (projectile != null) projectiles.add(projectile);

        float oldX = studentEntity.getCentre().x;
        float oldY = studentEntity.getCentre().y;
        studentEntity.tick(delta);
        if (!campusMap.collidesWith(studentEntity.getCollision())) {
            float newX = studentEntity.getCentre().x;
            float newY = studentEntity.getCentre().y;
            studentEntity.setCentre(new Vector2(newX, oldY));
            if (!campusMap.collidesWith(studentEntity.getCollision())) {
                studentEntity.setCentre(new Vector2(oldX, newY));
                if (!campusMap.collidesWith(studentEntity.getCollision())) {
                    studentEntity.setCentre(new Vector2(oldX, oldY));
                }
            }
        }

        for (int i = projectiles.size - 1; i >= 0; i--) {
            Projectile activeProjectile = projectiles.get(i);
            activeProjectile.tick(delta);
            activeProjectile.setCentre(activeProjectile.getCentre());
            if (!campusMap.collidesWith(activeProjectile.getCollision())) projectiles.removeIndex(i);
        }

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
