package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.mapjhak.goosepatrol.components.Achievement;
import io.mapjhak.goosepatrol.components.GameMap;
import io.mapjhak.goosepatrol.components.StudentController;
import io.mapjhak.goosepatrol.entities.CentralHall;
import io.mapjhak.goosepatrol.entities.Item;
import io.mapjhak.goosepatrol.entities.Projectile;
import io.mapjhak.goosepatrol.entities.Student;

/**
 * Renders the game world and its HUD.
 */
public class WorldRenderer {

    // Existing objects shared with GameManager.
    private final Viewport viewport;
    private final SpriteBatch spriteBatch;
    private final GameMap gameMap;
    private final CentralHall centralHall;
    private final Student student;
    private final StudentController studentController;
    private final GooseManager gooseManager;
    private final WaveManager waveManager;
    private final HiddenEventManager hiddenEventManager;
    private final AchievementManager achievementManager;
    private final Array<Item> groundItems;
    private final Array<Projectile> projectiles;

    // Resources and temporary values used for rendering.
    private final BitmapFont hudFont = new BitmapFont(Gdx.files.internal("goose-skin/UI/lilita-hud.fnt"));

    private final GlyphLayout hudLayout = new GlyphLayout();
    private final Matrix4 hudMatrix = new Matrix4();
    private final ShapeRenderer shape = new ShapeRenderer();

    private final Vector2 aimPoint = new Vector2();
    private static final float AIM_DOT_GAP = 6.0f;

    public WorldRenderer(
            Viewport viewport,
            SpriteBatch spriteBatch,
            GameMap gameMap,
            Student student,
            StudentController studentController,
            GooseManager gooseManager,
            WaveManager waveManager,
            HiddenEventManager hiddenEventManager,
            AchievementManager achievementManager,
            Array<Item> groundItems,
            Array<Projectile> projectiles,
            CentralHall centralHall) {
        this.viewport = viewport;
        this.spriteBatch = spriteBatch;
        this.gameMap = gameMap;
        this.student = student;
        this.studentController = studentController;
        this.gooseManager = gooseManager;
        this.waveManager = waveManager;
        this.hiddenEventManager = hiddenEventManager;
        this.achievementManager = achievementManager;
        this.groundItems = groundItems;
        this.projectiles = projectiles;
        this.centralHall = centralHall;
    }

    /**
     * Renders the current state of the game.
     */
    public void render(boolean isRunning, float elapsedTime) {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();

        OrthographicCamera camera = (OrthographicCamera) viewport.getCamera();

        float halfW = viewport.getWorldWidth() / 2;
        float halfH = viewport.getWorldHeight() / 2;
        float camX = student.getCentre().x;
        float camY = student.getCentre().y;

        camera.position.set(
                MathUtils.clamp(camX, halfW, gameMap.getWidth() - halfW),
                MathUtils.clamp(camY, halfH, gameMap.getHeight() - halfH),
                0);

        camera.position.x = Math.round(camera.position.x);
        camera.position.y = Math.round(camera.position.y);

        camera.update();
        gameMap.render(camera);

        // draw the see through hidden event glow on top of the map
        shape.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shape.begin(ShapeType.Filled);
        hiddenEventManager.drawGlows(shape);
        shape.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();

        // 0. draw items on the ground
        for (Item item : groundItems) {
            item.draw(spriteBatch);
        }

        // 1. draw student, hide student if student boarded UFO.
        if (!centralHall.isEndingStarted()) {
            student.draw(spriteBatch);
        }

        // 2. draw geese + boss goose when boss is on
        gooseManager.draw(spriteBatch);
        hiddenEventManager.draw(spriteBatch);

        // 3. draw projectiles
        for (Projectile projectile : projectiles) {
            // the item grows and then shrinks in the air,
            // it looks like it is thrown in an arc
            float t = projectile.lifetime / projectile.data.projectileLifetime;

            projectile.getSprite().setAlpha(0.8f);
            projectile.getSprite().setScale(
                    0.5f + 1.1f * (t) * (1.0f - t));

            projectile.draw(spriteBatch);

        }

        centralHall.draw(spriteBatch);

        spriteBatch.end();

        drawAimMarker(camera, isRunning, elapsedTime);
        drawEventHud();
        drawAchievementHud();
        drawInventory();
    }

