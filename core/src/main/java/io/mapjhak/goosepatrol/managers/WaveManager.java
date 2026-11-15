package io.mapjhak.goosepatrol.managers;

import io.mapjhak.goosepatrol.components.Wave;

public class WaveManager {

    // how long each wave lasts
    private static final float WAVE_DURATION = 60f;

    private GooseManager gooseManager;
    private Wave[] waves = Wave.values();

    private int currentWave = -1;
    private float timePassed = 0f;
    private boolean gameFinished = false;

    // countdown shown after clearing a wave, and how long "Incoming!" stays up
    private static final float COMPLETED_COUNTDOWN = 10f;
    private static final float INCOMING_DURATION = 3f;

    private boolean waveCleared = false;
    private String message = "";
    private float messageTimer = 0f;
    private boolean showCountdown = false;


    public WaveManager(GooseManager gooseManager) {
        this.gooseManager = gooseManager;
    }


    public void start() {
        // dont start it twice
        if (currentWave != -1) {
            return;
        }

        currentWave = 0;
        if (DebugManager.debugMode) System.out.println("Current wave: " + getWaveNumber());
        gooseManager.spawnWave(waves[currentWave]);
    }


    public void update(float dt) {
        // if the game hasny started or is already finished do nothing
        if (currentWave == -1 || gameFinished) {
            return;
        }

        timePassed += dt;
        messageTimer -= dt;

        // all geese gone before the next wave is due
        if (!waveCleared && gooseManager.isClear()) {
            // cap @ 5
            if (currentWave == waves.length - 1) {
                gameFinished = true;
                return;
            }

            waveCleared = true;
            message = "Wave " + getWaveNumber() + " Completed!";
            messageTimer = Math.min(COMPLETED_COUNTDOWN, WAVE_DURATION - timePassed);
            showCountdown = true;
        }

        
        // next wave only ever starts on schedule, cleared or not
        boolean countdownOver = waveCleared && messageTimer <= 0f;
        if (timePassed < WAVE_DURATION && !countdownOver) {
            return;
        }

        // cap @ 5
        if (currentWave == waves.length - 1) {
            return;
        }

        // go to next wave
        currentWave++;
        timePassed = 0.f;
        waveCleared = false;
        message = "Wave " + getWaveNumber() + " Incoming!";
        messageTimer = INCOMING_DURATION;
        showCountdown = false;
        if (DebugManager.debugMode) System.out.println("Current wave: " + getWaveNumber()); // debug
        gooseManager.spawnWave(waves[currentWave]);
    }

    // wave text for the hud, empty when theres nothing to show
    public String getMessage() {
        if (messageTimer <= 0f) {
            return "";
        }

        if (showCountdown) {
            return message + " " + (int) Math.ceil(messageTimer);
        }

        return message;
    }

    // ++
    public int getWaveNumber() {
        return currentWave + 1;
    }


    public float getRemainingTime() {
        // stop it going negative
        if (WAVE_DURATION - timePassed < 0) {
            return 0f;
        }

        return WAVE_DURATION - timePassed;
    }


    public boolean isFinished() {
        return gameFinished;
    }
}