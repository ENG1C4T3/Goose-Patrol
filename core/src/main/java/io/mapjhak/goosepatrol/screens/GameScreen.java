package io.mapjhak.goosepatrol.screens;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import io.mapjhak.goosepatrol.GameManager;
import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.SfxMusic;


public class GameScreen extends ScreenAdapter{
    Group pauseMenu;
    GameManager gameManager = new GameManager();
    public GameScreen(Main game){
        super(game);
        pauseMenu = new Group();
    }
    @Override
    public void show() {
        super.show();
        gameManager.startGame();
        SfxMusic.gameMusic.play();
        SfxMusic.gameMusic.setVolume(0.3f);
        SfxMusic.gameMusic.setLooping(true);

        TextButton settingsButton = new TextButton("Settings", skin);
        settingsButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        settingsButton.setPosition(
            20,
            Gdx.graphics.getHeight() - 20 - BUTTON_HEIGHT
        );
        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game, "game"));
            }
        });
        pauseMenu.addActor(settingsButton);

        TextButton restartButton = new TextButton("Restart", skin);
        restartButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        restartButton.setPosition(
            40 + BUTTON_WIDTH,
            Gdx.graphics.getHeight() - 20 - BUTTON_HEIGHT
        );
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
                SfxMusic.gameMusic.stop();
                SfxMusic.gameMusic.play();
            }
        });
        pauseMenu.addActor(restartButton);

        TextButton quitButton = new TextButton("Quit", skin);
        quitButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        quitButton.setPosition(
            60 + BUTTON_WIDTH*2,
            Gdx.graphics.getHeight() - 20 - BUTTON_HEIGHT
        );
        quitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SfxMusic.gameMusic.stop();
                game.setScreen(new TitleScreen(game));
            }
        });
        pauseMenu.addActor(quitButton);
        pauseMenu.setVisible(false);
        stage.addActor(pauseMenu);
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 1f / 30f);
        gameManager.tick(delta);
        gameManager.render();

    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        gameManager.viewport.update(width, height, true);
    }

    @Override
    public void pause() {
        super.pause();
        SfxMusic.gameMusic.pause();
        pauseMenu.setVisible(true);
    }

    @Override
    public void resume() {
        super.resume();
        SfxMusic.gameMusic.play();
        pauseMenu.setVisible(false);
    }
}
