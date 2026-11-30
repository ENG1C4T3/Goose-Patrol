package io.mapjhak.goosepatrol.support;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.backends.headless.HeadlessFiles;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * JUnit 5 extension that installs a {@link HeadlessFiles} fake as {@code Gdx.files}.
 * Use with {@code @ExtendWith(HeadlessFilesExtension.class)} on tests that touch the LibGDX file API.
 */
public class HeadlessFilesExtension implements BeforeEachCallback, AfterEachCallback {
    private Files previous;

    @Override
    public void beforeEach(ExtensionContext context) {
        previous = Gdx.files;
        Gdx.files = new HeadlessFiles();
    }

    @Override
    public void afterEach(ExtensionContext context) {
        Gdx.files = previous;
    }
}
