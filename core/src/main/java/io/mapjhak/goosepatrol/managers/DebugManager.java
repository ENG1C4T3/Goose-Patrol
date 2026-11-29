package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import io.mapjhak.goosepatrol.components.HiddenEvent;
import io.mapjhak.goosepatrol.entities.Goose;

/**
 * DebugManager is a tool created specifically for development to keep track of
 * collisions, add debugs tools to speed up testing, and track performance
 */

public class DebugManager {
    /**
     * If true, debug mode is enabled.
     */
    public static final boolean debugMode = false;

    /**
     * Controls gameplay speed in debug mode
     */
    public static final float speedFactor = 1.0f;

    /**
     * Controls if there is a geese removal key within debug mode
     */
    public static final boolean geeseRemoveKeyEnabled = false;

    private static final ShapeRenderer renderer = new ShapeRenderer();

    /**
     * Stores ten recent frame time, array start with newest
     */
    private static final float[] dt_queue = new float[10];
    private static int sampleCount = 0;
    private static final float PRINT_INTERVAL = 1.0f;
    private static float timeSincePrint = 0f;

    /**
     * @return the largest recorded frame time, or zero if there are no samples
     */
    private static final float dt_queue_max() {
        float dt_max = 0f;

        for (int i = 0; i < sampleCount; i++) {
            if (dt_queue[i] > dt_max) {
                dt_max = dt_queue[i];
            }
        }

        return dt_max;
    }

    /**
     * @return the average frame time out of the values in the queue
     */
    private static final float dt_queue_avg() {
        if (sampleCount == 0) {
            return 0f;
        }

        float total = 0f;
        for (int i = 0; i < sampleCount; i++) {
            total += dt_queue[i];
        }
        return total / sampleCount;
    }

    /**
     * Draws four circles around one {@link com.badlogic.gdx.math.Circle}
     * using the {@link com.badlogic.gdx.graphics.glutils.ShapeRenderer}.
     * This makes the lines a little bit easier to see.
     * 
     * @param circle the circle to draw
     */
    private static final void drawCircle(Circle circle) {
        for (int i = 0; i < 4; i++) {
            int x = i % 2;
            int y = i / 2;
            renderer.ellipse(
                    circle.x - circle.radius + x / 2.6f,
                    circle.y - circle.radius + y / 2.6f,
                    circle.radius * 2,
                    circle.radius * 2,
                    16);
        }
    }

    /**
     * Draws four rectangles around one {@link com.badlogic.gdx.math.Rectangle}
     * usong the {@link com.badlogic.gdx.graphics.glutils.ShapeRenderer}.
     * This makes the lines a little bit easier to see.
     * 
     * @param rectangle
     */
    private static final void drawRect(Rectangle rectangle) {
        for (int i = 0; i < 4; i++) {
            int x = i % 2;
            int y = i / 2;
            renderer.rect(rectangle.x + x / 2.0f, rectangle.y + y / 2.0f, rectangle.width, rectangle.height);
        }

    }

    /**
     * Adds an unscaled frame time to the queue.
     *
     * @param dt frame time before gameplay clamping or speed scaling
     */
    public static final void enqueue_dt(float dt) {
        if (dt <= 0f) {
            return;
        }

        for (int i = dt_queue.length - 1; i > 0; i--) {
            dt_queue[i] = dt_queue[i - 1];
        }

        dt_queue[0] = dt;

        if (sampleCount < dt_queue.length) {
            sampleCount++;
        }

        timeSincePrint += dt;
    }

    /**
     * Each tick, does the debug steps it has to do
     * 
     * @param game               game statistics
     * @param hiddenEventManager hidden events
     * @param gameWalls          the collision rectangles for game walls
     */
    public static final void tick(
            GameManager game,
            HiddenEventManager hiddenEventManager,
            Array<Rectangle> gameWalls) {
        renderer.begin(ShapeType.Line);
        renderer.setProjectionMatrix(game.viewport.getCamera().combined);
        // 1. draw collision circles for geese
        for (Goose goose : game.getGeese()) {
            Circle gooseCircle = goose.getCollision();

            renderer.setColor(Color.BLUE);
            drawCircle(gooseCircle);
        }

        // 2. render student
        Circle studentCircle = game.getStudent().getCollision();
        renderer.setColor(Color.RED);
        drawCircle(studentCircle);

        // 3. render event regions
        renderer.setColor(0.0f, 1.0f, 0.5f, 1.0f);
        for (HiddenEvent hiddenEvent : hiddenEventManager.getHiddenEvents()) {
            drawRect(hiddenEvent.getTriggerArea());
        }

        renderer.setColor(Color.BLACK);
        // 4. render map collisions
        for (Rectangle gameWall : gameWalls) {
            drawRect(gameWall);
        }

        renderer.end();
        if (sampleCount > 0 && timeSincePrint >= PRINT_INTERVAL) {
            System.out.println(
                    "DEBUG: FPS over last " + sampleCount + " frames");
            System.out.println("AVG: " + 1.0f / dt_queue_avg());
            System.out.println("LOW: " + 1.0f / dt_queue_max());

            timeSincePrint = 0f;
        }
    }
}
