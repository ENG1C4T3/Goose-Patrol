package io.mapjhak.goosepatrol.entities;

import io.mapjhak.goosepatrol.components.ItemType;
import io.mapjhak.goosepatrol.components.ScoreData;
import io.mapjhak.goosepatrol.components.SfxMusic;
import io.mapjhak.goosepatrol.managers.GameSession;

import java.util.EnumSet;

/**
 * Stores inventory items and the selected slot.
 */
public class Inventory {

    // How many slots the student can use
    public static final int MAX_INVENTORY_SIZE = 10;

    // regular arrays suffice as student has fixed inventory.
    private final InventorySlot[] items = new InventorySlot[MAX_INVENTORY_SIZE];

    private final EnumSet<ItemType> specialItems = EnumSet.noneOf(ItemType.class);

    private int selectedSlot = 0;

    /**
     * Adds bread to its stack, or an item to the first empty slot
     *
     * @param item to add to the inventory
     * @return true if added, false if item is null, bread stack or inventory is
     *         full
     */
    public boolean addItem(Item item) {
        if (item == null) {
            return false;
        }
        if (item.data.type == ItemType.KEY_CARD) {
            specialItems.add(item.data.type);
            return true;
        }
        if (item.data.type == ItemType.HAT) {
            specialItems.add(item.data.type);
            GameSession.addScore(ScoreData.HAT_EVENT.score);
            return true;
        }
        if (item.data.type == ItemType.SLICE_OF_BREAD) {
            for (int idx = 0; idx < MAX_INVENTORY_SIZE; ++idx) {
                if (items[idx] != null
                        && items[idx].getItem().data.type == ItemType.SLICE_OF_BREAD) {
                    return items[idx].addItem(item);
                }
            }
        }
        // Money does not go into inventory slots, gives points
        else if (item.data.type == ItemType.MONEY) {
            SfxMusic.playSFX(SfxMusic.coin, 0.7f);
            GameSession.addScore(ScoreData.MONEY_GOT.score);
            return true;
        }
        for (int idx = 0; idx < MAX_INVENTORY_SIZE; ++idx) {
            if (items[idx] == null) {
                items[idx] = new InventorySlot(item);
                return true;
            }
        }
        return false; // every slot is full
    }

    /**
     * Returns whether or not play has item without using slot.
     *
     * @param type
     * @return
     */
    public boolean hasSpecialItem(ItemType type) {
        return specialItems.contains(type);
    }

    /**
     * Gets an item from the inventory
     *
     * @param index of the inventory slot, starting from 0
     * @return item in that slot, null if empty or invalid
     */
    public Item getItem(int index) {
        if (!isValidSlot(index) || items[index] == null) {
            return null;
        }
        return items[index].getItem();
    }

    /**
     * @return item count in the slot, zero if empty or invalid
     */
    public int getQuantity(int index) {
        if (!isValidSlot(index) || items[index] == null) {
            return 0;
        }
        return items[index].getQuantity();
    }

    /**
     * Takes one item out, removing the slot only when empty
     *
     * @return the item taken, null if empty or invalid
     */
    public Item takeItem(int index) {
        if (!isValidSlot(index) || items[index] == null) {
            return null;
        }
        Item item = items[index].consumeItem();
        if (items[index].isEmpty()) {
            removeEmptySlot(index);
        }
        return item;
    }

    /**
     * Removes one item. Shifts later slots left if the slot becomes empty
     *
     * @param index of the slot to remove, starting from 0. Invalid indices are
     *              ignored
     */
    public void removeItem(int index) {
        takeItem(index);
    }

    public void removeSpecialItem(ItemType itemType) {
        specialItems.remove(itemType);
    }

    private void removeEmptySlot(int index) {
        for (int i = index; i < MAX_INVENTORY_SIZE - 1; ++i) {
            items[i] = items[i + 1];
        }

        items[MAX_INVENTORY_SIZE - 1] = null;

        // move slot back to first slot with an item (or the first slot if there's none)
        while (getSelectedItem() == null && selectedSlot > 0)
            selectedSlot--;
    }

    /**
     * Selects an inventory slot, even if empty. Invalid indices are ignored
     *
     * @param index of the slot to select starting from 0
     */
    public void selectedSlot(int index) {
        if (isValidSlot(index)) {
            selectedSlot = index;
        }
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    // gets the item selected by the player.
    public Item getSelectedItem() {
        return getItem(selectedSlot);
    }

    // private helpers.
    /**
     * @param index of the slot to check
     * @return true if the index is within the inventory even if the slot is empty
     */
    private boolean isValidSlot(int index) {
        return index >= 0 && index < MAX_INVENTORY_SIZE;
    }
}
