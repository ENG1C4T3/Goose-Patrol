package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

// Goose class. one hungry goose, the main "enemy" of the game.
// Geese never get hurt. they get fed instead and a full goose calms down and walk away.
// GooseManager creates the geese and tells them about food and scares so this class only decides how goose reacts.

public class Goose extends Entity {

    // what the goose doing rn
    enum State{
        CHASING, // walking towards the student 
        DISTRACTED, // walking towards food on the ground
        FLEEING, // running awat from something scary
        LEAVING, // full and calm, walking away before it disappears

    }

    private static final float MAX_SATIETY = 100.0f;
    private static final float FOOD_SATIETY = 40.0f;

    private static final float CHASE_SPEED = 110.0f;
    private static final float FLEE_SPEED = 160.0f;
    private static final float LEAVE_SPEED = 80.0f;

    private static final float DIGEST_DURATION = 4.0f;
    private static final float FLEE_DURATION = 2.0f;
    private static final float HITBOX_SCALE = 0.35f;


    private final Student target;
    private State state = State.CHASING;
    private float satiety = 0.0f;

    private float digestTimer = 0.0f;
    private float stateTimer = 0.0f;

}
