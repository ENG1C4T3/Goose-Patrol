package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Texture;

// ItemData is a class specifically for storing information about items and
// retrieving them. This way, each items data is neatly contained and doesn't
// have to be generated for each possible case
public class ItemData {
    // all members are public as this is a data class

    // basic information
    public Texture texture;
    public String name;
    public float rarity;

    // information about how the item is used
    public boolean isProjectile;
    public boolean isConsumable;
    public float pickUpRadius;
    public float itemLifetime;

    // whether the item is currently active
    // eg. items are going to be inactive before the player picks up
    public boolean isActive;
    
    // how the item affects geese
    public float gooseAttractionRadius;
    public float gooseScareRadius;
}
