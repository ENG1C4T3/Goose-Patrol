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
    public float rarityPercent;

    // information about how the item is used
    public boolean isProjectile;
    public boolean isConsumable;
    public float pickUpRadius;
    public float itemLifetime;
    
    // how the item affects geese
    public float gooseAttractionRadius;
    public float gooseScareRadius;

    public ItemData(
        Texture texture,
        String name,
        float rarityPercent,
        boolean isProjectile,
        boolean isConsumable,
        float pickUpRadius,
        float itemLifetime,
        float gooseAttractionRadius,
        float gooseScareRadius
    ) {
        this.texture = texture;
        this.name = name;
        this.rarityPercent = rarityPercent;
        this.isProjectile = isProjectile;
        this.isConsumable = isConsumable;
        this.pickUpRadius = pickUpRadius;
        this.itemLifetime = itemLifetime;
        this.gooseAttractionRadius = gooseAttractionRadius;
        this.gooseScareRadius = gooseScareRadius;
    }

    public static ItemData item_1 = new ItemData(
        new Texture("item1_test.png"),
        "Item I",
        0.0f,
        true,
        false,
        5.0f,
        5.0f,
        10.0f,
        0.0f
    );

    public static ItemData item_2 = new ItemData(
        new Texture("item2_test.png"),
        "Item II",
        100.0f,
        true,
        false,
        10.0f,
        10.0f,
        0.0f,
        10.0f
    );

    // missing item. this is returned by ItemData.getFromType
    // if it can't find the given item type.
    public static ItemData item_missing = new ItemData(
        new Texture("item_missing.png"),
        "MISSING ITEM",
        -1.0f,
        false,
        false,
        0.0f,
        0.0f,
        0.0f,
        0.0f
    );

    static ItemData getFromType(ItemType type) {
        switch (type) {
            case ITEM_1: return item_1;
            case ITEM_2: return item_2;
            default: return item_missing;
        }
    }
}