package io.mapjhak.goosepatrol.components;

import io.mapjhak.goosepatrol.managers.GooseBehaviour;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import io.mapjhak.goosepatrol.entities.Goose;
import io.mapjhak.goosepatrol.entities.Item;
import io.mapjhak.goosepatrol.entities.Projectile;
import io.mapjhak.goosepatrol.entities.Student;

/**
 * Controls Central Hall UFO event lifecycle.
 * Unavaliable at first 3 miniute, then could be activated by student enter
 * trigger area.
 */
public class CentralHallUFOEvent extends HiddenEvent {

    // Time required to unlock to event.
    private static final float UNLOCK_TIME = 120f;
    private static final int ALIEN_GOOSE_COUNT = 8;
    private static final float SPAWN_INTERVAL = 1.5f;
    private static final float AUTO_PICK_CARD_DELAY = 15f;

    private Texture alienGooseTexture;
    private int spawnedAlienGeese = 0;
    private float nextSpawnTime;
    private boolean keyCardDropped = false;
    private boolean keyCardPickupAnnounced = false;

    private Item droppedCard;
    private float cardDropTime;

    private final GooseBehaviour gooseBehaviour = new GooseBehaviour();

    private Goose keyCardHolder;

    private final Array<Goose> alienGeese = new Array<>();

    private static final String UNLOCK_STRING = "Strange noises are coming from Central Hall.\n"
            + "That sound like geese, but you're not quite sure.";

    public enum EventState {
        UNAVAILABLE,
        AVAILABLE,
        ACTIVATING,
        ESCAPING,
        COMPLETED
    }

    private EventState eventState = EventState.UNAVAILABLE;

    /**
     * Place trigger Area.
     *
     * @param triggerArea
     */
    public CentralHallUFOEvent(Rectangle triggerArea) {
        super(triggerArea, EventType.CENTRAL_HALL_UFO);
    }

    /**
     * Spawns a alien goose on the right of Central Hall.
     * Eighth goose hold the key card.
     */
    private void spawnAlienGeese(Student student) {
        if (alienGooseTexture == null) {
            alienGooseTexture = new Texture(Gdx.files.internal("alienGoose.png"));
        }
        Rectangle entrance = getTriggerArea();
        Vector2 spawnPosition = new Vector2(
                entrance.x - 8f, entrance.y + entrance.height / 2f);

        Goose goose = new Goose(
                new TextureRegion(alienGooseTexture),
                spawnPosition,
                student, false);

        alienGeese.add(goose);
        spawnedAlienGeese++;
        if (spawnedAlienGeese == ALIEN_GOOSE_COUNT) {
            keyCardHolder = goose;
        }
    }

    /**
     * Drops the key card once when key card holder has been fully fed.
     *
     * @param groundItems
     */
    private void dropKeyCard(Array<Item> groundItems, float elapsedTime) {
        if (keyCardDropped || keyCardHolder == null || !keyCardHolder.isFullyFed()) {
            return;
        }

        Item keyCard = new Item(ItemType.KEY_CARD);
        keyCard.getSprite().setSize(24f, 24f);
        keyCard.getSprite().setOriginCenter();
        keyCard.setCentre(keyCardHolder.getCentre().cpy());

        groundItems.add(keyCard);
        keyCardDropped = true;
        droppedCard = keyCard;
        cardDropTime = elapsedTime;
        announce("Wait, did that goose just dropped its key card?!");
    }

    /**
     * Collects the key card if student didn't collect it in 15s.
     */
    private void autoPickCard(
            float elapsedTime,
            Student student,
            Array<Item> groundItems) {
        if (droppedCard == null) {
            return;
        }
        if (student.hasSpecialItem(ItemType.KEY_CARD)) {
            droppedCard = null;
            return;
        }
        if (elapsedTime - cardDropTime < AUTO_PICK_CARD_DELAY) {
            return;
        }
        if (student.addItem(droppedCard)) {
            groundItems.removeValue(droppedCard, true);
            droppedCard = null;
        }
    }

    private void checkKeyCardPickup(Student student) {
        if (!keyCardPickupAnnounced && student.hasSpecialItem(ItemType.KEY_CARD)) {
            keyCardPickupAnnounced = true;

            announce("Key Card collected.\n Return to Central Hall's entrance.");
        }
    }

