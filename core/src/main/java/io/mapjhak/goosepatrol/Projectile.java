package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;

enum ItemType {
    ITEM1,
    ITEM2;
}
// remove after item gets its own ItemType enum.

public class Projectile extends Entity {
    ItemType itemType;
    boolean gooseAttracting; // if true, geese follow this projectile
    boolean gooseScaring; // if true, goose run away from this projectile
    Vector2 velocity; // defines the velocity of the projectile

    // remove after player gets own class
    static Entity player = new Entity(null);

    Projectile(
        ItemType itemType,
        boolean gooseAttracting,
        boolean gooseScaring,
        Vector2 initialVelocity
    ) {
        super(new Texture("goose_test.png"));
        this.velocity = initialVelocity;
        this.gooseAttracting = gooseAttracting;
        this.gooseScaring = gooseScaring;
        this.itemType = itemType;
    }

    // TODO: add a constructor that creates a Projectile from the Item class.

    boolean collidesWith(Entity entity) {
        return entity.collidesWith(this);
    }

    @Override
    void tick(float dt) {
        this.moveCentre(velocity.scl(dt));
    }
}
