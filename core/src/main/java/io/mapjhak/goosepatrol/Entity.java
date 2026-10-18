package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.MathUtils;

// The Entity class combines a Sprite with a collision Circle. It also stores
// information about position and rotation.
public class Entity {

    // private fields the entity class stores
    private Sprite sprite;
    private Circle collision;
    private Vector2 centre;
    private float rotation;

    // Java sadly doesn't support default parameters, so I have to resort to
    // a polymorphic solution

    // all parameters case
    Entity(
        Texture texture,
        Vector2 centre,
        float rotation,
        float radius
    ) {
        sprite = new Sprite(texture);
        // ! setCenter ALIGNS WITH CIRCLE'S CENTRE. USE IT INSTEAD OF setPosition
        sprite.setCenter(centre.x, centre.y);
        collision = new Circle(centre, radius);

        this.centre = centre;
        this.rotation = rotation;
    }

    // texture and position only case
    Entity(
        Texture texture,
        Vector2 centre
    ) {
        sprite = new Sprite(texture);
        // ! setCenter ALIGNS WITH CIRCLE'S CENTRE. USE IT INSTEAD OF setPosition
        sprite.setCenter(centre.x, centre.y);
        collision = new Circle(centre, 1.0f);

        this.centre = centre;
        rotation = 0.0f;

        collision.setRadius(
            Math.min(this.sprite.getHeight(), this.sprite.getWidth())
        );
    }

    // texture only case
    Entity(
        Texture texture
    ) {
        sprite = new Sprite(texture);
        // ! setCenter ALIGNS WITH CIRCLE'S CENTRE. USE IT INSTEAD OF setPosition
        centre = new Vector2(0.0f, 0.0f);

        sprite.setCenter(centre.x, centre.y);
        collision = new Circle(centre, 1.0f);

        rotation = 0.0f;

        collision.setRadius(
            Math.min(this.sprite.getHeight(), this.sprite.getWidth()) * 0.5f
        );
    }

    // getters and setters. boring, but necessary.
    // if the need comes, checks can be added to them later.
    Sprite getSprite() { return sprite; }
    Circle getCollision() { return collision; }
    Vector2 getCentre() { return centre; }
    float getRotation() { return rotation; }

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

    // other Entity methods

    // checks if entity collides with another Entity
    boolean collidesWith(Entity otherEntity) {
        // TODO: check if both checks are really necessary
        return
        collision.overlaps(
            otherEntity.collision
        ) ||
        collision.contains(
            otherEntity.collision
        );
    }

    // draws the Entity's corresponding Sprite to a SpriteBatch.
    void draw(SpriteBatch batch) {
        sprite.draw(batch);
    }

    // moves in the current rotation by a given amount
    void moveFacing(float distance) {
        centre.add(
            distance * MathUtils.cos(this.rotation),
            distance * MathUtils.sin(this.rotation)
        );
    }

    // moves the centre by a given Vector2
    void moveCentre(Vector2 dv) {
        setCentre(
            centre.add(dv)
        );
    }

    // tick class. does nothing for the entity class.
    // inheriting classes override tick to do their own stuff.
    void tick(float dt) {};
}
