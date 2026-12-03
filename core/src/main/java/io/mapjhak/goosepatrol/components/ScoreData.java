package io.mapjhak.goosepatrol.components;

public enum ScoreData {
    // General
    ITEM_USED(20),
    MONEY_GOT(20),
    GOOSE_FED(50),
    TIME_REMAINING(5),

    // Events
    HAT_EVENT(100),
    LONG_BOI_EVENT(150),
    BOSS_EVENT(250),
    UFO_EVENT(300);

    // Achievements (None yet)

    public final int score;

    ScoreData(int score) {
        this.score = score;
    }
}
