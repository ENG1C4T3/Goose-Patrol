
package io.mapjhak.goosepatrol;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;

public class HiddenEvent {

    // TODO : see if we really need eventID.
    private int eventID;
    private Rectangle triggerArea;
    private boolean triggered;
    private EventType eventType;


    public HiddenEvent(int eventID, Rectangle triggerArea, EventType eventType) {
        this.eventID = eventID;
        this.triggerArea = triggerArea;
        this.eventType = eventType;
        triggered = false;
    }

    // Checks if the student can trigger an event.
    public boolean canTrigger(Student student) {
        // is player in the hidden event area? and has he never used that event before?
        return (
            Intersector.overlaps(student.getCollision(), triggerArea) &&
            !isTriggered()
        );
    }

    // triggers the event.
    public void trigger() {
        triggered = true;
    }

    // resets the event.
    public void reset() {
        triggered = false;
    }   

    // returns true if the event is triggered.
    public boolean isTriggered() {
        return triggered;
    }

    // EventType enum stores the possible types of events.
    public enum EventType {
        TEST_POSITIVE,
        TEST_NEGATIVE
    }
}