    /**
     * When the required time elapsed, unlock the UFO event.
     *
     * @param dt          dt since the previous update
     * @param elapsedTime elapsed time, supply by session
     * @param student     player
     * @param projectiles active projectiles in game world
     */
    @Override
    public void update(
            float dt,
            float elapsedTime,
            Student student,
            Array<Projectile> projectiles,
            Array<Item> groundItems) {
        if (eventState == EventState.UNAVAILABLE && elapsedTime >= UNLOCK_TIME) {
            eventState = EventState.AVAILABLE;
            announce(UNLOCK_STRING);
        }
        super.update(dt, elapsedTime, student, projectiles, groundItems);

        if (eventState != EventState.ACTIVATING) {
            return;
        }
        if (spawnedAlienGeese == 0) {
            nextSpawnTime = elapsedTime;
        }

        while (spawnedAlienGeese < ALIEN_GOOSE_COUNT && elapsedTime >= nextSpawnTime) {
            spawnAlienGeese(student);
            nextSpawnTime += SPAWN_INTERVAL;
        }

        for (int i = alienGeese.size - 1; i >= 0; i--) {
            Goose goose = alienGeese.get(i);

            boolean eating = gooseBehaviour.reactToItems(
                    goose, alienGeese, groundItems, dt);

            dropKeyCard(groundItems, elapsedTime);

            // Use goose.tick() resets the eating timer, hence skip it while eating
            if (!eating) {
                goose.tick(dt);
            }

            if (!goose.isHarmless()
                    && goose.collidesWith(student)
                    && student.onGooseContact()) {
                SfxMusic.playSFX(SfxMusic.studentHit, 0.5f);
                goose.attack();
            }

            if (goose.isDispersed()) {
                alienGeese.removeIndex(i);
            }
        }

        gooseBehaviour.maintainGooseGap(alienGeese);
        autoPickCard(elapsedTime, student, groundItems);
        checkKeyCardPickup(student);
    }

    /**
     * Check palyer at correct place and event availability
     *
     * @param student the player
     * @return
     */
    @Override
    public boolean canTrigger(Student student) {
        return eventState == EventState.AVAILABLE && super.canTrigger(student);
    }

    /**
     * Activate the event
     *
     * @param student the player
     */
    @Override
    public void triggerEvent(Student student) {
        if (!canTrigger(student)) {
            return;
        }

        if (!beginEvent("Central Hall activated")) {
            return;
        }
        eventState = EventState.ACTIVATING;
    }

    /**
     * Try to board when the player return to the entrance with goose key card.
     *
     * @param student
     * @return
     */
    public boolean boarding(Student student) {
        if (eventState != EventState.ACTIVATING
                || !student.hasSpecialItem(ItemType.KEY_CARD)
                || !Intersector.overlaps(student.getCollision(), getTriggerArea())) {
            return false;
        }

        eventState = EventState.ESCAPING;
        return true;
    }

    public void completeEscape() {
        if (eventState != EventState.ESCAPING) {
            return;
        }

        if (finishEvent(true, 0, "You escaped abord this UFO")) {
            eventState = EventState.COMPLETED;
        }
    }

    /**
     * Draws the entrance when event avaliable.
     *
     * @param shape
     */
    @Override
    public void drawGlow(ShapeRenderer shape) {
        if (eventState == EventState.AVAILABLE) {
            super.drawGlow(shape);
        }
    }

    /**
     * Draws alien geese.
     */
    @Override
    public void draw(SpriteBatch batch) {
        for (Goose goose : alienGeese) {
            goose.draw(batch);
        }
    }

    /**
     * Return event state.
     *
     * @return return event state.
     */
    public EventState getEventState() {
        return eventState;
    }

    /**
     * Disposes texture
     */
    @Override
    public void dispose() {
        alienGeese.clear();
        keyCardHolder = null;
        droppedCard = null;

        if (alienGooseTexture != null) {
            alienGooseTexture.dispose();
            alienGooseTexture = null;
        }
        super.dispose();
    }

    /**
     * Reset the event, change the UFO event into unavailable
     */
    @Override
    public void reset() {
        super.reset();
        eventState = EventState.UNAVAILABLE;

        spawnedAlienGeese = 0;
        nextSpawnTime = 0f;
        keyCardHolder = null;
        keyCardDropped = false;
        keyCardPickupAnnounced = false;
        droppedCard = null;
        cardDropTime = 0f;

        if (alienGeese != null) {
            alienGeese.clear();
        }
    }

}
