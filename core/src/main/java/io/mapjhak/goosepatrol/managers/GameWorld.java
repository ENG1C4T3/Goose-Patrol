package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import io.mapjhak.goosepatrol.components.*;
import io.mapjhak.goosepatrol.entities.*;

import java.util.Objects;
import java.util.Random;

/**
 * Holds and updates the entities and gameplay systems in the world.
 */
public class GameWorld {

    private final GameMap gameMap;
    private final Student student;

    private final GooseManager gooseManager;
    private final WaveManager waveManager;
    private final SessionStats sessionStats;

    private final HiddenEventManager hiddenEventManager;
    private final CentralHallUFOEvent centralHallUFOEvent;
    private final HatEvent hatEvent;

    private final CentralHall centralHall;

    // the bread stash is in bottom right corner near that orange tiles cluster area
    // the boss goose is in the bottom right, more up bottom of the lake
    // but closer to the edge
    private static final Rectangle BREAD_STASH_AREA = new Rectangle(2000.0f, 557.0f, 32.0f, 32.0f);

    private static final Rectangle BOSS_GOOSE_AREA = new Rectangle(624.0f, 560.0f, 32.0f, 32.0f);

    private static final Rectangle CENTRAL_HALL_ENTRANCE = new Rectangle(1040f, 516f, 32f, 40f);

    private static final Rectangle HAT_GOOSE_AREA = new Rectangle(272, 88, 32, 32);

    private boolean canStudentStandHere() {
        return gameMap.collidesWith(student.getCollision())
                && !student.collidesWith(centralHall);
    }

    /**
     * Items that are on the ground.
     */
    public Array<Item> groundItems = new Array<>();

    /**
     * Projectiles that are flying through the air.
     */
    private final Array<Projectile> projectiles = new Array<>();

    public GameWorld(GameMap gameMap, SessionStats sessionStats) {
        this.gameMap = gameMap;
        this.sessionStats = Objects.requireNonNull(
                sessionStats, "sessionStats must not be null");

        this.hiddenEventManager = new HiddenEventManager(this.sessionStats);
        this.student = new Student(
                new Vector2(1088.0f, 288.0f),
                this.sessionStats);

        centralHall = new CentralHall(new Vector2(920f, 536f));

        gooseManager = new GooseManager(
                student,
                new Rectangle(
                        0.0f,
                        0.0f,
                        gameMap.getWidth(),
                        gameMap.getHeight()));

        waveManager = new WaveManager(gooseManager);

        hiddenEventManager.addEvent(
                new HiddenEvent(
                        new Rectangle(BREAD_STASH_AREA),
                        HiddenEvent.EventType.BREAD_STASH));

        hiddenEventManager.addEvent(
                new HiddenEvent(
                        new Rectangle(BOSS_GOOSE_AREA),
                        HiddenEvent.EventType.BOSS_GOOSE));

        centralHallUFOEvent = new CentralHallUFOEvent(
                new Rectangle(CENTRAL_HALL_ENTRANCE));
        hiddenEventManager.addEvent(centralHallUFOEvent);

        hatEvent = new HatEvent(new Rectangle(HAT_GOOSE_AREA), gooseManager);
        hiddenEventManager.addEvent(hatEvent);
    }

    /**
     * WorldRenderer will able to collect it.
     *
     * @return
     */
    public CentralHall getCentralHall() {
        return centralHall;
    }

    public void startWaves() {
        waveManager.start();
    }

    /**
     * Places the starting map items randomly on the map (making sure they are
     * reachable)
     */
    public void placeStartingMapItems() {
        Random random = new Random();

        for (int i = 0; i < ItemType.values().length; i++) {
            for (int j = 0; j < MapItemData.values()[i].itemCount; j++) {
                boolean positionValid = false;
                while (!positionValid) {
                    float randomX = random.nextFloat(gameMap.getWidth());
                    float randomY = random.nextFloat(gameMap.getHeight());

                    Circle itemHitbox = new Circle(randomX, randomY, 10.0f);
                    if (gameMap.collidesWith(itemHitbox)) {
                        createGroundItem(ItemType.values()[i], new Vector2(randomX, randomY));
                        positionValid = true;
                    }
                }

            }
        }
    }

    /**
     * Places an item on the ground.
     */
    public void createGroundItem(ItemType type, Vector2 position) {
        Item item = new Item(type);
        item.setCentre(position);

        groundItems.add(item);
    }

    /**
     * Uses an item based on what needs to be done.
     */
    public void useItem() {
        Item item = student.getSelectedItem();

        if (item.data.isConsumable) {
            student.consumeSelectedItem();
        } else if (item.data.isProjectile) {
            projectiles.add(student.throwSelectedItem());
        }
    }

