package io.mapjhak.goosepatrol.managers;

import io.mapjhak.goosepatrol.components.ScoreData;
import io.mapjhak.goosepatrol.screens.GameScreen;

/**
 * Keeps track of the state and timing of one game session.
 */
public class GameSession {

    /**
     * Time since the beginning of the game.
     */
    private float elapsedTime = 0f;

    /**
     * How much time the player has in total.
     */
    private final float timeLimit = 300f;



    public enum SessionState {
        NOT_STARTED,
        PAUSED,
        RUNNING,
        CUTSCENE,
        FINISHED
    }

    public enum EndReason {
        NONE,
        SANITY_RUNOUT,
        TIME_SURVIVED,
        WAVES_RUNOUT,
        UFO_ESCAPE
    }

    private static int totalScore = 0;
    private EndReason endReason = EndReason.NONE;
    private SessionState stateBeforePause = SessionState.RUNNING;
    private SessionState state = SessionState.NOT_STARTED;

    public boolean startGame() {
        if (state != SessionState.NOT_STARTED) {
            return false;
        }

        endReason = EndReason.NONE;
        stateBeforePause = SessionState.RUNNING;
        state = SessionState.PAUSED;
        totalScore = 0;
        elapsedTime = 0f;

        return true;
    }

    /**
     * Updates the time since the beginning of the game.
     */
    public void tick(float dt) {
        if (state != SessionState.RUNNING) {
            return;
        }
        if (elapsedTime < timeLimit) {
            elapsedTime += dt;

            if (elapsedTime > timeLimit) {
                elapsedTime = timeLimit;
            }
        }
    }

    public float getElapsedTime() {
        return elapsedTime;
    }

    public float getTimeLimit() {
        return timeLimit;
    }

    public float getRemainingTime() {
        return timeLimit - elapsedTime;
    }

    public static void addScore(int scoreToAdd) {
        totalScore += scoreToAdd;
    }

    public static void multiplyScore(int scoreToMultiply) {
        totalScore = totalScore * scoreToMultiply;
    }

    public SessionState getState() {
        return state;
    }

    public void pause() {
        if (state == SessionState.RUNNING || state == SessionState.CUTSCENE) {
            stateBeforePause = state;
            state = SessionState.PAUSED;
        }
    }

    public void resume() {
        if (state == SessionState.PAUSED) {
            state = stateBeforePause;
        }
    }

    public boolean isRunning() {
        return state == SessionState.RUNNING;
    }

    public boolean shouldUpdate() {
        return state == SessionState.RUNNING
                || state == SessionState.CUTSCENE;
    }

    public boolean isCutscene() {
        return state == SessionState.CUTSCENE;
    }

    public boolean startCutscene() {
        if (state != SessionState.RUNNING) {
            return false;
        }

        state = SessionState.CUTSCENE;
        return true;
    }

    public void finishUfoEscape() {
        if (state != SessionState.CUTSCENE) {
            return;
        }

        endReason = EndReason.UFO_ESCAPE;
        state = SessionState.FINISHED;
    }

    public void checkGameOver(boolean wavesFinished, float sanity) {
        if (!isRunning()) {
            return;
        }

        if (sanity <= 0f) {
            endReason = EndReason.SANITY_RUNOUT;
        } else if (elapsedTime >= timeLimit) {
            endReason = EndReason.TIME_SURVIVED;
        } else if (wavesFinished) {
            endReason = EndReason.WAVES_RUNOUT;
        } else {
            return;
        }

        state = SessionState.FINISHED;

        if (endReason == EndReason.WAVES_RUNOUT) {
            int timeRemaining = (int) (timeLimit - elapsedTime);
            addScore(timeRemaining * ScoreData.TIME_REMAINING.score);
        }
    }

    public boolean hasWon() { return gameOver() && (endReason != EndReason.SANITY_RUNOUT); }

    public boolean gameOver() {
        return state == SessionState.FINISHED;
    }

    public static int getTotalScore() {
        return totalScore;
    }

    /**
     * Returns the appropriate ending message based on how the game ended.
     */
    public String getEndMessage(float sanity) {
        switch (endReason) {
            case SANITY_RUNOUT:
                return "Your sanity ran out!";
            case TIME_SURVIVED:
                return "You survived!";
            case WAVES_RUNOUT:
                return "All waves cleared!";
            case UFO_ESCAPE:
                return "You escaped aboard Central Hall!";
            default:
                return "";
        }
    }
}
