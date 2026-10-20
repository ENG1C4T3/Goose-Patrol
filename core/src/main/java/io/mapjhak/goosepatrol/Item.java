package io.mapjhak.goosepatrol;

/*
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
*/
import com.badlogic.gdx.math.Vector2;

public class Item extends Entity {
    ItemData data;
    boolean active = false;

    Item(ItemType type) {
        super(
            // makeTexture(),
            ItemData.getFromType(type).texture,
            new Vector2(0.0f, 0.0f),
            0.0f,
            16.0f
        );
        
        data = ItemData.getFromType(type);
    }

    // creates item from projectile
    Item(Projectile projectile) {
        super(
            projectile.getSprite().getTexture(),
            projectile.getCentre(),
            projectile.getRotation(),
            projectile.getCollision().radius
        );

        active = true;
        data = projectile.data;  
    }

    // sets item to a certain colour
    // commented out for now

    /*
    private static Texture makeTexture() {
        Pixmap pixmap = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        pixmap.setColor(1.0f, 0.8f, 0.0f, 1.0f);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }
    */

    Projectile toProjectile(Student student, float speed) {
        return new Projectile(this, speed, student);
    }

    @Override 
    void tick(float dt) {}

}
