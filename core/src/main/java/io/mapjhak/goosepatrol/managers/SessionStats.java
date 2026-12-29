package io.mapjhak.goosepatrol.managers;

import java.util.EnumMap;
import java.util.Objects;

import io.mapjhak.goosepatrol.components.ItemType;
import io.mapjhak.goosepatrol.components.HiddenEvent;
import io.mapjhak.goosepatrol.managers.AchievementManager;

/**
 * Collecting the data for the current playthough.
 */
public class SessionStats {
    private int moneyCollected;
    private int gooseSatiated;
    private int damageTakenCount;
    private float lastDamageHealed;

    private final EnumMap<ItemType, Integer> ItemUsed = new EnumMap<>(ItemType.class);
    private final EnumMap<HiddenEvent.EventType, Integer> EventCompleted = new EnumMap<>(HiddenEvent.EventType.class);
    private final EnumMap<HiddenEvent.EventType, Integer> EventTriggered = new EnumMap<>(HiddenEvent.EventType.class);

    /**
     * Record the number of Item used by type in the current playthough.
     *
     * Record when player use item.
     */
    public void recordItemUsedByType(ItemType type) {
        ItemUsed.merge(type, 1, Integer::sum);
    }

    /**
     * Record the number of Event triggered by each event in the current playthough.
     *
     * Record when a event triggered by player.
     */
    public void recordEventTriggeredByType(HiddenEvent.EventType type) {
        EventTriggered.merge(type, 1, Integer::sum);
    }

    /**
     * Record the number of Event Completed by each event in the current playthough.
     *
     * Record when player completed an event.
     */
    public void recordEventCompletedByType(HiddenEvent.EventType type) {
        EventCompleted.merge(type, 1, Integer::sum);
    }

    /**
     * Record the number of money collected in the current playthough.
     */
    public void recordMoneyCollected() { moneyCollected++; }

    /**
     * Record the number of goose satiate in the current playthough.
     */
    public void recordGooseSatiate() {
        gooseSatiated++;
    }

    /**
     * Record the number of damage player taken in the current playthough.
     */
    public void recordDamageTaken() {
        damageTakenCount++;
    }

    public void recordLastDamageHealed(float healed) {
        lastDamageHealed = healed;
    }

    /**
     * Return the number of requied item used in the current palythough.
     *
     * @return
     */
    public int getItemUsedByType(ItemType type) {
        Objects.requireNonNull(type, "type must not be null");
        return ItemUsed.getOrDefault(type, 0);
    }

    /**
     * Return the number of events triggered in the current palythough.
     *
     * @return
     */
    public int getEventTriggeredByType(HiddenEvent.EventType type) {
        Objects.requireNonNull(type, "type must not be null");
        return EventTriggered.getOrDefault(type, 0);
    }

    /**
     * Return the number of event completed in the current palythough.
     *
     * @return
     */
    public int getEventCompletedByType(HiddenEvent.EventType type) {
        Objects.requireNonNull(type, "type must not be null");
        return EventCompleted.getOrDefault(type, 0);
    }

    /**
     * Return the number of money collected in the current palythough.
     *
     * @return
     */
    public int getMoneyCollected() {
        return moneyCollected;
    }

    /**
     * Return the number of goose satiate in the current playtough.
     */
    public int getGooseSatiate() {
        return gooseSatiated;
    }

    /**
     * Return the number of damage taken occurrence by player in the current playthough.
     */
    public int getDamageTakenCount() {
        return damageTakenCount;
    }

    /**
     * Return the number of the items used in the current playthough.
     *
     * @return
     */
    public int getItemUsed() {
        int totalItemUsedCount = 0;
        for (int count : ItemUsed.values()) {
            totalItemUsedCount += count;
        }
        return totalItemUsedCount;
    }

    /**
     * Return the number of the sum of all event Completed.
     */
    public int getEventCompleted() {
        int totalItemEventCompleted = 0;
        for (int count : EventCompleted.values()) {
            totalItemEventCompleted += count;
        }
        return totalItemEventCompleted;
    }

    /**
     * Return the number of the sum of the all event triggered.
     */
    public int getEventTriggered() {
        int totalEventTriggered = 0;
        for (int count : EventTriggered.values()) {
            totalEventTriggered += count;
        }
        return totalEventTriggered;
    }

    public float getLastDamageHealed() {
        return lastDamageHealed;
    }

}
