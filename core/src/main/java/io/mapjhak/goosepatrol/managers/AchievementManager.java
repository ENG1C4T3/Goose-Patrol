package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.*;
import io.mapjhak.goosepatrol.components.Achievement;
import io.mapjhak.goosepatrol.components.SfxMusic;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Objects;


/**
 * AchievementManager is the class that reads, stores and unlocks all achievements
 * in the game.
 * Mainly used by:
 * - GameManager (to unlock achievements during a game)
 * - AchievementScreen (to display the current unlocked achievements)
 * - WorldRenderer (to display a message to the screen when unlocking an achievement)
 * <p>
 * It stores all data in each Achievement class in a JSON file that is passed
 * in its creation.
 */
public class AchievementManager {
    private final int NUMBER_OF_ACHIEVEMENTS = 12;
    private static final Achievement[] achievements = new Achievement[12];
    private int achievementsGot = 0;

    private final String achievementFile;

    private static final float MESSAGE_DURATION = 2.0f;
    private String message = "";
    private float messageTimer = 0f;


    public AchievementManager(String path) {
        achievementFile = path;
        parseData(achievementFile);
        saveAchievements();
    }

    /**
     * Reads a JSON file and initializes all achievements with the JSON data.
     *
     * @param path the file path to read the JSON data from
     */
    public void parseData(String path) {
        String jsonString = Gdx.files.internal(path).readString();
        JsonValue jAchievements = new JsonReader().parse(jsonString);

        for (int i = 0; i < NUMBER_OF_ACHIEVEMENTS; i++) {
            JsonValue jAchievement = jAchievements.get(i);
            Achievement achievement = new Achievement();

            achievement.setName(jAchievement.getString("name"));
            achievement.setTitle(jAchievement.getString("title"));
            achievement.setDescription(jAchievement.getString("description"));
            achievement.setRank(jAchievement.getInt("rank"));
            achievement.setScore(jAchievement.getInt("score"));
            achievement.setMultiplier(jAchievement.getInt("multiplier"));
            achievement.setUnlocked(jAchievement.getString("unlocked"));
            achievement.setGotThisGame(false);

            if (achievement.isUnlocked()) {
                achievementsGot++;
            }
            achievements[i] = achievement;
        }
    }

    /**
     * @return an array of all Achievement objects in the game
     */
    public Achievement[] getAllAchievements() {
        return achievements;
    }

    /**
     * Returns the achievement with the name of the string given
     *
     * @param name the name of the achievement to return
     * @return an Achievement object
     */
    public Achievement getAchievement(String name) {
        for (int i = 0; i < NUMBER_OF_ACHIEVEMENTS; i++) {
            if (Objects.equals(achievements[i].getName(), name)) {
                return achievements[i];
            }
        }
        return null;
    }

    /**
     * Returns the achievement in the array with the index given
     *
     * @param index The index of the Achievement object
     * @return an Achievement object
     */
    public Achievement getAchievement(int index) {
        return achievements[index];
    }

    /**
     * Returns the current message.
     * Returns empty string if the message timer has run out.
     *
     * @return a String containing the current message
     */
    public String getMessage() {
        return messageTimer > 0f ? message : "";
    }

    /**
     * Ticks down message timer
     */
    public void passTime(float dt) {
        messageTimer -= dt;
    }

    /**
     * Makes it so all achievements can give points again
     */
    public void newGame() {
        for (int i = 0; i < NUMBER_OF_ACHIEVEMENTS; i++) {
            achievements[i].setGotThisGame(false);
        }
    }

    /**
     * Unlocks an achievement.
     * Gives points if not unlocked this game.
     * If achievement hasn't been unlocked before,
     * updates message to be displayed on screen.
     *
     * @param name The name of the achievement
     */
    public void unlockAchievement(String name) {
        Achievement achievement = getAchievement(name);
        if (!achievement.wasGotThisGame()) {
            if (achievement.getScore() > 0) {
                GameSession.addScore(achievement.getScore());
            }
            GameSession.multiplyScore(achievement.getMultiplier());
            achievement.setGotThisGame(true);
        }
        if (!achievement.isUnlocked()) {
            achievement.setUnlocked("yes");
            achievementsGot++;
            SfxMusic.playSFX(SfxMusic.achievementGet, 1);
            message = "Achievement unlocked! (" + achievement.getTitle() + ")";
            messageTimer = MESSAGE_DURATION;
            saveAchievements();
        }
    }

    /**
     * Locks all achievements
     */
    public void resetAchievements() {
        for (int i = 0; i < NUMBER_OF_ACHIEVEMENTS; i++) {
            achievements[i].setUnlocked("no");
        }
        achievementsGot = 0;
        saveAchievements();
    }

    /**
     * Saves achievements to JSON file.
     */
    public void saveAchievements() {
        Json json = new Json();
        String text = json.toJson(achievements);
        try (FileWriter fileWriter = new FileWriter(achievementFile, false)) {
            fileWriter.write(json.prettyPrint(text));
        } catch (IOException e) {
            System.out.println("An error occurred when writing to achievement file");
        }
    }
}
