package io.mapjhak.goosepatrol.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import io.mapjhak.goosepatrol.components.ItemType;
import io.mapjhak.goosepatrol.components.ScoreData;
import io.mapjhak.goosepatrol.components.SfxMusic;
import io.mapjhak.goosepatrol.managers.GameSession;
import io.mapjhak.goosepatrol.managers.SessionStats;

import java.util.Objects;
import java.util.Random;

/**
 * Student class. Stores the player character, its inventory and sanity.
 * Handles movement, aiming and item use. Inputs are managed by
 * {@link io.mapjhak.goosepatrol.components.StudentController}
 */
public class Student extends Entity {

    // pixels per second at full sanity
    private static final float BASE_SPEED = 150.0f;

    // speed multiplier at zero sanity
    private static final float MIN_SPEED_FACTOR = 0.6f;

    private static final float ACCELERATION_RATE = 10f;
    private static final float DECCELERATION_RATE = 25f;

    // sanity works as the student's health
    private static final float MAX_SANITY = 100.0f;

    // below this the student is "flustered"
    private static final float FLUSTERED_THRESHOLD = 30.0f;

    // sanity lost each time a goose touches the student
    private static final float GOOSE_CONTACT_SANITY_LOSS = 10.0f;

    // short safe window after a goose touches the student, in seconds
    private static final float STARTLED_DURATION = 1.0f;

    // sprite flickers per second while startled
    private static final float FLICKER_RATE = 10.0f;

    // How many items the student can carry
    public static final int MAX_INVENTORY_SIZE = Inventory.MAX_INVENTORY_SIZE;

    // pixels per second
    private static final float THROW_SPEED = 100.0f;

    // Delay between drops of bread during bread frenzy
    private final float BREAD_FRENZY_DELAY = 0.5f;

    // update the information to statistic of current session
    private final SessionStats sessionStats;

    private static final ItemType[] STARTING_ITEMS = {
            ItemType.SLICE_OF_BREAD,
            ItemType.SLICE_OF_BREAD,
            ItemType.SLICE_OF_BREAD,
            ItemType.CRISPS,
            ItemType.RUBBER_CHICKEN,
    };

    // visuals
    private static final String WALK_ANIM_PATH = "animations/student/walk.png";
    private static final String THROW_ANIM_PATH = "animations/student/throw.png";
    private static final String HAT_WALK_ANIM_PATH = "animations/student/walk-hat.png";
    private static final String HAT_THROW_ANIM_PATH = "animations/student/throw-hat.png";
    private static final int SLICE_SIZE = 25;
    private static final int WALK_SLICES_X = 1;
    private static final int WALK_SLICES_Y = 12;
    private static final int THROW_SLICES_X = 2;
    private static final int THROW_SLICES_Y = 4;

    // animation
    private static final float WALK_FRAME_T = 0.35f;
    private static final float THROW_FRAME_T = 0.05f;

    private static Animation<TextureRegion> walkAnimation;
    private static Animation<TextureRegion> throwAnimation;
    private static Animation<TextureRegion> hatWalkAnimation;
    private static Animation<TextureRegion> hatThrowAnimation;
    private static float walkTimer = 0.0f;
    // starts above the throw animation length, the student
    // starts with walk animation and not a throw
    private static float throwTimer = WALK_FRAME_T * WALK_SLICES_X * WALK_SLICES_Y + 0.1f;

    // hitbox radius relative to sprite size
    private static final float HITBOX_SCALE = 0.35f;

    private final Inventory inventory = new Inventory();

    private float sanity = MAX_SANITY;
    private float startledTimer = 0.0f;

    private Vector2 moveVelocity = new Vector2();
    private final Vector2 moveDirection = new Vector2();
    private Rectangle movementBounds = null;

    private boolean flusteredCheck = false;

    private boolean willLoseHat = false;

    private float breadFrenzyTimer = 0.0f;
    private int breadFrenzyAmountLeft = 0;

