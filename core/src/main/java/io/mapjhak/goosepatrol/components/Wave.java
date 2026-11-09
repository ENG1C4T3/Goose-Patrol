package io.mapjhak.goosepatrol.components;


// added placeholder number for now
public enum Wave {
    ONE(3),
    TWO(5),
    THREE(7),
    FOUR(9),
    FIVE(12);

    public final int gooseCount;

    Wave(int gooseCount) {
        this.gooseCount = gooseCount;
    }
}