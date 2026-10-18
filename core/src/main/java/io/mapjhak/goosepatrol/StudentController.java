package io.mapjhak.goosepatrol;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

// StudentController turns keyboard and mouse input into actions on a Student.
// Keeping here means the Student class has no direct dependency on Gdx.input, which makes it much easier to unit test.
// Controls:
// WASD / Arrow keys - Move
// Mouse - Aim
// Left click / Space - Throw selected item
// E - Consume selected item
// 1-9, 0 - Select inventory slot

public class StudentController {
    // slot 0 is key 1, ..., slot 9 is key 0, like a game hotbar
    private static final int[] SLOT_KEYS = {
        Keys.NUM_1, Keys.NUM_2, Keys.NUM_3, Keys.NUM_4, Keys.NUM_5, Keys.NUM_6, Keys.NUM_7, Keys.NUM_8, Keys.NUM_9, Keys.NUM_0
    };

    private final Student student;
    private final Viewport viewport;
    private final Vector2 mouseWorld = new Vector2();

    StudentController(Student student, Viewport viewport) {
        this.student = student;
        this.viewport = viewport;
    }

    Projectile update() {
        readMovement();
        readAim();
        readSlotKeys();

        if (Gdx.input.isKeyJustPressed(Keys.E)) {
            student.consumeSelectedItem();
        }

        if (Gdx.input.isButtonJustPressed(Buttons.LEFT) || Gdx.input.isKeyJustPressed(Keys.SPACE)) {
            return student.throwSelectedItem();
        }
        return null;
    }

    private void readMovement() {
        float x = 0.0f;
        float y = 0.0f;

        if (isEitherPressed(Keys.W, Keys.UP)) y += 1.0f;
        if (isEitherPressed(Keys.S, Keys.DOWN)) y-= 1.0f;
        if (isEitherPressed(Keys.D, Keys.RIGHT)) x += 1.0f;
        if (isEitherPressed(Keys.A, Keys.LEFT)) x -= 1.0f;

        student.setMoveDirection(x, y);

    }

    private void readAim() {
        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mouseWorld);
        student.aimAt(mouseWorld.x,mouseWorld.y);
    }

    private void readSlotKeys() {
        for (int i = 0; i < SLOT_KEYS.length; i++) {
            if (Gdx.input.isKeyJustPressed((SLOT_KEYS[i]))) {
                student.selectedSlot(i);
            }
        }
    }

    private boolean isEitherPressed(int keyA, int keyB) {
        return Gdx.input.isKeyPressed(keyA) || Gdx.input.isKeyPressed(keyB);
    }
}
