package io.mapjhak.goosepatrol;


// Student Class. implements the controllable protagonist of the game
// Note that many other fields could eventually be introduced.

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Student extends Entity {

    private float sanity;
    private float sanityMax;
    private Array<Item> items;

    // Test constructor, note items is initialised to empty rather than the starting items and
    // both sanity and sanityMax are 0
    public Student(float initSanityMax){
        super(
            new Texture("Student.png"),
            new Vector2(.0f, .0f)
        );
        items = new Array<Item>();
        sanity = 0;
        sanityMax = initSanityMax;
    }

    // Sanity Methods
    float getSanity() {return sanity;}
    void setSanity(float newSanity) {this.sanity = newSanity;}
    void changeSanity(float deltaSanity) {
        setSanity(MathUtils.clamp(sanity + deltaSanity, .0f, sanityMax));
    }

    // Item Methods
    void addItem(Item item) {
        items.add(item);
    }

    Item getItem(int index) {
        return items.get(index);
    }

    Array<Item> getItems() {
        return items;
    }

    void removeItem(int index) {
        items.removeIndex(index);
    }

    // tick for the Student class. does nothing so far.
    @Override 
    void tick(float dt) {}




}
