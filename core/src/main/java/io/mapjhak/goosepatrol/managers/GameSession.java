package io.mapjhak.goosepatrol.managers;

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
        FINISHED
    }

    private SessionState state = SessionState.NOT_STARTED;

    public boolean startGame() {
        if (state != SessionState.NOT_STARTED) {
            return false;
        }
        state = SessionState.PAUSED;
        elapsedTime = 0f;

        return true;
    }

    /**
     * Updates the time since the beginning of the game.
     */
    public void tick(float dt) {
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

    public SessionState getState() {
        return state;
    }

    public void pause() {
        if (state == SessionState.RUNNING) {
            state = SessionState.PAUSED;
        }
    }

    public void resume() {
        if (state == SessionState.PAUSED) {
            state = SessionState.RUNNING;
        }
    }

    public boolean isRunning() {
        return state == SessionState.RUNNING;
    }

    public void checkGameOver(boolean wavesFinished, float sanity) {
        if (!isRunning()) {
            return;
        }
        if (elapsedTime >= timeLimit || wavesFinished || sanity == 0) {
            state = SessionState.FINISHED;
        }
    }

    public boolean gameOver() {
        return state == SessionState.FINISHED;
    }

    /**
     * Returns the appropriate ending message based on how the game ended.
     */
    public String getEndMessage(float sanity) {
        if (sanity == 0) {
            return "Your sanity ran out!";
        }

        if (elapsedTime >= timeLimit) {
            return "You survived!";
        }

        return "All waves cleared!";
    }
}