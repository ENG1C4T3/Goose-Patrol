package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

import io.mapjhak.goosepatrol.components.HiddenEvent;
import io.mapjhak.goosepatrol.entities.Projectile;
import io.mapjhak.goosepatrol.entities.Student;

public class HiddenEventManager {
    private static final float MESSAGE_DURATION = 4.0f;

    private Array<HiddenEvent> events;
    private int triggeredCount;
    private int score;

    private String message = "";
    private float messageTimer = 0.0f;


    public HiddenEventManager() {
        events = new Array<>();
        triggeredCount = 0;
        score = 0;
    }

    // adds an event to the manager
    public void addEvent(HiddenEvent event) {
        events.add(event);
    }

    public Array<HiddenEvent> getHiddenEvents() {
        return events;
    }

    // check if the player can trigger an event then ++ count
    // and check for ongoing event
    public void checkEvents(float dt, Student student, Array<Projectile> projectiles) {
        if (messageTimer > 0.0f) messageTimer -= dt;

        for (HiddenEvent event : events) {
            boolean wasFinished = event.isFinished();

            if (event.canTrigger(student)) {
                event.triggerEvent(student);
                triggeredCount++;
                showMessage(event.getMessage());
            }

            event.update(dt, student, projectiles);

            // add points
            if (!wasFinished && event.isFinished()) {
                score += event.getPoints();
                showMessage(event.getMessage());
            }
        }
    }

    public void drawGlows(ShapeRenderer shape) {
        for (HiddenEvent event : events) {
            event.drawGlow(shape);
        }
    }

    private void showMessage(String text) {
        message = text;
        messageTimer = MESSAGE_DURATION;
    }

    // big goose on screen
    public void draw(SpriteBatch batch) {
        for (HiddenEvent event : events) {
            event.draw(batch);
        }
    }

    // getters
    public int getTriggeredCount() { return triggeredCount; }
    public int getScore()          { return score; }
    public int getEventCount()     { return events.size; }

    // is this okay? i feel like there is prob a better way
    public String getMessage() {
        return messageTimer > 0.0f ? message : "";
    }

    // all the deets for the goose fight that is show on the screen
    public String getBossStatus() {
        for (HiddenEvent event : events) {
            if (event.isBossActive()) {
                return "Bigg Boss goose: feed it " + event.getBossHealth() + " more | "
                    + (int) Math.ceil(event.getBossTimer()) + "s left";
            }
        }
        return "";
    }

    // reset events for a new game
    public void resetEvents() {
        triggeredCount = 0;
        score = 0;
        message = "";
        messageTimer = 0.0f;
        for (HiddenEvent event : events) {
            event.reset();
        }
    }

    public void dispose() {
        for (HiddenEvent event : events) {
            event.dispose();
        }
    }
}
