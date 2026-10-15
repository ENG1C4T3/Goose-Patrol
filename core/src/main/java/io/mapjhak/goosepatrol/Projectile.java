package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Texture;
// remove after item gets its own ItemType enum.

// Projectile class implements the active versions of Items that move
// in a given direction.

public class Projectile extends Entity {
    ItemType itemType;
    boolean gooseAttracting; // if true, geese follow this projectile
    boolean gooseScaring; // if true, goose run away from this projectile
    float speed;

    Projectile(
        ItemType itemType,
        boolean isGooseAttracting,
        boolean isGooseScaring,
        float moveSpeed,
        Student student
    ) {
        super(new Texture("goose_test.png"));
        speed = moveSpeed;
        gooseAttracting = isGooseAttracting;
        gooseScaring = isGooseScaring;
        this.itemType = itemType;

        setRotation(student.getRotation());
    }

    // creates projectile from item.
    Projectile(Item item, float moveSpeed, Student student) {
        super(
            item.getSprite().getTexture(),
            item.getCentre(),
            item.getRotation(),
            item.getCollision().radius
        );

        itemType = item.itemType;
        gooseAttracting = item.isGooseAttracting;
        gooseScaring = item.isGooseScaring;

        speed = moveSpeed;
        setRotation(student.getRotation());
    }

    boolean collidesWith(Entity entity) {
        return entity.collidesWith(this);
    }

    @Override
    void tick(float dt) {
        moveFacing(dt * speed);
    }
}