    /**
     * Updates the world using the supplied game time.
     *
     * @param dt                 time since last frame, after applying the game
     *                           speed
     * @param possibleProjectile projectile produced by input handling,
     *                           or null if none was produced
     */
    public void tick(
            float dt,
            float elapsedTime,
            Projectile possibleProjectile) {

        // move the student and undo the move if it ends up in a wall
        // gameMap.collidesWith() returns true when the spot is free,
        // trying x and y alone lets the student slide along walls
        float oldX = student.getCentre().x;
        float oldY = student.getCentre().y;
        student.tick(dt);

        if (!canStudentStandHere()) {
            float newX = student.getCentre().x;
            float newY = student.getCentre().y;

            student.setCentre(new Vector2(newX, oldY));

            if (!canStudentStandHere()) {
                student.setCentre(new Vector2(oldX, newY));

                if (!canStudentStandHere()) {
                    student.setCentre(new Vector2(oldX, oldY));
                }
            }
        }

        // if there WAS a projectile generated, add it to the list
        // of active projectiles
        if (possibleProjectile != null) {
            projectiles.add(possibleProjectile);
        }

        gooseManager.update(dt, groundItems);

        // Update ground items and try to pick them up.
        for (int idx = groundItems.size - 1; idx >= 0; --idx) {
            Item item = groundItems.get(idx);
            item.tick(dt);

            // Hat has been dropped in the water
            if (item.data.type == ItemType.HAT &&
                !gameMap.collidesWithWater(item.getCollision())) {
                hatEvent.hatInWater();
            }

            boolean canPickUp = item.getCentre().dst(student.getCentre()) < item.data.pickUpRadius
                    && (!item.active | item.data.type == ItemType.HAT);

            if (canPickUp && student.addItem(item)) {
                if (item.data.type == ItemType.MONEY) {
                    sessionStats.recordMoneyCollected();
                }
                groundItems.removeIndex(idx);
                continue;
            }

            // Failed pickups remain on the ground, but expiry still applies.
            if (item.lifetime < 0.0f) {
                groundItems.removeIndex(idx);
            }
        }

        // move each projectile
        // Check if projectile collides with game map, if so find a suitable place to
        // make it land. Can land in water, but not in solid objects.
        for (Projectile projectile : projectiles) {
            float projOldX = projectile.getCentre().x;
            float projOldY = projectile.getCentre().y;
            projectile.tick(dt);

            if (!gameMap.collidesWithBuilding(projectile.getCollision())) {
                float projNewX = projectile.getCentre().x;
                float projNewY = projectile.getCentre().y;

                projectile.setCentre(new Vector2(projNewX, projOldY));

                if (!gameMap.collidesWithBuilding(projectile.getCollision())) {
                    projectile.setCentre(new Vector2(projOldX, projNewY));

                    if (!gameMap.collidesWithBuilding(projectile.getCollision())) {
                        projectile.setCentre(new Vector2(projOldX, projOldY));
                        // In this case the projectile is stuck so must be set for landing
                        projectile.lifetime = -1.0f; // Ensures next tick it is set to a ground item
                    }
                }
            }
        }

        // check hidden event triggers and update the boss fight
        boolean wasUFOEventTriggered = centralHallUFOEvent.isTriggered();

        hiddenEventManager.checkEvents(dt, elapsedTime, student, projectiles, groundItems);

        if (!wasUFOEventTriggered && centralHallUFOEvent.isTriggered()) {
            waveManager.stop();
            gooseManager.dismissAllGeese();
        }

        // check if any projectiles are past their lifetime. if they are
        // turn them into active items.
        for (int idx = projectiles.size - 1; idx >= 0; idx--) {
            if (projectiles.size == 0) {
                break;
            }

            if (projectiles.get(idx).lifetime < 0.0f) {
                groundItems.add(new Item(projectiles.get(idx)));

                if (projectiles.get(idx).data.type == ItemType.RUBBER_CHICKEN) {
                    SfxMusic.playSFX(SfxMusic.rubber, 1.0f);
                }

                projectiles.removeIndex(idx);
                SfxMusic.playSFX(SfxMusic.itemLand, 0.5f);
            }
        }
        waveManager.update(dt);
    }

    /**
     * Records result and updates the ending animation.
     */
    public void tickCutscene(float dt) {
        centralHall.tick(dt);

        if (centralHall.isEndingFinished()) {
            centralHallUFOEvent.completeEscape();
            hiddenEventManager.recordFinishedEvent(centralHallUFOEvent);
        }
    }

    public boolean isUFOEscaped() {
        return centralHall.isEndingFinished();
    }

    public boolean areWavesFinished() {
        return waveManager.isFinished();
    }

    public Student getStudent() {
        return student;
    }

    public GooseManager getGooseManager() {
        return gooseManager;
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }

    public HiddenEventManager getHiddenEventManager() {
        return hiddenEventManager;
    }

    public Array<Item> getGroundItems() {
        return groundItems;
    }

    public Array<Projectile> getProjectiles() {
        return projectiles;
    }

    public void pauseSounds() {
        gooseManager.pauseSounds();
    }

    public void resumeSounds() {
        gooseManager.resumeSounds();
    }

    public boolean tryUFOEscape() {
        if (!centralHallUFOEvent.boarding(student)) {
            return false;
        }

        pauseSounds();
        centralHall.playTheEnding();
        return true;
    }

    public void stopSounds() {
        gooseManager.stopSounds();
    }

    public void dispose() {
        hiddenEventManager.dispose();
        centralHall.dispose();
    }
}
