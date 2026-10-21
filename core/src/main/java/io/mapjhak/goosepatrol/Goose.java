package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

// Goose class manages a single goose, the titular enemy of the game.

public class Goose extends Entity {
    private float energy;
    private float energyMax;
    private boolean isFlying;

    private static final String GOOSE_IMAGE_PATH = "goose.png";

    Goose(float maxHealth) {
        super(
            new Texture(GOOSE_IMAGE_PATH),
            new Vector2(0.0f, 0.0f)
        );
    }

    // Gets the energy of the goose.
    float getEnergy() {
        return energy;
    }

    // sets the value of energy. ensures that this stays between
    // 0.0f and energyMax.
    void setEnergy(float newEnergy) {
        energy = MathUtils.clamp(
            newEnergy,
            0.0f,
            energyMax
        );
    }

    boolean getFlying() { return isFlying; }
    void setFlying(boolean newStatus) { isFlying = newStatus; }

    // changes not health.
    void changeEnergy(float deltaEnergy) {
        this.setEnergy(energy + deltaEnergy);
    }

    // tick for the Goose class. does nothing so far.
    @Override
    void tick(float dt) {};
}

