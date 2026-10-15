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
            makeTexture(),
            new Vector2(0.0f, 0.0f),
            0.0f,
            16.0f
        );
        this.itemType = type;
    }

    private static Texture makeTexture() {
        Pixmap pixmap = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        pixmap.setColor(1.0f, 0.8f, 0.0f, 1.0f);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    Projectile toProjectile(Student student, float speed) {
        return new Projectile(itemType, isGooseAttracting, isGooseScaring, speed, student );

    }

    @Override 
    void tick(float dt) {}

}