    /**
     * Creates this student with full sanity and starting items
     *
     * @param spawnPoint where the student starts, copied into its centre
     */
    public Student(Vector2 spawnPoint, SessionStats sessionStats) {
        this(loadTextures(), spawnPoint, sessionStats);
    }

    /**
     * Creates this student with an initial animation frame
     *
     * @param texture    to use for the student
     * @param spawnPoint where the student starts, copied into its centre
     */
    private Student(
            TextureRegion texture,
            Vector2 spawnPoint,
            SessionStats sessionStats) {
        super(texture, spawnPoint.cpy(), 0.0f, hitboxRadius(texture));

        this.sessionStats = Objects.requireNonNull(
                sessionStats, "sessionStats must not be null");
        for (ItemType type : STARTING_ITEMS) {
            addItem(new Item(type));
        }
    }

    // Movement and Aiming

    /**
     * Sets movement direction. Normalised so diagonal movement is not faster
     *
     * @param pos direction to move in, (0, 0) to stop
     */
    public void setMoveDirection(Vector2 pos) {
        moveDirection.set(pos);

        // normalise so walking diagonally is not faster than walking straight.
        if (!moveDirection.isZero()) {
            moveDirection.nor();
        }
    }

    /**
     * @return movement direction, not a copy
     */
    public Vector2 getMoveDirection() {
        return moveDirection;
    }

    /**
     * Turns the student towards a point, keeping its aim if the point is very close
     *
     * @param aim point to face in world coordinates
     */
    public void aimAt(Vector2 aim) {
        // the cursor is exactly on the student so keep the old aim.
        if (aim.epsilonEquals(getCentre(), 2.0f)) {
            return;
        }

        setRotation(
                aim.cpy().sub(getCentre()).angleRad());
    }

    /**
     * Sets the area the student can move within
     *
     * @param bounds to copy for movement, null to remove bounds
     */
    public void setMovementBounds(Rectangle bounds) {
        movementBounds = (bounds == null) ? null : new Rectangle(bounds);
    }

    /**
     * @return movement speed in px/s
     */
    public float getCurrentSpeed() {
        return BASE_SPEED;
    }

    // Sanity

    // getter
    public float getSanity() {
        return sanity;
    }

    public float getMaxSanity() {
        return MAX_SANITY;

    }

    /**
     * Sets sanity keeping it between 0 and the maximum
     *
     * @param newSanity to set
     */
    public void setSanity(float newSanity) {
        sanity = MathUtils.clamp(newSanity, 0.0f, MAX_SANITY);
    }

    /**
     * Changes sanity keeping it between 0 and the maximum
     *
     * @param deltaSanity amount to add, negative to reduce sanity
     */
    public void changeSanity(float deltaSanity) {
        setSanity(sanity + deltaSanity);
    }

    /**
     * @return true if sanity is below the flustered threshold
     */
    public boolean isFlustered() {
        return sanity < FLUSTERED_THRESHOLD;
    }

    /**
     * @return true while the student is startled and ignores any more goose contact
     */
    public boolean isStartled() {
        return startledTimer > 0.0f;
    }

    public boolean willLoseHat() {
        return willLoseHat;
    }

    /**
     * Reduces sanity on goose contact and starts a short safe window
     *
     * @return true if contact was handled, false if already startled
     */
    public boolean onGooseContact() {
        if (isStartled()) {
            return false;
        }
        if (hasSpecialItem(ItemType.HAT)) {
            willLoseHat = true;
        }
        float sanityBefore = sanity;
        changeSanity(-GOOSE_CONTACT_SANITY_LOSS);
        if (sanity < sanityBefore) {
            sessionStats.recordDamageTaken();
        }
        startledTimer = STARTLED_DURATION;
        return true;
    }

    // Item Methods
    /**
     * Adds an item to the first empty slot.
     *
     * @param item to add to the inventory
     * @return true if added, false if item is null or inventory is full
     */
    public boolean addItem(Item item) {
        return inventory.addItem(item);
    }

