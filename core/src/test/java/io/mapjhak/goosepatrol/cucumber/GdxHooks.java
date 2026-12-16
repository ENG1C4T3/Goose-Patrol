package io.mapjhak.goosepatrol.cucumber;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import io.cucumber.java.BeforeAll;

/**
 * Hooks for the GDX environment.
 */
public class GdxHooks {
    /**
     * Start the GDX environment in a headless application.
     */
    @BeforeAll
    public static void startGdx() {
        new HeadlessApplication(new ApplicationAdapter() {
        }, new HeadlessApplicationConfiguration());
    }
}
