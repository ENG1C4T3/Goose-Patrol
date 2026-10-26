package io.mapjhak.goosepatrol;

// remove after item gets its own ItemType enum.

// Projectile class implements the active versions of Items that move
// in a given direction.

public class Projectile extends Entity {
    ItemData data;
    float lifetime;
    float speed;

    Projectile(
        ItemType type,
        float moveSpeed,
        Student student
    ) {
        super(
            ItemData.getFromType(type).texture
        );
        speed = moveSpeed;
        data = ItemData.getFromType(type);
        lifetime = ItemData.getFromType(type).projectileLifetime;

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

        data = item.data;
        lifetime = item.data.projectileLifetime;

        speed = moveSpeed;
        setRotation(student.getRotation());
    }

    boolean collidesWith(Entity entity) {
        return entity.collidesWith(this);
    }

    @Override
    void tick(float dt) {
        moveFacing(dt * speed);
        lifetime -= dt;
    }
}
