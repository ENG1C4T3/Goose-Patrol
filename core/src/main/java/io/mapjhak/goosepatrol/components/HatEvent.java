package io.mapjhak.goosepatrol.components;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.mapjhak.goosepatrol.entities.Goose;
import io.mapjhak.goosepatrol.entities.Item;
import io.mapjhak.goosepatrol.entities.Projectile;
import io.mapjhak.goosepatrol.entities.Student;
import io.mapjhak.goosepatrol.managers.GooseManager;

/**
 * Controls the hat event and goose hat handling.
 */
public class HatEvent extends HiddenEvent {
    private final Rectangle triggerArea;
    private Goose hatGoose;
    private final GooseManager gooseManager;

    private boolean lostHatThisGame = false;
    private boolean hatInWaterThisGame = false;

    /**
     * Creates a hidden event
     *
     * @param triggerArea Area where this event will trigger
     */
    public HatEvent(Rectangle triggerArea, GooseManager gooseManager) {
        super(triggerArea, EventType.HAT_GOOSE);
        this.gooseManager = gooseManager;
        this.triggerArea = triggerArea;
    }

    /**
     * Triggers the hat event.
     * Spawns a goose wearing a hat and displays a message.
     * @param student
     */
    public void triggerEvent(Student student) {
        super.triggerEvent(student);
        Vector2 spawn = new Vector2(triggerArea.x + triggerArea.width, triggerArea.y + triggerArea.height);
        hatGoose = gooseManager.spawnGooseAt(spawn);
        hatGoose.giveHat();
        announce("You found the goose that stole your hat!");
    }


    /**
     * Updates every frame.
     * Checks if a hat-wearing goose will drop its hat
     * and if non-hat wearing geese will pick up hats.
     * Also displays a message when the student loses the hat for the first time.
     * @param dt
     * @param elapsedTime
     * @param student
     * @param projectiles
     * @param groundItems
     */
    @Override
    public void update(
        float dt,
        float elapsedTime,
        Student student,
        Array<Projectile> projectiles,
        Array<Item> groundItems) {

        super.update(dt, elapsedTime, student, projectiles, groundItems);
        Array<Goose> geese = gooseManager.getGeese();
        // Displays a message first time student loses hat to geese
        if (student.hasSpecialItem(ItemType.HAT) && student.isStartled() && !lostHatThisGame) {
            lostHatThisGame = true;
            announce("The geese keep trying to steal your hat!\nYou'll have to get it back again.");
        }
        // If hat is on a goose
        if (hatGoose != null) {
            if (hatGoose.willDropHat()) {
                dropHat(groundItems);
                hatGoose.loseHat();
                hatGoose = null;
            }
        } else {
            // If hat is not on a goose
            for (int idx = groundItems.size - 1; idx >= 0; --idx) {
                Item item = groundItems.get(idx);
                if (item.data.type == ItemType.HAT) {
                    for (int gooseIdx = 0; gooseIdx < geese.size; gooseIdx++) {
                        Goose goose = geese.get(gooseIdx);
                        boolean gooseInPickupRange = item.getCentre().dst(goose.getCentre())
                            < item.data.pickUpRadius;
                        if (goose.canWearHat() && gooseInPickupRange) {
                            groundItems.removeIndex(idx);
                            hatGoose = goose;
                            hatGoose.giveHat();
                        }
                    }
                }

            }
        }
    }

    /**
     * For geese. Drops hat item at current position.
     * @param groundItems
     */
    private void dropHat(Array<Item> groundItems) {
        Item hat = new Item(ItemType.HAT);
        hat.setCentre(hatGoose.getCentre().cpy());
        groundItems.add(hat);
    }

    /**
     * Displays a message the first time it is called.
     */
    public void hatInWater() {
        if (!hatInWaterThisGame) {
            hatInWaterThisGame = true;
            announce("Oh. The hat dropped in the water.");
        }
    }
}