    public boolean hasSpecialItem(ItemType type) {
        return inventory.hasSpecialItem(type);
    }

    /**
     * Gets an item from the inventory.
     *
     * @param index of the inventory slot, starting from 0
     * @return item in that slot, null if empty or invalid
     */
    public Item getItem(int index) {
        return inventory.getItem(index);
    }

    /**
     * @return the number of items in the slot, or zero if empty or invalid
     */
    public int getItemQuantity(int index) {
        return inventory.getQuantity(index);
    }

    /**
     * Removes an item from the slot.
     * Empty slot will be remove and later slot shift left.
     */
    public void removeItem(int index) {
        inventory.removeItem(index);
    }

    /**
     * Selects an inventory slot, even if empty.
     * Invalid indices are ignored.
     *
     * @param index of the slot to select, starting from 0
     */
    public void selectedSlot(int index) {
        inventory.selectedSlot(index);
    }

    public int getSelectedSlot() {
        return inventory.getSelectedSlot();
    }

    public Item getSelectedItem() {
        return inventory.getSelectedItem();
    }

    /**
     * @return total number of items thrown or consumed
     */
    public int getItemsUsed() {
        return sessionStats.getItemUsed();
    }

    /**
     * @param type of item to count, must not be null
     * @return number of that item type thrown or consumed
     */
    public int getItemsUsed(ItemType type) {
        return sessionStats.getItemUsedByType(type);
    }

    /**
     * Calculates where the selected projectile would land, it ignores collisions
     *
     * @param out to store the landing point, unchanged if it cannot be calculated
     * @return true if the selected item is a projectile and the point was
     *         calculated
     */
    public boolean getLandingPoint(Vector2 out) {
        Item item = getSelectedItem();
        if (item == null || !item.data.isProjectile) {
            return false;
        }

        // the item flies at THROW_SPEED until its lifetime runs out, that is where it
        // lands
        float distance = THROW_SPEED * item.data.projectileLifetime;
        out.set(MathUtils.cos(getRotation()), MathUtils.sin(getRotation()));
        out.scl(distance).add(getCentre());
        return true;
    }

    /**
     * Throws one selected item in the aim direction.
     * Updates use counts, starts the throw animation and plays a sound.
     *
     * @return projectile if thrown, null if the slot is empty
     *         or the item cannot be thrown
     */
    public Projectile throwSelectedItem() {
        Item item = getSelectedItem();

        if (item == null || !item.data.isProjectile) {
            return null;
        }

        item = inventory.takeItem(getSelectedSlot());

        // Activates bread frenzy when using loaf of bread
        if (item.data.type == ItemType.LOAF_OF_BREAD) {
            activateBreadFrenzy(5);
            return null;
        }

        // reset animation timers
        throwTimer = 0.0f;
        walkTimer = 0.0f;

        // Projectile copies its start position from this item.
        // The item has already been removed from the inventory.
        item.setCentre(getCentre().cpy());
        item.setRotation(getRotation());

        Projectile projectile = item.toProjectile(this, THROW_SPEED);

        sessionStats.recordItemUsedByType(item.data.type);
        GameSession.addScore(ScoreData.ITEM_USED.score);
        SfxMusic.playSFX(SfxMusic.itemThrow, 0.3f);

        return projectile;
    }

    /**
     * Returns a thrown projectile of an item in a random direction at the point given.
     * @param itemType The type of item to be thrown
     * @param centre The point for the item to be thrown from
     * @return Projectile
     */
    public Projectile dropItemFromHere(ItemType itemType, Vector2 centre) {
        Item item = new Item(itemType);

        item.setCentre(centre);

        // Projectile has a random rotation
        Random r = new Random();
        float randomRotation = r.nextFloat((float) Math.PI*2f);

        Projectile projectile = item.toProjectile(this, THROW_SPEED/2);
        projectile.setRotation(randomRotation);
        SfxMusic.playSFX(SfxMusic.itemThrow, 0.3f);

        return projectile;
    }

