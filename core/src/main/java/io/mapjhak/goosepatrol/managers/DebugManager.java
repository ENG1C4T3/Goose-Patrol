package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Circle;

import io.mapjhak.goosepatrol.entities.Goose;

public class DebugManager {
    public static final boolean debugMode = true;
    public static final float speedFactor = 0.2f;
    private static final ShapeRenderer renderer = new ShapeRenderer();

    private static final void drawCircle(Circle circle) {
        renderer.ellipse(
                circle.x - circle.radius,
                circle.y - circle.radius,
                circle.radius * 2,
                circle.radius * 2,
                16
            );
    }

    public static final void draw(GameManager game) {
        renderer.begin(ShapeType.Line);
        renderer.setProjectionMatrix(game.viewport.getCamera().combined);
        // 1. draw collision circles for geese
        for (Goose goose : game.getGeese()) {
            Circle gooseCircle = goose.getCollision();
            
            renderer.setColor(Color.BLUE);
            drawCircle(gooseCircle);
        }
        
        Circle studentCircle = game.getStudent().getCollision();
        renderer.setColor(Color.RED);
        drawCircle(studentCircle);

        renderer.end();
    }
}
