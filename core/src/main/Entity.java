import java.util.Vector;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Circle;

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
        this.sprite = new Sprite(texture);
        // ! setCenter ALIGNS WITH CIRCLE'S CENTRE. USE IT INSTEAD OF setPosition
        this.sprite.setCenter(centre.x, centre.y);
        this.collision = new Circle(centre, radius);

        this.centre = centre;
        this.rotation = rotation;
    }

    // texture and position only case
    Entity(
        Texture texture,
        Vector2 position
    ) {
        Entity(texture, position, 0.0f, 0.0f);
        this.radius = Math.min(this.sprite.getHeight(), this.sprite.getWidth());
    }

    // texture only case
    Entity(
        Texture texture
    ) {
        Entity(texture, Vector2(0.0f, 0.0f));
    }

    // getters and setters. boring, but necessary.
    // if the need comes, checks can be added to them later.
    Sprite getSprite() { return this.sprite; }
    Circle getCollision() { return this.collision; }
    Vector2 getCentre() { return this.centre; }
    float getRotation() { return this.rotation; }

    void setCentre(Vector2 newCentre) { this.centre = newCentre; }
    void setRotation(Vector2 newRotation) { this.rotation = newRotation; }
    void setTexture(Texture newTexture) {
        this.sprite.setTexture(newTexture);
    }

    // other Entity methods

    // checks if entity collides with another Entity
    boolean collidesWith(Entity otherEntity) {
        // TODO: check if both checks are really necessary
        return
        this.collision.overlaps(
            otherEntity.collision
        ) ||
        this.collision.contains(
            otherEntity.collision
        );
    }

    // draws the Entity's corresponding Sprite to a SpriteBatch.
    void draw(SpriteBatch batch) {
        this.sprite.draw(batch);
    }

    // moves in the current rotation by a given amount
    void moveFacing(float distance) {
        this.centre.add(
            distance * Math.cos(this.rotation),
            distance * Math.sin(this.rotation)
        );
    }

    // tick class. does nothing for the entity class.
    // inheriting classes override tick to do their own stuff.
    void tick(float dt) {};
}
