package io.mapjhak.goosepatrol;


// Student Class. implements the controllable protagonist of the game
// Note that many other fields could eventually be introduced.

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

// The student class is the player character. It stores the inventory, the sanity bar, handles movement, aiming and item use.

public class Student extends Entity {

    static final float BASE_SPEED = 150.0f;

    static final float MIN_SPEED_FACTOR = 0.6f;

    static final float MAX_SANITY = 100.0f;

    static final float FLUSTERED_THRESHOLD = 30.0f;

    static final float GOOSE_CONTACT_SANITY_LOSS = 10.0f;

    static final float STARTLED_DURATION = 1.0f;

    static final float FLICKER_RATE = 10.0f;

    static final int MAX_INVENTORY_SIZE = 10;
    
    static final float THROW_SPEED = 320.0f;

    static final ItemType[] STARTING_ITEMS =  { ItemType.ITEM_1, ItemType.ITEM_2};

    private static final String TEXTURE_PATH = "student.png";

    private static final float HITBOX_SCALE = 0.35f;

    private final Array<Item> items = new Array<>();
    private int selectedSlot = 0;
    private int itemUsed = 0;

    private float sanity = MAX_SANITY;
    private float startedTimer = 0.0f;

    private final Vector2 moveDirection = new Vector2();
    private Rectangle movementBounds = null;
    private boolean facingLeft = false;

    Student(Vector2 spawnPoint) {
        this(loadTexture(), spawnPoint);
    }

    private Student(Texture texture, Vector2 spawnPoint) {
        super(texture, spawnPoint.cpy(), 0.0f, hitboxRadius(texture));

        for (ItemType type : STARTING_ITEMS) {
            addItem(new Item(type));
        }
    }


    void setMoveDirection(float x, float y) {
        moveDirection.set(x, y);

        if (!moveDirection.isZero()) {
            moveDirection.nor();
        }
    }

    Vector2 getMoveDirection() {
        return moveDirection;
    }

    void aimAt(float worldX, float worldY) {
        float dx = worldX - getCentre().x;
        float dy = worldY - getCentre().y;

        if (MathUtils.isZero(dx) && MathUtils.isZero(dy)) {
            return ;
        }

        setRotation(MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees);
        facingLeft = dx < 0.0f;
    }

    boolean isFacingLeft() {
        return facingLeft;
    }

    void setMovementBounds(Rectangle bounds) {
        movementBounds = (bounds == null) ? null : new Rectangle(bounds);
    }

    float getCurrentSpeed() {
        float sanityRatio = sanity / MAX_SANITY;
        return  BASE_SPEED * MathUtils.lerp(MIN_SPEED_FACTOR, 1.0f, sanityRatio);
    }





    private float sanity;
    private float sanityMax;
    private Array<Item> items;

    // Test constructor, note items is initialised to empty rather than the starting items and
    // both sanity and sanityMax are 0
    public Student(float initSanityMax){
        super(
            new Texture("Student.png"),
            new Vector2(.0f, .0f)
        );
        items = new Array<Item>();
        sanity = 0;
        sanityMax = initSanityMax;
    }

    // Sanity Methods
    float getSanity() {return sanity;}
    void setSanity(float newSanity) {this.sanity = newSanity;}
    void changeSanity(float deltaSanity) {
        setSanity(MathUtils.clamp(sanity + deltaSanity, .0f, sanityMax));
    }

    // Item Methods
    void addItem(Item item) {
        items.add(item);
    }

    Item getItem(int index) {
        return items.get(index);
    }

    Array<Item> getItems() {
        return items;
    }

    void removeItem(int index) {
        items.removeIndex(index);
    }

    // tick for the Student class. does nothing so far.
    @Override 
    void tick(float dt) {}




}
