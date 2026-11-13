package io.mapjhak.goosepatrol.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;


// Goose class. one hungry goose, the main "enemy" of the game.
// Geese never get hurt. they get fed instead and a full goose calms down and walk away.
// GooseManager creates the geese and tells them about food and scares so this class only decides how goose reacts.

public class Goose extends Entity {

    // what the goose doing rn
    enum State {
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
    private static final float CHASE_SPEED = 100.0f; // also used for walking to food
    private static final float FLEE_SPEED = 160.0f;
    private static final float LEAVE_SPEED = 80.0f;

    // timers in seconds
    private static final float DIGEST_DURATION = 4.0f; // ignores food for this long after eating
    private static final float FLEE_DURATION = 3.0f;
    private static final float LEAVE_DURATION = 3.0f;
    private static final float EAT_DURATION = 3.0f;
    // hitbox radius compared to the sprite size, same as the student
    private static final float HITBOX_SCALE = 0.35f;


    private final Student target;
    private State state = State.CHASING;
    private float satiety = 0.0f;

    private float digestTimer = 0.0f;
    private float stateTimer = 0.0f; // counts down while FLEEING or LEAVING
    private float eatTimer = 0.0f;

    public float attackTimer = 0.0f;
    public float walkTimer = 0.0f;

    private final Vector2 foodPosition = new Vector2();
    private final Vector2 scarePosition = new Vector2();

    // reused every frame for the movemnt step so no noew objects each tick
    private final Vector2 movement = new Vector2();

    // the texture comes from GooseManager so all geese can share one
    // geese keep spawning during the game and loading a new texture for every goose would waste memory
    public Goose(TextureRegion textureRegion, Vector2 spawnPoint, Student target) {
        super(textureRegion, spawnPoint.cpy(), 0.0f, hitboxRadius(textureRegion));
        this.target = target;
    }

    // Reactions

    // tell the goose there is food at this point
    // it only cares if it is chasing and not still digesting
    public void distractTo(Vector2 food) {
        if (state != State.CHASING || isDigesting()) {
            return;
        }
        foodPosition.set(food);
        state = State.DISTRACTED;
    }


    // the food it was walking to is gone(e.g. another goose at it)
    public void forgetFood() {
        if (state == State.DISTRACTED) {
            state = State.CHASING;
        }
    }

    // attacks player (for visuals only)
    public void attack() {
        attackTimer = 0.0f;
        walkTimer = 0.0f;
    }


    public boolean wantsFood() {
        return (state == State.CHASING || state == State.DISTRACTED) && !isDigesting();
    }

    // idk if this is best practise but i call this every frame 
    // the goose is touching food it wants instead of tick()
    public boolean eat(float dt) {
        eatTimer += dt;
        if (eatTimer < EAT_DURATION) {
            return false;
        }
        return feed();
    }

    // removes the food
    public boolean feed() {
        if (!wantsFood()) {
            return false;
        }

        satiety = Math.min(satiety + FOOD_SATIETY, MAX_SATIETY);

        if (satiety >= MAX_SATIETY) {
            state = State.LEAVING;
            stateTimer = LEAVE_DURATION;
        } else {
            // not full yet, so it goes back to the student for a while
            // this stops the player from just spamming food
            state = State.CHASING;
            digestTimer = DIGEST_DURATION;
        }
        return true;

    }

    // something scary happened at this point, a full goose doesn't care
    // getting scared again while fleeing starts the timer again
    public void scareFrom(Vector2 point) {
        if (state == State.LEAVING) {
            return;
        }
        scarePosition.set(point);
        state = State.FLEEING;
        stateTimer = FLEE_DURATION;
    }

    // Getters

    public State getState() {
        return state;
    }

    public float getSatiety() {
        return satiety;
    }

    public float getMaxSatiety() {
        return MAX_SATIETY;
    }

    public boolean isDigesting() {
        return digestTimer > 0.0f;
    }

    // a leaving goose is calm so touching it cost no sanity
    public boolean isHarmless() {
        return state == State.LEAVING;
    }


    // true once a leaving foose has walked away, GooseManager then removes it
    public boolean isDispersed() {
        return state == State.LEAVING && stateTimer <= 0.0f;
    }


    // tick for the Goose class, moves the goose based on its state
    @Override 
    public void tick(float dt) {
        if (isDispersed()) {
            return; // already gone, waiting to be removed
        }

        // tracks the goose eating time
        eatTimer = 0.0f;
        attackTimer += dt;
        walkTimer += dt * getSpeed() / 100.0f;

        if (digestTimer > 0.0f) {
            digestTimer = Math.max(0.0f, digestTimer - dt);
        }

        switch (state) {
            case CHASING:
                moveTowards(target.getCentre(), CHASE_SPEED, dt);       
                getSprite().setColor(1.0f, 1.0f, 1.0f, 1.0f);         
                break;
        
            case DISTRACTED:
                // it touches the food (and eats it) before reaching the middle, 
                // so getting to the middle while still distracted means the food is gone
                getSprite().setColor(1.0f, 0.9f, 0.6f, 1.0f);
                if (moveTowards(foodPosition, CHASE_SPEED, dt)) {
                    state = State.CHASING;
                }
                break;

            case FLEEING:
                moveAwayFrom(scarePosition, FLEE_SPEED, dt);
                getSprite().setColor(0.5f, 0.8f, 1.0f, 1.0f);
                stateTimer -= dt;
                if (stateTimer <= 0.0f) {
                    state = State.CHASING;
                }
                break;

            case LEAVING:
                getSprite().setColor(0.6f, 0.6f, 0.6f, 1.0f);
                moveAwayFrom(target.getCentre(), LEAVE_SPEED, dt);
                stateTimer -= dt;
                break;

        }
    }

    public float getSpeed() {
        switch (state) {
            case CHASING: return CHASE_SPEED;
            case DISTRACTED: return CHASE_SPEED;
            case FLEEING: return FLEE_SPEED;
            case LEAVING: return LEAVE_SPEED;
            default: return 0.0f;
        }
    }

    // Private Helpers


    // walks straight towards a point, returns true once it gets there
    private boolean moveTowards(Vector2 point, float speed, float dt) {
        float step = speed *dt;
        movement.set(point).sub(getCentre());
        boolean arrives = movement.len() <= step;

        // limit() means it stops on the point instead of walking past it
        movement.limit(step);
        applyMovement();
        return arrives;
    }


    // walks straight away from a point
    private void moveAwayFrom(Vector2 point, float speed,float dt) {
        movement.set(getCentre()).sub(point);
        if (movement.isZero()) {
            // standing right on the point so any direction will do
            movement.setToRandomDirection();
        }
        movement.setLength(speed * dt);
        applyMovement();
    }


    // moves by the movemnt vector and turns the sprite to face the way it walks
    // moveCentre keeps the sprite and hitbox in the same place
    // the sprite is flipped, not rotated so the goose never turns upside down
    // goose.png should face right
    private void applyMovement() {
        moveCentre(movement);
        if (movement.x != 0.0f) {
            getSprite().setRotation(movement.angleDeg());
        }
    }


    // a hitbox a bit smaller than the sprite feels fair
    private static float hitboxRadius(Texture texture) {
        return Math.min(texture.getWidth(), texture.getHeight()) * HITBOX_SCALE * 0.5f;
    }

    private static float hitboxRadius(TextureRegion textureRegion) {
        return Math.min(textureRegion.getRegionWidth(), textureRegion.getRegionHeight()) * HITBOX_SCALE * 0.5f;
    }
}
