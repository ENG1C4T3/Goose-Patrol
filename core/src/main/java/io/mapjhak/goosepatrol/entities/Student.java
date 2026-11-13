package io.mapjhak.goosepatrol.entities;

// Student Class, implements the controllable protagonist of the game.

// The student class is the player character.
// It stores the inventory, the sanity bar, handles movement, aiming and item use.
// It does not read the keyboard or mouse itself,
// StudentController does it, so this class stays easy to test and reuse.

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.components.ItemType;
import io.mapjhak.goosepatrol.components.SfxMusic;

// Movement

public class Student extends Entity {

    // pixels per second at full sanity
    private static final float BASE_SPEED = 150.0f;

    // speed multiplier at zero sanity
    private static final float MIN_SPEED_FACTOR = 0.6f;

    private static final float FRICTION = 0.95f;

    private static final float ACCELERATION_RATE = 10f;
    private static final float DECCELERATION_RATE = 25f;

    // sanity(no health bar)
    private static final float MAX_SANITY = 100.0f;

    // below this the student is "flustered"
    private static final float FLUSTERED_THRESHOLD = 30.0f;

    // short safe windows after a goose bumps into the student
    private static final float GOOSE_CONTACT_SANITY_LOSS = 5.0f;

    // seconds
    private static final float STARTLED_DURATION = 1.0f;

    // sprite flickers oer second while startled
    private static final float FLICKER_RATE = 10.0f;

    // items
    public static final int MAX_INVENTORY_SIZE = 10;

    // pixels per second
    private static final float THROW_SPEED = 100.0f;

    private static final ItemType[] STARTING_ITEMS = {
        ItemType.RUBBER_CHICKEN,
        ItemType.SLICE_OF_BREAD,
        ItemType.SLICE_OF_BREAD,
        ItemType.SLICE_OF_BREAD
    };

    // visuals
    private static final String TEXTURE_PATH = "student.png";

    // hitbox radius relative to sprite size
    private static final float HITBOX_SCALE = 0.35f;

    // regular arrays suffice as student has fixed inventory.
    private final Item[] items = new Item[MAX_INVENTORY_SIZE];

    private int selectedSlot = 0;
    private int itemsUsed = 0;

    private float sanity = MAX_SANITY;
    private float startledTimer = 0.0f;

    private Vector2 moveVelocity = new Vector2();
    private final Vector2 moveDirection = new Vector2();
    private Rectangle movementBounds = null;

    private boolean flusteredCheck = false;

     public Student(Vector2 spawnPoint) {
        this(loadTexture(), spawnPoint);
    }

    private Student(Texture texture, Vector2 spawnPoint) {
        super(texture, spawnPoint.cpy(), 0.0f, hitboxRadius(texture));

        for (ItemType type : STARTING_ITEMS) {
            addItem(new Item(type));
        }
    }

    // Movement and Aiming

    // sets the direction the student wants to walk in(0. 0) means stand still.
    public void setMoveDirection(Vector2 pos) {
        moveDirection.set(pos);

        // normalise so walking diagonally is not faster than walking straight.
        if (!moveDirection.isZero()) {
            moveDirection.nor();
        }
    }

    public Vector2 getMoveDirection() {
        return moveDirection;
    }


    // turns the student towards a point in world coordinates.
    // rotation is in radians, 0 = right, counter-clockwise like libGDX.
    public void aimAt(Vector2 aim) {
        // the cursor is exactly on the student so keep the old aim.
        if (aim.epsilonEquals(getCentre(), 2.0f)) {
            return;
        }

        setRotation(
            aim.cpy().sub(getCentre()).angleRad()
        );
    }

    // Set the student's movement bounds. pass null to remove bound.
    public void setMovementBounds(Rectangle bounds) {
        movementBounds = (bounds == null) ? null : new Rectangle(bounds);
    }

    // the speed drops as sanity drops so getting mobbed has a cost without a "game over" health bar.
    public float getCurrentSpeed() {
        float sanityRatio = sanity / MAX_SANITY;
        return  BASE_SPEED * MathUtils.lerp(MIN_SPEED_FACTOR, 1.0f, sanityRatio);
    }

    // Sanity

    public float getSanity() {
        return sanity;
    }

    public float getMaxSanity() {
        return MAX_SANITY;

    }

    // keeps sanity between 0 and MAX_SANITY
    public void setSanity(float newSanity) {
        sanity = MathUtils.clamp(newSanity, 0.0f, MAX_SANITY);
    }

    public void changeSanity(float deltaSanity) {
        setSanity(sanity + deltaSanity);
    }

    public boolean isFlustered() {
        return sanity < FLUSTERED_THRESHOLD;
    }

    public boolean isStartled() {
        return startledTimer > 0.0f;
    }

    // call this when a goose touches the student.
    // returns true if sanity was lost so the caller can play a sound.
    // while startled more contact is ignored. this stops a crowd of geese from draining all sanity in a single frame.
    public boolean onGooseContact() {
        if (isStartled()) {
            return false;
        }
        changeSanity(-GOOSE_CONTACT_SANITY_LOSS);
        startledTimer = STARTLED_DURATION;
        return true;
    }

    // Item Methods

    // returns false if the inventory is full or the item is null.
    public boolean addItem(Item item) {
        if (item == null) {
            return false;
        }
        for (int idx = 0; idx < MAX_INVENTORY_SIZE; ++idx) {
            if (items[idx] == null) {
                items[idx] = item;
                return true;
            }
        }
        return false; // every slot is full
    }

