package io.mapjhak.goosepatrol.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

// ItemData is a class specifically for storing information about items and
// retrieving them. This way, each item's data is neatly contained and doesn't
// have to be generated for each possible case. It also neatly contains the data
// transfer from items to projectiles

public class ItemData {
    // all members are public as this is a data storage class
    // and not an actual object with internal state.

    // getters and setters here wouldn't be sensible to implement.

    // basic information
    public Texture texture;
    public String name;
    public ItemType type;
    public float rarityPercent; // a rarity percentage from 0 to 100.

    // information about how the item is used
    public boolean isProjectile; // if true, item is throwable (can turn to projectile)
    public boolean isConsumable; // if true, item can be consumed (for some sanity gain)
    public float projectileLifetime; // how long it takes for the projectile to land back as an (active) item. !! set to a negative value to never land.
    public float pickUpRadius; // sets the radius at which item will get "picked up" by student
    public float itemLifetime; // the lifetime of the item after its activated (throwable + landing items only)
    public float sanityGain; // if consumed, how much does this item increase your sanity?
    
    // how the item affects geese
    public float gooseAttractionRadius;
    public float gooseScareRadius;

    public ItemData(
        Texture texture,
        String name,
        ItemType type,
        float rarityPercent,
        boolean isProjectile,
        boolean isConsumable,
        float projectileLandTime,
        float pickUpRadius,
        float itemLifetime,
        float sanityGain,
        float gooseAttractionRadius,
        float gooseScareRadius
    ) {
        this.texture = texture;
        this.name = name;
        this.rarityPercent = rarityPercent;
        this.type = type;
        this.isProjectile = isProjectile;
        this.isConsumable = isConsumable;
        this.projectileLifetime = projectileLandTime;
        this.pickUpRadius = pickUpRadius;
        this.itemLifetime = itemLifetime;
        this.sanityGain = sanityGain;
        this.gooseAttractionRadius = gooseAttractionRadius;
        this.gooseScareRadius = gooseScareRadius;
    }

    public static ItemData sliceOfBread = new ItemData(
        new Texture(Gdx.files.internal("bread-slice.png")),
        "Slice of Bread",
        ItemType.SLICE_OF_BREAD,
        0.0f,
        true,
        true,
        0.8f,
        5.0f,
        20.0f,
        10.0f,
        80.0f,
        0.0f
    );

    public static ItemData rubberChicken = new ItemData(
        new Texture(Gdx.files.internal("rubber-chicken.png")),
        "Rubber Chicken",
        ItemType.RUBBER_CHICKEN,
        100.0f,
        true,
        false,
        0.3f,
        5.0f,
        5.0f,
        0.0f,
        0.0f,
        100.0f
    );

    // missing item. this is returned by ItemData.getFromType
    // if it can't find the given item type.
    public static ItemData missingItem = new ItemData(
        new Texture(Gdx.files.internal("item_missing.png")),
        "MISSING ITEM",
        ItemType.MISSING_ITEM,
        -1.0f,
        false,
        false,
        -10.0f,
        0.0f,
        100.0f,
        0.0f,
        0.0f,
        0.0f
    );

    public static ItemData getFromType(ItemType type) {
        switch (type) {
            case SLICE_OF_BREAD: return sliceOfBread;
            case RUBBER_CHICKEN: return rubberChicken;
            default: return missingItem;
        }
    }
}