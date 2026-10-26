package io.mapjhak.goosepatrol;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameManager {

    public final Viewport viewport = new FitViewport(400.0f, 300.0f);
    private final SpriteBatch spriteBatch = new SpriteBatch();

    private final GameMap gameMap = new GameMap("un3-2.tmx", spriteBatch);

    private final Student student = new Student(new Vector2(
        150.0f,
        200.0f
    ));
    private final StudentController studentController = new StudentController(student, viewport);

    private final GooseManager gooseManager = new GooseManager(
        student,
    new Rectangle(
        0.0f,
        0.0f,
        gameMap.getWidth(),
        gameMap.getHeight()
    )
    );

    // geese wave manager
    private final WaveManager waveManager = new WaveManager(gooseManager);

    private final HiddenEventManager hiddenEventManager = new HiddenEventManager();

    // Tracks gameplay time
    private float elapsedTime = 0f;
    private final float timeLimit = 300f;

    private int itemsUsed = 0;
    private Array<Item> groundItems = new Array<>();
    private Array<Projectile> projectiles = new Array<>();

    private boolean isPaused = true;
    private boolean gameOver = false;

    // start/pause/game functionality may be moved
    public void startGame() {
        elapsedTime = 0f;
        itemsUsed = 0;

        waveManager.start();
    }

    public void pauseGame() {
        isPaused = true;
    }

    public void resumeGame() {
        isPaused = false;
    }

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

    //h: wave logic
    public int getWaveNumber() {
        return waveManager.getWaveNumber();
    }

    //h: wave logic 
    public float getWaveRemainingTime() {
        return waveManager.getRemainingTime();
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
        return gooseManager.getGeese();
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

        // student movement with bounds checking
        float oldX = student.getCentre().x;
        float oldY = student.getCentre().y;
        student.tick(dt);
        
        if (!gameMap.collidesWith(student.getCollision())) {
            float newX = student.getCentre().x;
            float newY = student.getCentre().y;
            student.setCentre(new Vector2(newX, oldY));
            if (!gameMap.collidesWith(student.getCollision())) {
                student.setCentre(new Vector2(oldX, newY));
                if (!gameMap.collidesWith(student.getCollision())) {
                    student.setCentre(new Vector2(oldX, oldY));
                }
            }
        }

        // if there WAS a projectile generated, add it to the list of active projectiles

        if (possibleProjectile != null) {
            projectiles.add(possibleProjectile);
        }

        gooseManager.update(dt, groundItems);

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

            if (!gameMap.collidesWith(projectiles.get(idx).getCollision())) {
                groundItems.add(new Item(projectiles.removeIndex(idx)));
            }
        }

        hiddenEventManager.checkEvents(student);

        //debug stuff
        // cheetos code to skip waves
        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            gooseManager.getGeese().clear();
        }

        waveManager.update(dt);

        if (waveManager.isFinished()) {
            gameOver = true;
        }
    }  

    public void render() {
        ScreenUtils.clear(Color.ORANGE);
        viewport.apply();
        OrthographicCamera camera =
        (OrthographicCamera) viewport.getCamera();

        float halfW = viewport.getWorldWidth() / 2;
        float halfH = viewport.getWorldHeight() / 2;
        float camX = student.getCentre().x;
        float camY = student.getCentre().y;

        camera.position.set(
            MathUtils.clamp(camX, halfW, gameMap.getWidth() - halfW),
            MathUtils.clamp(camY, halfH, gameMap.getHeight() - halfH),
            0
        );

        camera.update();
        gameMap.render(camera);

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();

            // 1. draw student
            student.draw(spriteBatch);

            // 2. draw geese
            gooseManager.draw(spriteBatch);

            // 3. draw projectiles
            for (Projectile projectile : projectiles) {
                float t = projectile.lifetime / projectile.data.projectileLifetime;
                System.out.println(projectile.data.name);
                projectile.getSprite().setAlpha(0.8f);
                projectile.getSprite().setScale(
                    1.0f - 3.0f * (t) * (1.0f - t)
                );
                projectile.draw(spriteBatch);
            }

            // 4. draw student inventory
            for (int i = 0; i < Student.MAX_INVENTORY_SIZE; i++) {
                if (student.getItem(i) == null) continue;

                student.getItem(i).getSprite().setCenter(
                    10.0f + i * 15.0f,
                    20.0f
                );
            }

        spriteBatch.end();
    }
}