    /**
     * Draws the aiming markers displayed when holding right click.
     */
    private void drawAimMarker(
            OrthographicCamera camera,
            boolean isRunning,
            float elapsedTime) {
        if (!isRunning
                || !studentController.isAiming()
                || !student.getLandingPoint(aimPoint)) {
            return;
        }

        Item item = student.getSelectedItem();
        boolean scary = item.data.gooseScareRadius > 0.0f;
        Color colour = scary ? Color.RED : Color.YELLOW;

        float pulse = 5.0f + 1.5f * MathUtils.sin(elapsedTime * 6.0f);

        Vector2 start = student.getCentre();
        int dots = (int) (start.dst(aimPoint) / AIM_DOT_GAP);

        shape.setProjectionMatrix(camera.combined);

        shape.begin(ShapeType.Filled);
        shape.setColor(colour);

        for (int i = 1; i < dots; i++) {
            float t = (float) i / dots;
            float x = start.x + (aimPoint.x - start.x) * t;
            float y = start.y + (aimPoint.y - start.y) * t;

            shape.circle(x, y, 1.0f);
        }

        shape.circle(aimPoint.x, aimPoint.y, 1.5f);
        shape.end();

        shape.begin(ShapeType.Line);
        shape.setColor(colour);
        shape.circle(aimPoint.x, aimPoint.y, pulse);
        shape.end();
    }

    /**
     * Part of rendering that draws inventory items to screen.
     */
    private void drawInventory() {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        hudMatrix.setToOrtho2D(0, 0, screenW, screenH);

        // the game viewport is still active, switch back to the
        // full window before drawing the HUD
        Gdx.gl.glViewport(0, 0, (int) screenW, (int) screenH);
        spriteBatch.setProjectionMatrix(hudMatrix);
        spriteBatch.begin();

        for (int i = 0; i < Student.MAX_INVENTORY_SIZE; i++) {
            if (student.getItem(i) == null) {
                continue;
            }

            student.getItem(i).getSprite().setCenter(
                    50.0f + 35.0f * i,
                    50.0f);

            student.getItem(i).getSprite().setScale(3.0f);

            if (student.getSelectedSlot() == i) {
                student.getItem(i).getSprite().setScale(4.0f);
            }

            student.getItem(i).getSprite().draw(spriteBatch);
        }

        // Draw the quantity below each occupied slot.
        float originalScaleX = hudFont.getData().scaleX;
        float originalScaleY = hudFont.getData().scaleY;

        hudFont.getData().setScale(
                originalScaleX * 0.5f,
                originalScaleY * 0.5f);

        for (int i = 0; i < Student.MAX_INVENTORY_SIZE; i++) {
            if (student.getItem(i) == null) {
                continue;
            }

            String quantity = "x" + student.getItemQuantity(i);
            hudLayout.setText(hudFont, quantity);

            float centreX = 50.0f + 35.0f * i;

            hudFont.draw(
                    spriteBatch,
                    hudLayout,
                    centreX - hudLayout.width / 2.0f,
                    20.0f);
        }

        hudFont.getData().setScale(originalScaleX, originalScaleY);

        spriteBatch.end();
    }

    /**
     * Part of rendering that puts events onto the screen.
     */
    private void drawEventHud() {
        String message = hiddenEventManager.getMessage();
        String bossStatus = hiddenEventManager.getBossStatus();
        String waveMessage = waveManager.getMessage();

        if (message.isEmpty() && bossStatus.isEmpty() && waveMessage.isEmpty()) {
            return;
        }

        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        hudMatrix.setToOrtho2D(0, 0, screenW, screenH);

        Gdx.gl.glViewport(0, 0, (int) screenW, (int) screenH);
        spriteBatch.setProjectionMatrix(hudMatrix);
        spriteBatch.begin();

        float y = screenH - 70.0f;

        if (!waveMessage.isEmpty()) {
            hudLayout.setText(hudFont, waveMessage);
            hudFont.draw(
                    spriteBatch,
                    hudLayout,
                    (screenW - hudLayout.width) / 2.0f,
                    y);

            y -= hudLayout.height + 12.0f;
        }

        if (!message.isEmpty()) {
            hudLayout.setText(hudFont, message);
            hudFont.draw(
                    spriteBatch,
                    hudLayout,
                    (screenW - hudLayout.width) / 2.0f,
                    y);

            y -= hudLayout.height + 12.0f;
        }

        if (!bossStatus.isEmpty()) {
            hudLayout.setText(hudFont, bossStatus);
            hudFont.draw(
                    spriteBatch,
                    hudLayout,
                    (screenW - hudLayout.width) / 2.0f,
                    y);
        }

        spriteBatch.end();
    }

    private void drawAchievementHud() {
        String message = achievementManager.getMessage();

        if (message.isEmpty()) {
            return;
        }

        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        hudMatrix.setToOrtho2D(0, 0, screenW, screenH);

        Gdx.gl.glViewport(0, 0, (int) screenW, (int) screenH);
        spriteBatch.setProjectionMatrix(hudMatrix);
        spriteBatch.begin();

        float y = 70.0f;

        if (!message.isEmpty()) {
            hudLayout.setText(hudFont, message);
            hudFont.draw(
                spriteBatch,
                hudLayout,
                (screenW - hudLayout.width) / 2.0f,
                y);

            y -= hudLayout.height + 12.0f;
        }

        spriteBatch.end();
    }

    /**
     * Preserves the existing rendering-resource cleanup.
     */
    public void dispose() {
        hudFont.dispose();
        // shape.dispose();
    }
}
