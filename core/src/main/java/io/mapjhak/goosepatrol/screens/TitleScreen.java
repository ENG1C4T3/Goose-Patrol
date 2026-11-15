package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import io.mapjhak.goosepatrol.Main;

public class TitleScreen extends ScreenAdapter{
    private Texture logoTexture;


    public TitleScreen(Main game) {
        super(game);
    }

    @Override
    public void show() {
        super.show();

        // epic goose logo at the top of the screen;
        // true enables mipmaps to keep it smooth when shrunk.
        logoTexture = new Texture(Gdx.files.internal("logo.png"), true);
        logoTexture.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);

        Image logo = new Image(logoTexture);
        float logoWidth = 560f;
        // keep the fixed size even when resizing the screen
        float logoHeight = logoWidth * logoTexture.getHeight() / logoTexture.getWidth();
        logo.setSize(logoWidth, logoHeight);
        logo.setPosition(
            (stage.getWidth() - logoWidth) / 2f,
            stage.getHeight() - logoHeight - 20);
        stage.addActor(logo);


        TextButton playButton = new TextButton("Play", skin);
        playButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        playButton.setPosition(
            (stage.getWidth() - BUTTON_WIDTH)/ 2f,
            (stage.getHeight() - BUTTON_HEIGHT)/ 2f + BUTTON_HEIGHT + 20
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
            (stage.getWidth() - BUTTON_WIDTH) / 2f,
            (stage.getHeight() - BUTTON_HEIGHT) / 2f
        );
        settingsButton.addListener(new ClickListener() {
            @Override
            public  void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game));
            }
        });
        stage.addActor(settingsButton);

        TextButton quitButton = new TextButton("Quit", skin);
        quitButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        quitButton.setPosition((stage.getWidth() - BUTTON_WIDTH) / 2f, (stage.getHeight() - BUTTON_HEIGHT) / 2f - BUTTON_HEIGHT -20);
        quitButton.addListener(new ClickListener() {
            @Override 
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });
        stage.addActor(quitButton);

    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);
        super.render(delta);
    }

    @Override
    public void dispose() {
        super.dispose();
        logoTexture.dispose();
    }



}
