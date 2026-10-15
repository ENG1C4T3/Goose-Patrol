package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;

public class Item extends Entity {
    ItemType itemType;
    boolean isProjectile;
    boolean isGooseAttracting;
    boolean isGooseScaring;
    float sanityGain;
    boolean active = false;



    Item(ItemType type) {
        super(
            // makeTexture(),
            loadTexture(type),
            new Vector2(0.0f, 0.0f),
            0.0f,
            16.0f
        );
        this.itemType = type;
    }

    // creates item from projectile
    Item(Projectile projectile, boolean isActive) {
        super(
            projectile.getSprite().getTexture(),
            projectile.getCentre(),
            projectile.getRotation(),
            projectile.getCollision().radius
        );

        active = isActive;
        isGooseAttracting = projectile.gooseAttracting;
        isGooseScaring = projectile.gooseScaring;
        sanityGain = 0.0f; // TODO: change this once we have a proper item indexing system
        
    }

    // sets item to a certain colour
    private static Texture makeTexture() {
        Pixmap pixmap = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        pixmap.setColor(1.0f, 0.8f, 0.0f, 1.0f);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private static Texture loadTexture(ItemType type) {
        switch (type) {
            case ITEM_1:
                return new Texture("item1_test.png");
            case ITEM_2:
                return new Texture("item2_test.png");
            default:
                return makeTexture();
        }
    }

    Projectile toProjectile(Student student, float speed) {
        return new Projectile(itemType, isGooseAttracting, isGooseScaring, speed, student );
    }

    @Override 
    void tick(float dt) {}

}
