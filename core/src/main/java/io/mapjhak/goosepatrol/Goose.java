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

}
