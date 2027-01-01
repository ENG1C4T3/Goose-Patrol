package io.mapjhak.goosepatrol.components;

public enum MapItemData {
    MISSING_ITEM(0),
    SLICE_OF_BREAD(10),
    CRISPS(6),
    RUBBER_CHICKEN(3),
    LOAF_OF_BREAD(1),
    MONEY(50),
    KEY_CARD(0),
    HAT(0);

    public final int itemCount;

    MapItemData(int itemCount) {
        this.itemCount = itemCount;
    }
}
