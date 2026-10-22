package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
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

        TextButton playButton = new TextButton("Play", skin);
        TextButton settingsButton = new TextButton("Settings", skin);


        playButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        settingsButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);

        playButton.setPosition(
            (Gdx.graphics.getWidth() - BUTTON_WIDTH)/ 2f,
            (Gdx.graphics.getHeight() - BUTTON_HEIGHT)/ 2f + BUTTON_HEIGHT + 20
        );
        settingsButton.setPosition(
            (Gdx.graphics.getWidth() - BUTTON_WIDTH) / 2f,
            (Gdx.graphics.getHeight() - BUTTON_HEIGHT) / 2f
        );

        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SetupScreen(game));
            }
        });

        settingsButton.addListener(new ClickListener() {
            @Override
            public  void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game));
            }
        });

        stage.addActor(playButton);
        stage.addActor(settingsButton);

    }



}