    /**
     * Consumes one selected item for its sanity gain.
     * Updates use counts and plays a sound.
     *
     * @return true if an item was consumed
     */
    public boolean consumeSelectedItem() {
        Item item = getSelectedItem();

        if (item == null || !item.data.isConsumable) {
            return false;
        }

        item = inventory.takeItem(getSelectedSlot());
        sessionStats.recordItemUsedByType(item.data.type);
        GameSession.addScore(ScoreData.ITEM_USED.score);
        changeSanity(item.data.sanityGain);

        SfxMusic.playSFX(SfxMusic.studentConsume, 0.5f);

        return true;
    }

    /**
     * Checks if bread is to be thrown due to bread frenzy
     * Returns null if no bread is to be thrown
     * @return Projectile of bread slice
     */
    public Projectile checkBreadFrenzy() {
        if (breadFrenzyTimer <= 0) {
            breadFrenzyTimer = BREAD_FRENZY_DELAY;
            if (breadFrenzyAmountLeft > 0) {
                breadFrenzyAmountLeft--;
                return dropItemFromHere(ItemType.SLICE_OF_BREAD, getCentre());
            }
        }
        return null;
    }

    /**
     * Activates bread frenzy with the desired amount of bread
     * @param breadAmount The amount of bread to be thrown in the bread frenzy
     */
    public void activateBreadFrenzy(int breadAmount) {
        breadFrenzyAmountLeft = breadAmount;
    }

    /**
     * Takes away hat from the student and returns the dropped hat
     * Decreases score from hat loss
     * @return Hat projectile
     */
    public Projectile loseHat() {
        inventory.removeSpecialItem(ItemType.HAT);
        willLoseHat = false;
        GameSession.addScore(-ScoreData.HAT_EVENT.score);
        return dropItemFromHere(ItemType.HAT, getCentre());
    }

    /**
     * Moves the student and updates timers, animations and appearance.
     * Plays a sound when the student becomes flustered
     *
     * @param dt time since last frame in seconds
     * @see io.mapjhak.goosepatrol.entities.Entity#tick(float)
     */
    @Override
    public void tick(float dt) {
        if (startledTimer > 0.0f) {
            startledTimer = Math.max(0.0f, startledTimer - dt);
        }

        Vector2 targetVelocity = new Vector2(moveDirection).scl(getCurrentSpeed());

        // the student stops faster than they speed up,
        // which makes stopping feel sharp
        float frictionRate = moveDirection.isZero() ? DECCELERATION_RATE : ACCELERATION_RATE;

        moveVelocity.lerp(targetVelocity, Math.min(1.0f, frictionRate * dt));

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

        if (!moveVelocity.isZero(0.01f)) {
            // walk animation plays faster when the student moves faster
            walkTimer += moveVelocity.len() / 20.0f * dt;
        } else {
            walkTimer = 0.0f;
        }
        throwTimer += dt;

        updateAppearance();

        // play the fluster sound only once, at the moment the student becomes flustered
        boolean flustered = isFlustered();
        if (flustered && !flusteredCheck) {
            SfxMusic.playSFX(SfxMusic.studentFluster, 0.5f);
        }
        flusteredCheck = flustered;

        breadFrenzyTimer -= dt;
    }

