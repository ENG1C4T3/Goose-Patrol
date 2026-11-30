package io.mapjhak.goosepatrol.cucumber.example;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;

/**
 * Assertion steps. Receives the same {@link TestContext} instance as {@link GivenWhenSteps}.
 */
public class ThenSteps {
    private final TestContext context;

    public ThenSteps(TestContext context) {
        this.context = context;
    }

    @Then("the counter is {int}")
    public void theCounterIs(int expected) {
        assertThat(context.getCounter()).isEqualTo(expected);
    }
}
