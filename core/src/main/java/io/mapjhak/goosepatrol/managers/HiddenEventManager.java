package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

import io.mapjhak.goosepatrol.components.HiddenEvent;
import io.mapjhak.goosepatrol.entities.Item;
import io.mapjhak.goosepatrol.entities.Projectile;
import io.mapjhak.goosepatrol.entities.Student;

import java.util.Objects;

/**
 * HiddenEventManager controls when hidden events
 * ({@link io.mapjhak.goosepatrol.components.HiddenEvent})
 * get triggered and keeps track of how many are triggers, which ones are left
 * to
 * be triggered
 */

public class HiddenEventManager {
    /**
     * How long messages apear
     */
    private static final float MESSAGE_DURATION = 4.0f;

    private Array<HiddenEvent> events;
    private final Array<HiddenEvent> recordedResults = new Array<>();
    private int score;
    private final SessionStats sessionStats;

    private String message = "";
    private float messageTimer = 0.0f;

    private String announcement = "";
    private float announcementTimer = 0f;

    public HiddenEventManager(SessionStats sessionStats) {
        this.sessionStats = Objects.requireNonNull(
                sessionStats, "sessionStats must not be null");
        events = new Array<>();
        score = 0;
    }

    /**
     * Adds event to manager
     * 
     * @param event to add
     */
    public void addEvent(HiddenEvent event) {
        events.add(event);
    }

    public Array<HiddenEvent> getHiddenEvents() {
        return events;
    }

    /**
     * Checks if the player can trigger an event, if so updates count. Checks for
     * ongoing events too
     * 
     * @param dt          time since last frame
     * @param student
     * @param projectiles
     */
    public void checkEvents(
            float dt,
            float elapsedTime,
            Student student,
            Array<Projectile> projectiles,
            Array<Item> groundItems) {
        if (messageTimer > 0.0f) {
            messageTimer -= dt;
        }
        announcementTimer = Math.max(0f, announcementTimer - dt);

        for (HiddenEvent event : events) {

            if (event.canTrigger(student)) {
                event.triggerEvent(student);
                sessionStats.recordEventTriggeredByType(event.getType());
                showMessage(event.getMessage());
            }

            event.update(dt, elapsedTime, student, projectiles, groundItems);

            String eventAnnouncement = event.consumeAnnouncement();
            if (!eventAnnouncement.isEmpty()) {
                announcement = eventAnnouncement;
                announcementTimer = MESSAGE_DURATION;
            }

            // add point and record event
            recordFinishedEvent(event);
        }
    }

    /**
     * Draws the glow around secret events for each one
     * 
     * @param shape the renderer to draw the events
     */
    public void drawGlows(ShapeRenderer shape) {
        for (HiddenEvent event : events) {
            event.drawGlow(shape);
        }
    }

    /**
     * Displays a message on the screen for the duration of MESSAGE_DURATION.
     * 
     * @param text the string to show
     */
    private void showMessage(String text) {
        message = text;
        messageTimer = MESSAGE_DURATION;
    }

    /**
     * Draws anything from events that need to be drawn, such as the Boss Goose.
     * 
     * @param batch to draw into
     */
    public void draw(SpriteBatch batch) {
        for (HiddenEvent event : events) {
            event.draw(batch);
        }
    }

    // getters
    public int getTriggeredCount() {
        return sessionStats.getEventTriggered();
    }

    public int getScore() {
        return score;
    }

    public int getEventCount() {
        return events.size;
    }

    public String getMessage() {
        if (announcementTimer > 0f) {
            return announcement;
        }

        return messageTimer > 0f ? message : "";
    }

    /**
     * Records the result of a finished event.
     */
    public void recordFinishedEvent(HiddenEvent event) {
        if (!event.isFinished()
                || recordedResults.contains(event, true)) {
            return;
        }

        recordedResults.add(event);

        if (event.isSuccessful()) {
            sessionStats.recordEventCompletedByType(event.getType());
        }

        GameSession.addScore(event.getPoints());
        score += event.getPoints();
        showMessage(event.getMessage());
    }

    /**
     * @return a string describing the boss fight
     */
    public String getBossStatus() {
        for (HiddenEvent event : events) {
            if (event.isBossActive()) {
                return "Boss goose needs " + event.getBossHealth() + " more bread | "
                        + (int) Math.ceil(event.getBossTimer()) + "s left";
            }
        }
        return "";
    }

    public void dispose() {
        for (HiddenEvent event : events) {
            event.dispose();
        }
    }
}
