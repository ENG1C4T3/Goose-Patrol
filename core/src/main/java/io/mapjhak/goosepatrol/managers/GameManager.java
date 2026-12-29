package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.mapjhak.goosepatrol.components.*;
import io.mapjhak.goosepatrol.entities.Goose;
import io.mapjhak.goosepatrol.entities.Projectile;
import io.mapjhak.goosepatrol.entities.Student;

import java.util.Objects;

/**
 * GameManager is the class that manages most aspects of the gameplay itself,
 * keeping track of Geese through
 * {@link io.mapjhak.goosepatrol.managers.GooseManager},
 * the student using {@link io.mapjhak.goosepatrol.entities.Student}, etc.
 *
 * It is used by {@link io.mapjhak.goosepatrol.screens.GameScreen} which
 * properly
 * adds all the UI elements to it
 */

public class GameManager {
    private final GameSession gameSession = new GameSession();
    private final WorldRenderer worldRenderer;
    private final StudentController studentController;
    private final GameWorld gameWorld;
    private final SessionStats sessionStats = new SessionStats();
    private final AchievementManager achievementManager = new AchievementManager("data/achievements.json");
    public final Viewport viewport = new ExtendViewport(400.0f, 300.0f);

    /**
     * The {@link com.badlogic.gdx.graphics.g2d.SpriteBatch} used for rendering
     * everything
     * in the game
     */
    private final SpriteBatch spriteBatch = new SpriteBatch();

    private final GameMap gameMap = new GameMap(MapSettings.getMapFile(), spriteBatch);

    /**
     * True if the mouse is hovering over the user interface.
     */
    private boolean mouseOverUi = false;

    public GameManager() {
        gameWorld = new GameWorld(gameMap, sessionStats);
        studentController = new StudentController(
                gameWorld.getStudent(),
                viewport);
        worldRenderer = new WorldRenderer(viewport,
                spriteBatch,
                gameMap,
                gameWorld.getStudent(),
                studentController,
                gameWorld.getGooseManager(),
                gameWorld.getWaveManager(),
                gameWorld.getHiddenEventManager(),
                achievementManager,
                gameWorld.getGroundItems(),
                gameWorld.getProjectiles(),
                gameWorld.getCentralHall());
    }

    public void startGame() {
        if (!gameSession.startGame()) {
            return;
        }

        gameWorld.placeStartingMapItems();

        gameWorld.startWaves();

        achievementManager.newGame();

        if (!gameSession.isRunning()) {
            pause();
        }
    }

    /**
     * Places an item on the ground.
     *
     * @param type     the type of item to add
     * @param position where to place the item
     */
    public void createGroundItem(ItemType type, Vector2 position) {
        gameWorld.createGroundItem(type, position);
    }

    /**
     * Uses an item based on what needs to be done.
     */
    public void useItem() {
        if (gameSession.isRunning()) {
            gameWorld.useItem();
        }
    }

    public float getElapsedTime() {
        return gameSession.getElapsedTime();
    }

    public float getTimeLimit() {
        return gameSession.getTimeLimit();
    }

    public float getRemainingTime() {
        return gameSession.getRemainingTime();
    }

    public boolean isRunning() {
        return gameSession.isRunning();
    }

    public void setMouseOverUi(boolean overUi) {
        mouseOverUi = overUi;
    }

    public void toggleRunning() {
        if (gameSession.shouldUpdate()) {
            pause();
        } else {
            resume();
        }
    }

    /**
     * @return how many waves it has been
     */
    public int getWaveNumber() {
        return gameWorld.getWaveManager().getWaveNumber();
    }

    /**
     * @return how much time until this wave is over
     */
    public float getWaveRemainingTime() {
        return gameWorld.getWaveManager().getRemainingTime();
    }

    /**
     * @return how many items in total were used this game
     */
    public int getItemsUsed() {
        return gameWorld.getStudent().getItemsUsed();
    }

    /**
     * @param type the type to filter by
     * @return how many items of the type were used this game
     */
    public int getItemsUsed(ItemType type) {
        return gameWorld.getStudent().getItemsUsed(type);
    }

    public Student getStudent() {
        return gameWorld.getStudent();
    }

    public Array<Goose> getGeese() {
        return gameWorld.getGooseManager().getGeese();
    }

    /**
     * @return how many events are triggered
     */
    public int getEventsTriggered() {
        return gameWorld.getHiddenEventManager().getTriggeredCount();
    }

    /**
     * @return how many events there are in total
     */
    public int getEventCount() {
        return gameWorld.getHiddenEventManager().getEventCount();
    }

