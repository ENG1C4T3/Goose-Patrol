package io.mapjhak.goosepatrol.cucumber.example;

/**
 * Per-scenario state shared between step definition classes.
 * PicoContainer creates one instance per scenario and injects it into every step class that asks for it.
 */
public class TestContext {
    private int counter;

    public int getCounter() {
        return counter;
    }

    public void setCounter(int counter) {
        this.counter = counter;
    }
}
