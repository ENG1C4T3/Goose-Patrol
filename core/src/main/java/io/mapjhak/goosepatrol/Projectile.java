package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Texture;

enum ItemType {
    ITEM1,
    ITEM2;
}
// remove after item gets its own ItemType enum.

// Projectile class implements the active versions of Items that move
// in a given direction.

public class Projectile extends Entity {
    ItemType itemType;
    boolean gooseAttracting; // if true, geese follow this projectile
    boolean gooseScaring; // if true, goose run away from this projectile
    float speed;

    // remove after player gets own class
    static Entity player = new Entity(null);

    Projectile(
        ItemType itemType,
        boolean gooseAttracting,
        boolean gooseScaring,
        float speed,
        Student student
    ) {
        super(new Texture("goose_test.png"));
        this.speed = speed;
        this.gooseAttracting = gooseAttracting;
        this.gooseScaring = gooseScaring;
        this.itemType = itemType;

        this.setRotation(student.getRotation());
    }

    // TODO: add a constructor that creates a Projectile from the Item class.

    boolean collidesWith(Entity entity) {
        return entity.collidesWith(this);
    }

    @Override
    void tick(float dt) {
        this.moveFacing(dt * speed);
    }
}
