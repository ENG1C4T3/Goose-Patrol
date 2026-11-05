package io.mapjhak.goosepatrol.screens;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.mapjhak.goosepatrol.GameManager;
import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.SfxMusic;


public class GameScreen extends ScreenAdapter{
    Group pauseMenu;
    GameManager gameManager;

    boolean isRunning;

    public GameScreen(Main game){
        super(game);
        isRunning = true;
        pauseMenu = new Group();
        gameManager = new GameManager();
    }

    public GameScreen(Main game, GameManager gameManager){
        super(game);
        isRunning = false;
        pauseMenu = new Group();
        this.gameManager = gameManager;
    }

    @Override
    public void show() {
        super.show();
        gameManager.startGame();
        if (isRunning) {
            SfxMusic.gameMusic.play();
            SfxMusic.gameMusic.setVolume(0.3f);
            SfxMusic.gameMusic.setLooping(true);
        }
        if (!isRunning) {
            if (isRunning) {
            SfxMusic.gameMusic.play();
            SfxMusic.gameMusic.setVolume(0.3f);
            SfxMusic.gameMusic.setLooping(true);
            SfxMusic.gameMusic.pause();
        }
        }

        TextButton pauseButton = new TextButton("||", skin);
        pauseButton.setSize(25, 25);
        pauseButton.setPosition(Gdx.graphics.getWidth()-50, Gdx.graphics.getHeight()-50);
        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y){
                isRunning = !isRunning;
                if (isRunning) SfxMusic.gameMusic.play();
                else SfxMusic.gameMusic.pause();
            }
        });
        stage.addActor(pauseButton);

        TextButton settingsButton = new TextButton("Settings", skin);
        settingsButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        settingsButton.setPosition(
            20,
            stage.getHeight() - 20 - BUTTON_HEIGHT
        );
        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game, gameManager));
            }
        });
        pauseMenu.addActor(settingsButton);

        TextButton restartButton = new TextButton("Restart", skin);
        restartButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        restartButton.setPosition(
            40 + BUTTON_WIDTH,
            stage.getHeight() - 20 - BUTTON_HEIGHT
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
            stage.getHeight() - 20 - BUTTON_HEIGHT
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

        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.ESCAPE) {
                    isRunning = !isRunning;
                }
                if (isRunning) SfxMusic.gameMusic.play();
                else SfxMusic.gameMusic.pause();
                return false;
            }
        });

        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 1f / 30f);
        if (isRunning) {
            gameManager.tick(delta);
        }
        pauseMenu.setVisible(!isRunning);
        gameManager.render();
        super.render(delta);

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