    public int getEventScore() {
        return gameWorld.getHiddenEventManager().getScore();
    }

    public String getEventMessage() {
        return gameWorld.getHiddenEventManager().getMessage();
    }

    public boolean gameOver() {
        return gameSession.gameOver();
    }

    public String getEndMessage() {
        return gameSession.getEndMessage(
                gameWorld.getStudent().getSanity());
    }

    public AchievementManager getAchievementManager() { return achievementManager; }

    public void tick(float dt) {
        if (!gameSession.shouldUpdate()) {
            return;
        }

        dt *= DebugManager.speedFactor;

        if (gameSession.isCutscene()) {
            gameWorld.tickCutscene(dt);

            if (gameWorld.isUFOEscaped()) {
                gameSession.finishUfoEscape();
            }
            return;
        }

        achievementManager.passTime(dt);

        gameSession.tick(dt);

        Projectile possibleProjectile = studentController.update(mouseOverUi);

        gameWorld.tick(
                dt,
                gameSession.getElapsedTime(),
                possibleProjectile);

        gameSession.checkGameOver(
                gameWorld.areWavesFinished(),
                gameWorld.getStudent().getSanity());

        if (gameSession.isRunning()
                && gameWorld.tryUFOEscape()) {
            gameSession.startCutscene();
        }

        checkAchievements();
    }

    /**
     *   Checks if achievement conditions have been fulfilled and unlocks them
     */
    private void checkAchievements() {

        // Escaped I achievement
        String endMessage = gameSession.getState().toString();
        if (gameSession.gameOver() && !Objects.equals(endMessage, "SANITY_RUNOUT")) {
            achievementManager.unlockAchievement("Easy_Win");
        }

        // TODO: IMPLEMENT NORMAL_WIN

        // TODO: IMPLEMENT HARD_WIN

        // TODO: IMPLEMENT EVENT_1

        // TODO: IMPLEMENT EVENT_2

        // Quacken achievement
        if (sessionStats.getEventTriggeredByType(HiddenEvent.EventType.BOSS_GOOSE) != 0) {
            achievementManager.unlockAchievement("Boss_Goose");
        }

        // What...? achievement
        if (gameWorld.getCentralHall().isEndingStarted()) {
            achievementManager.unlockAchievement("UFO_Escape");
        }

        // Ooh Shiny achievement
        int coinsCollected = sessionStats.getMoneyCollected();
        int totalCoins = MapItemData.MONEY.itemCount;
        if (coinsCollected == totalCoins) {
            achievementManager.unlockAchievement("Get_All_Coins");
        }

        // Just One More achievement
        int currentCrispsUsed = 0;
        if (sessionStats.getItemUsedByType(ItemType.CRISPS) > currentCrispsUsed) {
            if (sessionStats.getLastDamageHealed() == 0) {
                achievementManager.unlockAchievement("Full_Sanity_Eat");
            }
        }

        // Close Call achievement
        if (gameWorld.areWavesFinished() && (gameSession.getRemainingTime() < 10) ) {
            achievementManager.unlockAchievement("Few_Seconds_Remaining");
        }

        // Untouchable achievement
        if (gameSession.gameOver() && sessionStats.getDamageTakenCount() == 0) {
            achievementManager.unlockAchievement("No_Damage");
        }

        // Greedy
        if (gameSession.hasWon() && sessionStats.getGooseSatiate() == 0) {
            achievementManager.unlockAchievement("No_Goose_Fed");
        }
    }

    /**
     * Renders the world, followed by debug information.
     */
    public void render() {
        worldRenderer.render(
                gameSession.isRunning(),
                gameSession.getElapsedTime());

        if (DebugManager.debugMode) {
            DebugManager.tick(
                    this,
                    gameWorld.getHiddenEventManager(),
                    gameMap.getWalls());
        }
    }

    public boolean shouldUpdate() {
        return gameSession.shouldUpdate();
    }

    /**
     * Pauses game
     */
    public void pause() {
        gameSession.pause();
        gameWorld.pauseSounds();
    }

    /**
     * Resumes game
     */
    public void resume() {
        gameSession.resume();
        if (gameSession.isRunning()) {
            gameWorld.resumeSounds();
        }
    }

    /**
     * Stops game
     */
    public void stop() {
        gameWorld.stopSounds();
    }

    /**
     * Disposes of resources no longer needed.
     */
    public void dispose() {
        gameWorld.dispose();
        worldRenderer.dispose();
    }
}
