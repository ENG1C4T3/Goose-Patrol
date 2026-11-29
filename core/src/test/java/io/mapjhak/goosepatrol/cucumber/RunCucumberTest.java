package io.mapjhak.goosepatrol.cucumber;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Run the Cucumber tests.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("io/mapjhak/goosepatrol")
public class RunCucumberTest { }
