
package io.mapjhak.goosepatrol;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Circle;


public class HiddenEvent {

    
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

    // is player in the hidden event area? + has he never used that event before?
    public boolean canTrigger(Circle playerCollision) {
        if (Intersector.overlaps(playerCollision, triggerArea) && !isTriggered()) {
            return true;
        } else {
            return false;
        }
    }

    // mark the event as used before
    public void trigger() {
        if (!isTriggered()) {
            triggered = true;
        }
    }

    public void reset() {
        triggered = false;
    }   


    // has the event happend before?
    public boolean isTriggered() {
        if (triggered) {
            return true;
        }
        else{ 
            return false;
        }
    }

    //event type added
    public enum EventType {
    POSITIVE,
    NEGATIVE
}
}
