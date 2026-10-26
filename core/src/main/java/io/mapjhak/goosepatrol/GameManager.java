package io.mapjhak.goosepatrol;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameManager {

    private final Student student;
    private final StudentController studentController;
    private final Array<Goose> geese;
    private final HiddenEventManager hiddenEventManager;
    private final GameMap gameMap;
    private Viewport viewport;

    // Tracks gameplay time
    private float elapsedTime = 0f;
    private final float timeLimit = 300f;

    private int itemsUsed = 0;
    private Array<Item> groundItems = new Array<>();
    private Array<Projectile> projectiles = new Array<>();

    private boolean isPaused = true;
    private boolean gameOver = false;


    public GameManager(Student student, Array<Goose> geese,
                       HiddenEventManager hiddenEventManager,
                       Viewport viewport) {
        this.student = student;
        this.geese = geese;
        this.hiddenEventManager = hiddenEventManager;

        // TODO: properly integrate map into game
        this.gameMap = new GameMap(300, 400);
        this.viewport = viewport;
        this.studentController = new StudentController(student, viewport);
    }

    // start/pause/game functionality may be moved
    public void startGame() {
        elapsedTime = 0f;
        itemsUsed = 0;
    }

    public void pauseGame() {
        isPaused = true;
    }

    public void resumeGame() {
        isPaused = false;
    }

    public void setViewport(Viewport viewport) { this.viewport = viewport; }

    public void createGroundItem(ItemType type, Vector2 position) {
        Item item = new Item(type);
        item.setCentre(position);

        groundItems.add(item);
    }

    public void useItem() {
        itemsUsed = itemsUsed + 1;

        Item item = student.getSelectedItem();

        if (item.data.isConsumable) {
            student.consumeSelectedItem();
        }

        else if (item.data.isProjectile) {
            projectiles.add(student.throwSelectedItem());
        }
    }


    public float getElapsedTime() {
        return elapsedTime;
    }

    public float getTimeLimit() {
        return timeLimit;
    }

    public float getRemainingTime() {
        return timeLimit - elapsedTime;
    }


    public int getItemsUsed() {
        return itemsUsed;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public Student getStudent() {
        return student;
    }

    public Array<Goose> getGeese() {
        return geese;
    }

    // retrieves event count from HiddenEventManager
    public int getEventsTriggered() {
        return hiddenEventManager.getTriggeredCount();
    }

    // may be moved
    public boolean gameOver() {
        return gameOver;
    }


    public void tick(float dt) {
        if (elapsedTime < timeLimit) {
            elapsedTime += dt;

            if (elapsedTime > timeLimit) {
                elapsedTime = timeLimit;
            }
        }

        Projectile possibleProjectile = studentController.update();
        student.tick(dt);

        // if there WAS a projectile generated, add it to the list of active projectiles

        if (possibleProjectile != null) {
            projectiles.add(possibleProjectile);
        }

        for (Goose goose : geese) {
            goose.tick(dt);
        }

        // for an array, removing elements explicitly in reverse order is safer.
        for (int idx = groundItems.size - 1; idx >= 0; --idx) {
            // if there are no items, break out of this loop
            if (groundItems.size == 0) break;

            groundItems.get(idx).tick(dt);

            // remove item and add it to inventory if student is close enough to pick up the item
            if (groundItems
                .get(idx)
                .getCentre()
                .dst(student.getCentre())
                <
                groundItems
                .get(idx)
                .data.pickUpRadius) {
                    student.addItem(groundItems.get(idx));
                    groundItems.removeIndex(idx);
            }

            // ..or remove an item if its lifetime is over
            else if (groundItems.get(idx).lifetime < 0.0f) groundItems.removeIndex(idx);
        }

        // move each projectile
        for (Projectile projectile : projectiles) {
            projectile.tick(dt);
        }

        // check if any projectiles are past their lifetime. if they are
        // turn them into active items.

        for (int idx = projectiles.size - 1; idx >= 0; --idx) {
            if (projectiles.size == 0) break;

            if (projectiles.get(idx).lifetime < 0.0f) {
                groundItems.add(new Item(projectiles.get(idx)));
                projectiles.removeIndex(idx);
            }
        }

        hiddenEventManager.checkEvents(student);
    }  

    public void render(SpriteBatch batch) {
        // 1. set everything to black
        ScreenUtils.clear(Color.BLACK);

        // 2. draw map
        // TODO: draw map, for now we're drawing a plain grey field
        ScreenUtils.clear(Color.DARK_GRAY);

        batch.begin();
        // 3. draw all items and projectiles
        for (Item item : groundItems) item.draw(batch);
        for (Projectile projectile : projectiles) projectile.draw(batch);
        
        // 4. draw all geese
        for (Goose goose : geese) goose.draw(batch);

        // 5. draw student
        student.draw(batch);

        // TODO: draw inventory in a nicer way
        for (int itemIndex = 0; itemIndex < Student.MAX_INVENTORY_SIZE; itemIndex++) {
            Item item = student.getItem(itemIndex);
            
            if (item != null) {
                item.setCentre(new Vector2(10 + itemIndex * 20, 10));
                item.draw(batch);
            }
        }


        batch.end();
    }
}