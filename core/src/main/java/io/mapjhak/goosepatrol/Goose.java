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


    // how full the goose is. every goose starts hungry at 0
    private static final float MAX_SATIETY = 100.0f;
    private static final float FOOD_SATIETY = 40.0f; // 3 pieces of food fill a goose


    // speed is pixels per second. the student walks at 90 to 150,
    // so a calm student can get away but a flustered one gets caught.
    private static final float CHASE_SPEED = 110.0f; // also used for walking to food
    private static final float FLEE_SPEED = 160.0f;
    private static final float LEAVE_SPEED = 80.0f;

    // timers in seconds
    private static final float DIGEST_DURATION = 4.0f; // ignores food for this long after eating
    private static final float FLEE_DURATION = 2.0f;
    private static final float LEAVE_DURATION = 3.0f;
    // hitbox radius compared to the sprite size, same as the student
    private static final float HITBOX_SCALE = 0.35f;


    private final Student target;
    private State state = State.CHASING;
    private float satiety = 0.0f;

    private float digestTimer = 0.0f;
    private float stateTimer = 0.0f; // counts down while FLEEING or LEAVING

    private final Vector2 foodPosition = new Vector2();
    private final Vector2 scarePosition = new Vector2();


    // reused every frame for the movemnt step so no noew objects each tick
    private final Vector2 movement = new Vector2();

}