    /**
     * Updates animation tints the student red when flustered and flickers when
     * startled
     */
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
            // flicker on and off while the safe window lasts.
            boolean faded = ((int) (startledTimer * FLICKER_RATE)) % 2 == 0;
            alpha = faded ? 0.35f : 1.0f;
        }

        // if throwTimer > total throw time, do a walk animation
        if (throwTimer > THROW_FRAME_T * THROW_SLICES_X * THROW_SLICES_Y) {
            if (hasSpecialItem(ItemType.HAT)) {
                getSprite().setRegion(
                    hatWalkAnimation.getKeyFrame(walkTimer, true));
            } else {
                getSprite().setRegion(
                    walkAnimation.getKeyFrame(walkTimer, true));
            }
        } else {
            if (hasSpecialItem(ItemType.HAT)) {
                getSprite().setRegion(
                    hatThrowAnimation.getKeyFrame(walkTimer, false));
            } else {
                getSprite().setRegion(
                    throwAnimation.getKeyFrame(throwTimer, false));
            }
        }

        getSprite().setColor(1.0f, green, blue, alpha);
    }

    /**
     * Loads the walking and throwing animations
     *
     * @return first walking frame for the student sprite
     */
    private static TextureRegion loadTextures() {
        // load sheet textures
        Texture walkSheet = new Texture(Gdx.files.internal(WALK_ANIM_PATH));
        Texture throwSheet = new Texture(Gdx.files.internal(THROW_ANIM_PATH));
        Texture hatWalkSheet = new Texture(Gdx.files.internal(HAT_WALK_ANIM_PATH));
        Texture hatThrowSheet = new Texture(Gdx.files.internal(HAT_THROW_ANIM_PATH));

        // split sheet into slices
        TextureRegion[][] walkSlices = TextureRegion.split(walkSheet, SLICE_SIZE, SLICE_SIZE);
        TextureRegion[][] throwSlices = TextureRegion.split(throwSheet, SLICE_SIZE, SLICE_SIZE);
        TextureRegion[][] hatWalkSlices = TextureRegion.split(hatWalkSheet, SLICE_SIZE, SLICE_SIZE);
        TextureRegion[][] hatThrowSlices = TextureRegion.split(hatThrowSheet, SLICE_SIZE, SLICE_SIZE);

        // flatten two-dimensional slice arrays into one-dimensional frame arrays
        TextureRegion[] walkFrames = new TextureRegion[WALK_SLICES_X * WALK_SLICES_Y];
        TextureRegion[] throwFrames = new TextureRegion[THROW_SLICES_X * THROW_SLICES_Y];
        TextureRegion[] hatWalkFrames = new TextureRegion[WALK_SLICES_X * WALK_SLICES_Y];
        TextureRegion[] hatThrowFrames = new TextureRegion[THROW_SLICES_X * THROW_SLICES_Y];

        for (int i = 0; i < WALK_SLICES_X * WALK_SLICES_Y; i++) {
            walkFrames[i] = walkSlices[i / WALK_SLICES_X][i % WALK_SLICES_X];
        }

        for (int i = 0; i < THROW_SLICES_X * THROW_SLICES_Y; i++) {
            throwFrames[i] = throwSlices[i / THROW_SLICES_X][i % THROW_SLICES_X];
        }

        for (int i = 0; i < WALK_SLICES_X * WALK_SLICES_Y; i++) {
            hatWalkFrames[i] = hatWalkSlices[i / WALK_SLICES_X][i % WALK_SLICES_X];
        }

        for (int i = 0; i < THROW_SLICES_X * THROW_SLICES_Y; i++) {
            hatThrowFrames[i] = hatThrowSlices[i / THROW_SLICES_X][i % THROW_SLICES_X];
        }

        // create animations
        walkAnimation = new Animation<TextureRegion>(WALK_FRAME_T, walkFrames);
        throwAnimation = new Animation<TextureRegion>(THROW_FRAME_T, throwFrames);
        hatWalkAnimation = new Animation<TextureRegion>(WALK_FRAME_T, hatWalkFrames);
        hatThrowAnimation = new Animation<TextureRegion>(THROW_FRAME_T, hatThrowFrames);

        return walkAnimation.getKeyFrame(0.0f);
    }

    /**
     * Alternative hitbox radius calculation for animations tehy are stored as
     * {@link com.badlogic.gdx.graphics.g2d.TextureRegion}
     *
     * @param textureRegion to calculate the radius from
     * @return radius scaled down from half the shorter frame dimension
     */
    private static float hitboxRadius(TextureRegion textureRegion) {
        return Math.min(textureRegion.getRegionWidth(), textureRegion.getRegionHeight()) * HITBOX_SCALE * 0.5f;
    }

}
