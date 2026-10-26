package io.mapjhak.goosepatrol;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;



// GooseManager looks after every goose in the game
// it spawns them, tells them about food and scary items, checks if they touch the student and removes the ones that have walked away
// the game screen only needs to call update(), draw() and dispose()
public class GooseManager {
    // spawning
    private static final int START_GEESE = 3;
    private static final int MAX_GEESE = 8;
    private static final float SPAWN_INTERVAL = 6.0f; // seconds between new geese
    private static final float MIN_SPAWN_DISTANCE = 200.0f; // a goose never appears right next to the student
    private static final int SPAWN_ATTEMPTS = 10; // random tries before using the best one found
    private static final String TEXTURE_PATH = "goose.png";

    private final Array<Goose> geese = new Array<>();
    private final Texture goosTexture;
    private final Student student;
    private final Rectangle bounds;

    private float spawnTimer = 0.0f;
    private int dispersedCount = 0;

    // reused when picking a spawn point so no new objects each time
    private final Vector2 candidate = new Vector2();
    private final Vector2 bestSpawn = new Vector2();

    GooseManager(Student student, Rectangle mapbounds) {
        this.student = student;
        this.bounds = new Rectangle(mapbounds);
        goosTexture = loadTexture();

        for (int i = 0; i < START_GEESE, i++) {
            spawnGoose();
        }
    }

    boolean update(float dt, Array<Item> groundItems) {
        spawnTimer += dt;
        if (spawnTimer >= SPAWN_INTERVAL && geese.size < MAX_GEESE) {
            spawnTimer = 0.0f;
            spawnGoose();
        }

        boolean studentHit = false;

        for (int i = geese.size - 1; i >= 0; i--) {
            Goose goose = geese.get(i);

            if (groundItems != null) {
                reactToItems(goose, groundItems);
            }

            goose.tick(dt);

            if (!goose.isHarmless() && goose.collidesWith(student)) {
                if (student.onGooseContact()) {
                    studentHit = true;
                }
            }

            if (goose.isDispersed()) {
                geese.removeIndex(i);
                dispersedCount++;
            }
        }
        return  studentHit;
    }

    void scareAt(Vector2 point, float radius) {
        for (int i = 0; i < geese.size; i++) {
            Goose goose = geese.get(i);
            if (goose.getCentre().dst2(point) <= radius * radius) {
                goose.scareFrom(point);
            }
        }
    }

    void draw(SpriteBatch batch) {
        for (int i = 0; i < geese.size; i++){
            geese.get(i).draw(batch);
        }
    }

    Array<Goose> getGeese() {
        return geese;
    }

    int getDispersedCount() {
        return dispersedCount;
    }

    void dispose() {
        gooseTexture.dispose();
    }



    

}
