package io.mapjhak.goosepatrol.cucumber.example;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

/**
 * Setup and action steps. State goes through the injected {@link TestContext}.
 */
public class GivenWhenSteps {
    private final TestContext context;

    public GivenWhenSteps(TestContext context) {
        this.context = context;
    }

    @Given("a shared counter starting at {int}")
    public void aSharedCounterStartingAt(int start) {
        context.setCounter(start);
    }

    @When("the counter is incremented")
    public void theCounterIsIncremented() {
        context.setCounter(context.getCounter() + 1);
    }
}
