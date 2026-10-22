package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.mapjhak.goosepatrol.Main;

public class SettingsScreen extends ScreenAdapter{
    public SettingsScreen (final Main game) {super(game);}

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
                game.setScreen(new TitleScreen(game));
            }
        });
        stage.addActor(backButton);

    }

}
