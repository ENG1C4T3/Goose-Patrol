package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.MathUtils;

// Entity Class
    // Entity stores a sprite, a collision Shape2D (canonically a circle), and
    // its position and rotation.
    // It is a generic class for any kind of object that requires a texture and
    // collision detection.
    // The other classes (Goose, Item, Projectile, and Student) extend Entity to
    // implement their features.

public class Entity {

    private Sprite sprite;
    private Circle collision;
    private Vector2 centre;
    private float rotation;

    // Java doesn't support default values for parameters
    // Thus, a polymorphic solution is used instead

    // All parameters available
    Entity(
        Texture texture,
        Vector2 centre,
        float rotation,
        float radius
    ) {
        sprite = new Sprite(texture);
        
        // Note for future editors. If you need to edit a sprite,
        // It may make more sense for you to set its centre
        // The Sprite.setPosition method bases itself off of the lower right corner.
        sprite.setCenter(centre.x, centre.y);
        collision = new Circle(centre, radius);

        this.centre = centre;
        this.rotation = rotation;
    }

    // Entity with texture and centre only.
    // Rotation is set to 0.0f, and the collision body is generated from
    // the sprite.
    Entity(
        Texture texture,
        Vector2 centre
    ) {
        sprite = new Sprite(texture);
        sprite.setCenter(centre.x, centre.y);
        collision = new Circle(centre, 1.0f);

        this.centre = centre;
        rotation = 0.0f;

        collision.setRadius(
            Math.min(this.sprite.getHeight(), this.sprite.getWidth()) * 0.5f
        );
    }

    // Texture only.
    // Rotation is set to 0.0f, and the collision body is generated from
    // the sprite. The position is set to (0, 0).
    Entity(
        Texture texture
    ) {
        sprite = new Sprite(texture);
        centre = new Vector2(0.0f, 0.0f);

        sprite.setCenter(centre.x, centre.y);
        collision = new Circle(centre, 1.0f);

        rotation = 0.0f;

        collision.setRadius(
            Math.min(this.sprite.getHeight(), this.sprite.getWidth()) * 0.5f
        );
    }

    // Getters
    Sprite getSprite()    { return sprite; }
    Circle getCollision() { return collision; }
    Vector2 getCentre()   { return centre; }
    float getRotation()   { return rotation; }

    // Setters
    void setCentre(Vector2 newCentre) {
        centre = newCentre;
        sprite.setCenter(newCentre.x, newCentre.y);
        collision.setPosition(newCentre);
    }
    void setRotation(float newRotation) {
        rotation = newRotation;
        sprite.setRotation(newRotation * MathUtils.radiansToDegrees);
    }
    
    void setTexture(Texture newTexture) {
        sprite.setTexture(newTexture);
    }

    // Entity Methods

    // Check if Entity collides with another given Entity
    boolean collidesWith(Entity otherEntity) {
        return
        collision.overlaps(
            otherEntity.collision
        ) ||
        collision.contains(
            otherEntity.collision
        );
    }

    // Draw the Entity's corresponding Sprite to a SpriteBatch.
    void draw(SpriteBatch batch) {
        sprite.draw(batch);
    }

    // Moves in the current rotation by a given amount
    void moveFacing(float distance) {
        setCentre(centre.add(
            distance * MathUtils.cos(this.rotation),
            distance * MathUtils.sin(this.rotation)
        ));
    }

    // Moves the centre by a given Vector2
    void moveCentre(Vector2 dv) {
        setCentre(
            centre.add(dv)
        );
    }

    // Tick class. does nothing for the entity class.
    // inheriting classes @Override tick to do their own actions.
    // Takes in a parameter dt, describing time since last frame (in seconds)
    void tick(float dt) {};
}
