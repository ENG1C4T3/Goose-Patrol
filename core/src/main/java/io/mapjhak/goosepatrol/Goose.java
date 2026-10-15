package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

// Goose class. implements the titular enemy of the game.
// Note that many other fields could eventually be introduced.

public class Goose extends Entity {
    private float notHealth;
    private float notHealthMax;
    private boolean isFlying;

    Goose(float maxHealth) {
        super(
            new Texture("goose.png"),
            new Vector2(0.0f, 0.0f)
        );
    }

    // more getters and setters.
    float getNotHealth() {
        return notHealth;
    }

    // sets the value of notHealth. ensures that this stays between
    // 0.0f and maxNotHealth.
    void setNotHealth(float newHealth) {
        notHealth = MathUtils.clamp(
            newHealth,
            0.0f,
            notHealthMax
        );
    }

    boolean getFlying() { return isFlying; }
    void setFlying(boolean newStatus) { isFlying = newStatus; }

    // changes not health.
    void changeNotHealth(float deltaNotHealth) {
        this.setNotHealth(notHealth + deltaNotHealth);
    }

    // tick for the Goose class. does nothing so far.
    @Override
    void tick(float dt) {};
}

