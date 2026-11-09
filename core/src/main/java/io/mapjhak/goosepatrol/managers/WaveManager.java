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


    public WaveManager(GooseManager gooseManager) {
        this.gooseManager = gooseManager;
    }


    public void start() {
        // dont start it twice
        if (currentWave != -1) {
            return;
        }

        currentWave = 0;
        System.out.println("Current wave: " + getWaveNumber()); // debug
        gooseManager.spawnWave(waves[currentWave]);
    }


    public void update(float dt) {
        // if the game hasny started or is already finished do nothing
        if (currentWave == -1 || gameFinished) {
            return;
        }

        timePassed += dt;

        // wait until all geese are gone or timer runs out
        if (!gooseManager.isClear() && timePassed < WAVE_DURATION) {
            return;
        }

        // cap @ 5
        if (currentWave == waves.length - 1) {
            gameFinished = true;
            return;
        }

        // go to next wave
        currentWave++;
        timePassed = 0f;
        System.out.println("Current wave: " + getWaveNumber()); // debug
        gooseManager.spawnWave(waves[currentWave]);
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