package io.mapjhak.goosepatrol.example;

import com.badlogic.gdx.Gdx;
import io.mapjhak.goosepatrol.support.HeadlessFilesExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Shows the HeadlessFiles fake being used for asset access.
 */
@ExtendWith(HeadlessFilesExtension.class)
class HeadlessFilesExampleTest {
    @Test
    void internalAssetsAreReadable() {
        assertThat(Gdx.files.internal("assets.txt").exists()).isTrue();
    }
}
