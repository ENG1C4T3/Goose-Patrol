Feature: Setup check

  Scenario: Cucumber is wired up
    Given a shared counter starting at 1
    When the counter is incremented
    Then the counter is 2

  Scenario: State does not leak between scenarios
    Then the counter is 0
