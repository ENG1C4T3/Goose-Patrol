
package io.mapjhak.goosepatrol;

import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.utils.Array;

public class HiddenEventManager {

    private Array<HiddenEvent> events;
    private int triggeredCount;


    public HiddenEventManager() {
        events = new Array<>();
        triggeredCount = 0;
    }

    // adds an event to the manager
    public void addEvent(HiddenEvent event) {
        events.add(event);
    }

    // check if the player can trigger an event then ++ count
    public void checkEvents(Circle playerCollision) {
        for (HiddenEvent event : events) {
            if (event.canTrigger(playerCollision)) {
                event.trigger();
                triggeredCount++;
            }
        }
    }

    // getter
    public int getTriggeredCount() {
        return triggeredCount;
    }

    // reset evends for a new game
    public void resetEvents() {
        triggeredCount = 0;
        for (HiddenEvent event : events) {
            event.reset();
        }
    }
}
