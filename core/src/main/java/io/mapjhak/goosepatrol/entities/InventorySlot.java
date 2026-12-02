package io.mapjhak.goosepatrol.entities;

import java.util.ArrayList;
import java.util.List;

import io.mapjhak.goosepatrol.components.ItemType;

public class InventorySlot {
    public static final int BREAD_CAPACITY = 15;

    private final List<Item> items = new ArrayList<>();

    InventorySlot(Item item) {
        items.add(item);
    }

    Item getItem() {
        return items.get(0);
    }

    boolean addItem(Item item) {
        if (getItem().data.type != ItemType.SLICE_OF_BREAD
                || item.data.type != ItemType.SLICE_OF_BREAD) {
            return false;
        }

        if (items.size() >= BREAD_CAPACITY) {
            return false;
        }

        items.add(item);
        return true;
    }

    int getQuantity() {
        return items.size();
    }

    Item consumeItem() {
        return items.remove(0);
    }

    boolean isEmpty() {
        return items.isEmpty();
    }
}
