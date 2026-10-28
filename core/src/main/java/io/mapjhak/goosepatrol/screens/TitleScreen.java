package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.mapjhak.goosepatrol.Main;

public class TitleScreen extends ScreenAdapter{


    public TitleScreen(Main game) {
        super(game);
    }

    @Override
    public void show() {
        super.show();

        Label title = new Label("Goose Patrol", skin);
        title.setScale(100);// todo: find how to resize text (this doesnt work)
        title.setPosition(
            Gdx.graphics.getWidth()/2f,
            Gdx.graphics.getHeight()-50, 1);
        stage.addActor(title);


        TextButton playButton = new TextButton("Play", skin);
        playButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        playButton.setPosition(
            (Gdx.graphics.getWidth() - BUTTON_WIDTH)/ 2f,
            (Gdx.graphics.getHeight() - BUTTON_HEIGHT)/ 2f + BUTTON_HEIGHT + 20
        );
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SetupScreen(game));
            }
        });
        stage.addActor(playButton);


        TextButton settingsButton = new TextButton("Settings", skin);
        settingsButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        settingsButton.setPosition(
            (Gdx.graphics.getWidth() - BUTTON_WIDTH) / 2f,
            (Gdx.graphics.getHeight() - BUTTON_HEIGHT) / 2f
        );
        settingsButton.addListener(new ClickListener() {
            @Override
            public  void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game));
            }
        });
        stage.addActor(settingsButton);

    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.2f, 0.2f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        super.render(delta);
    }
}