    // returns null if there is no item at that index.
    public Item getItem(int index) {
        if (!isValidSlot(index)) {
            return null;
        }
        return items[index];
    }

    public Item[] getItems() {
        return items;
    }

    public void removeItem(int index) {
        if (!isValidSlot(index)) {
            return ;
        }

        for (int i = index; i < MAX_INVENTORY_SIZE - 1; ++i) {
            items[i] = items[i + 1];
        }

        items[MAX_INVENTORY_SIZE - 1] = null;

        // move slot back to first slot with an item (or the first slot if there's none)
        while (getSelectedItem() == null && selectedSlot > 0) selectedSlot--;
    }

    // selects an inventory slot, ignores slots that hold no item.
    public void selectedSlot(int index) {
        if (isValidSlot(index)) {
            selectedSlot = index;
        }
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    // gets the item selected by the player.
    public Item getSelectedItem() {
        return getItem(selectedSlot);
    }

    public int getItemsUsed() {
        return itemsUsed;
    }

    public boolean getLandingPoint(Vector2 out) {
        Item item = getSelectedItem();
        if (item == null || !item.data.isProjectile) {
            return false;
        }

        float distance = THROW_SPEED * item.data.projectileLifetime;
        out.set(MathUtils.cos(getRotation()), MathUtils.sin(getRotation()));
        out.scl(distance).add(getCentre());
        return true;
    }

    // throws the selected item in the aim direction.
    // returns the new Projectile or null if the item cannot be thrown.
    public Projectile throwSelectedItem() {
        Item item = getSelectedItem();
        if (item == null || !item.data.isProjectile) {
            return null;
        }

        // inventory items sit at (0, 0) move it to the student first because Projectile copies its start position from the item.
        // cpy() makes sure the projectile never moves the student.
        item.setCentre(getCentre().cpy());
        item.setRotation(getRotation());

        Projectile projectile = item.toProjectile(this, THROW_SPEED);
        removeItem(selectedSlot);
        itemsUsed++;
        SfxMusic.itemThrow.play(0.3f);
        return projectile;
    }


    // eats or uses the selected item for its sanity gain.
    // returns true if an item was consumed.
    public boolean consumeSelectedItem() {
        Item item = getSelectedItem();
        if (item == null || !item.data.isConsumable) {
            return false;
        }

        changeSanity(item.data.sanityGain);
        removeItem(selectedSlot);
        itemsUsed++;
        SfxMusic.studentConsume.play(0.5f);
        return true;
    }


    // tick for the Student class. moves the student and updates to look.
    @Override
    public void tick(float dt) {
        if (startledTimer > 0.0f) {
            startledTimer = Math.max(0.0f, startledTimer - dt);
        }

        Vector2 targetVelocity = new Vector2(moveDirection).scl(getCurrentSpeed());

        float frictionRate = moveDirection.isZero() ? DECCELERATION_RATE : ACCELERATION_RATE;

        moveVelocity.lerp(targetVelocity, Math.min(1.0f, frictionRate*dt));

        // usually the convention is to use Vector2 for positions
        // But in this case the code is much cleaner by just using two floats.
        float newX = getCentre().x + moveVelocity.x * dt;
        float newY = getCentre().y + moveVelocity.y * dt;

        if (movementBounds != null) {
            // clamp with the radius so the whole hitbox stays inside.
            float radius = getCollision().radius;
            newX = MathUtils.clamp(newX, movementBounds.x + radius, movementBounds.x + movementBounds.width - radius);
            newY = MathUtils.clamp(newY, movementBounds.y + radius, movementBounds.y + movementBounds.height - radius);
        }

        setCentre(new Vector2(newX, newY));

        updateAppearance();

        boolean flustered = isFlustered();
        if (flustered && !flusteredCheck) {
            SfxMusic.studentFluster.play(0.5f);
        }
        flusteredCheck = flustered;
    }

    // private helpers.
    private boolean isValidSlot(int index) {
        return index >= 0 && index < MAX_INVENTORY_SIZE;
    }

    // gives visual feedback for the student's state. the customer asked for,
    // every event to use more than one medium so this pairs with,
    // the sound that the caller plays when onGooseContact returns true.
    private void updateAppearance() {
        float green = 1.0f;
        float blue = 1.0f;
        float alpha = 1.0f;

        if (isFlustered()) {
            // red tint when sanity is low.
            green = 0.55f;
            blue = 0.55f;
        }
        if (isStartled()) {
            // flicker on ad off while the safe window lasts.
            boolean faded = ((int) (startledTimer * FLICKER_RATE)) % 2 == 0;
            alpha = faded ? 0.35f : 1.0f;
        }

        getSprite().setColor(1.0f, green, blue, alpha);
    }

    // loads student.png. if the file is missing, it draws a simple placeholder so the game still runs before the art is ready.

    private static Texture loadTexture() {
        FileHandle file = Gdx.files.internal(TEXTURE_PATH);
        if (file.exists()) {
            return new Texture(file);
        }

        Pixmap pixmap = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.ROYAL);
        pixmap.fillCircle(16, 16, 14);
        pixmap.setColor(Color.WHITE);
        pixmap.fillCircle(21,12,3);

        // eye, so the facing is visible.
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;

    }

    // a hitbox a bit smaller than the sprite feels fair in a bullet hell style game.
    private static float hitboxRadius(Texture texture) {
        return Math.min(texture.getWidth(), texture.getHeight()) * HITBOX_SCALE * 0.5f;
    }

}
