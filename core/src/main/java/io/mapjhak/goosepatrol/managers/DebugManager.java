package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;

import io.mapjhak.goosepatrol.components.HiddenEvent;
import io.mapjhak.goosepatrol.entities.Goose;

public class DebugManager {
    public static final boolean debugMode = true;
    public static final float speedFactor = 1.0f;
    private static final ShapeRenderer renderer = new ShapeRenderer();

    private static final void drawCircle(Circle circle) {
        for (int i = 0; i < 4; i++) {
            int x = i % 2;
            int y = i / 2;
            renderer.ellipse(
            circle.x - circle.radius + x / 2.6f,
            circle.y - circle.radius + y / 2.6f,
            circle.radius * 2,
            circle.radius * 2,
            16
        );
        }
    }

    private static final void drawRect(Rectangle rectangle) {
        for (int i = 0; i < 4; i++) {
            int x = i % 2;
            int y = i / 2;
            renderer.rect(rectangle.x + x, rectangle.y + y ,rectangle.width, rectangle.height);
        }

    }

    public static final void draw(GameManager game, HiddenEventManager hiddenEventManager) {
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

        renderer.end();
    }
}
