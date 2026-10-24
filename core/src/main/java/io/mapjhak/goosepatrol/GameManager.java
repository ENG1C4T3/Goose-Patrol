package io.mapjhak.goosepatrol;

import com.badlogic.gdx.utils.Array;

public class GameManager {

    private Student student;
    private Array<Goose> geese;
    private HiddenEventManager hiddenEventManager;

    private float elapsedTime = 0f;
    private final float timeLimit = 300f;
    private int itemsUsed = 0;

    private boolean isPaused = true;
    private boolean gameOver = false;


    public GameManager(Student student, Array<Goose> geese,
                       HiddenEventManager hiddenEventManager) {
        this.student = student;
        this.geese = geese;
        this.hiddenEventManager = hiddenEventManager;
    }


    public void startGame() {
        elapsedTime = 0f;
        itemsUsed = 0;
    }

    public void pauseGame() {
        isPaused = true;
    }

    public void resumeGame() {
        isPaused = false;
    }


    public void useItem() {
        itemsUsed = itemsUsed+1;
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


    public int getItemsUsed() {
        return itemsUsed;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public Student getStudent() {
        return student;
    }

    public Array<Goose> getGeese() {
        return geese;
    }

    public int getEventsTriggered() {
        return hiddenEventManager.getTriggeredCount();
    }


    public boolean gameOver() {
        return gameOver;
    }


    public void tick(float dt) {
        if (elapsedTime < timeLimit) {
            elapsedTime += dt;

            if (elapsedTime > timeLimit) {
                elapsedTime = timeLimit;
            }
        }

        student.tick(dt);

        for (Goose goose : geese) {
            goose.tick(dt);
        }

        hiddenEventManager.checkEvents(student.getCollision());
    }  

}