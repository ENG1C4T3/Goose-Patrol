package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.mapjhak.goosepatrol.GameManager;
import io.mapjhak.goosepatrol.Main;

public class SettingsScreen extends ScreenAdapter{
    Screen next;

    // todo i feel like passing the screen classes directly would be better but this works
    public SettingsScreen (final Main game) {
        super(game);
        next = new TitleScreen(game);
    }
    public SettingsScreen (final Main game, GameManager gameManager) {
        super(game);
        next = new GameScreen(game, gameManager);
    }

    @Override
    public void show() {
        super.show();

        TextButton backButton = new TextButton("Back", skin);
        backButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        backButton.setPosition(
            (Gdx.graphics.getWidth() - BUTTON_WIDTH) / 2f ,
            (Gdx.graphics.getHeight() - BUTTON_HEIGHT) / 2f
        );

        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(next);
            }
        });
        stage.addActor(backButton);

    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.2f, 0.2f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        super.render(delta);
    }
}
