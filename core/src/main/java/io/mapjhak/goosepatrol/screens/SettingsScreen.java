package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.managers.GameManager;
import io.mapjhak.goosepatrol.components.SfxMusic;

/**
 * Screen to handle changing settings, can be accessed from multiple places and
 * handles returning to the correct one
 */
public class SettingsScreen extends ScreenAdapter {

    /** The Screen to return to when exiting the menu */
    Screen next;

    // todo i feel like passing the screen classes directly would be better but this
    // works

    /**
     * Constructs a new {@link SettingsScreen} when accessed from the main menu
     * Sets next screen to a new {@link TitleScreen}
     *
     * @param game  The main game instance, used for screen transitions.
     */
    public SettingsScreen(final Main game) {
        super(game);
        next = new TitleScreen(game);
    }

    /**
     * Constructs a new {@link SettingsScreen} when accessed from the pause menu
     * Sets next screen to the current {@link GameScreen}, preserving gamestate.
     * @param game          The main game instance, used for screen transitions.
     * @param gameManager   The active {@link GameManager} with the current sessions state.
     */
    public SettingsScreen(final Main game, GameManager gameManager) {
        super(game);
        next = new GameScreen(game, gameManager);
    }

    /**
     * Called when this screen becomes the current screen of the application.
     * Initialises the stage, including navigation button to return to previous screen
     */
    @Override
    public void show() {
        super.show();

        // Back button
        TextButton backButton = new TextButton("Back", skin);
        backButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        backButton.setPosition(
                100,
                (stage.getHeight() - 100));

        // VOLUME
        Table volumeSettingsTable = new Table();
        volumeSettingsTable.setPosition(stage.getWidth() / 1.5f, stage.getHeight() / 1.5f);
        volumeSettingsTable.defaults().minWidth(200).minHeight(50);

        // Master Volume
        HorizontalGroup masterVolumeGroup = new HorizontalGroup();

        Label masterVolumeLabel = new Label("Master Volume  ", skin, "title");
        masterVolumeGroup.addActor(masterVolumeLabel);

        Label masterVolumeValueLabel = new Label(Integer.toString(SfxMusic.getMasterVolume()), skin, "title");

        TextButton masterVolumeDownButton = new TextButton("<", skin, "large");
        masterVolumeDownButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SfxMusic.changeMasterVolumeBy(-10);
                masterVolumeValueLabel.setText(Integer.toString(SfxMusic.getMasterVolume()));
            }
        });
        masterVolumeGroup.addActor(masterVolumeDownButton);

        masterVolumeGroup.addActor(masterVolumeValueLabel);

        TextButton masterVolumeUpButton = new TextButton(">", skin, "large");
        masterVolumeUpButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SfxMusic.changeMasterVolumeBy(10);
                masterVolumeValueLabel.setText(Integer.toString(SfxMusic.getMasterVolume()));
            }
        });
        masterVolumeGroup.addActor(masterVolumeUpButton);
        volumeSettingsTable.add(masterVolumeGroup);
        volumeSettingsTable.row();

        // Music Volume
        HorizontalGroup musicVolumeGroup = new HorizontalGroup();

        Label musicVolumeLabel = new Label("Music Volume      ", skin, "title");
        musicVolumeGroup.addActor(musicVolumeLabel);

        Label musicVolumeValueLabel = new Label(Integer.toString(SfxMusic.getMusicVolume()), skin, "title");

        TextButton musicVolumeDownButton = new TextButton("<", skin, "large");
        musicVolumeDownButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SfxMusic.changeMusicVolumeBy(-10);
                musicVolumeValueLabel.setText(Integer.toString(SfxMusic.getMusicVolume()));
            }
        });
        musicVolumeGroup.addActor(musicVolumeDownButton);

        musicVolumeGroup.addActor(musicVolumeValueLabel);

        TextButton musicVolumeUpButton = new TextButton(">", skin, "large");
        musicVolumeUpButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SfxMusic.changeMusicVolumeBy(10);
                musicVolumeValueLabel.setText(Integer.toString(SfxMusic.getMusicVolume()));
            }
        });
        musicVolumeGroup.addActor(musicVolumeUpButton);
        volumeSettingsTable.add(musicVolumeGroup);
        volumeSettingsTable.row();

        // SFX Volume
        HorizontalGroup SFXVolumeGroup = new HorizontalGroup();

        Label SFXVolumeLabel = new Label("SFX Volume          ", skin, "title");
        SFXVolumeGroup.addActor(SFXVolumeLabel);

        Label SFXVolumeValueLabel = new Label(Long.toString(SfxMusic.getSfxVolume()), skin, "title");

        TextButton SFXVolumeDownButton = new TextButton("<", skin, "large");
        SFXVolumeDownButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SfxMusic.changeSFXVolumeBy(-10);
                SFXVolumeValueLabel.setText(Long.toString(SfxMusic.getSfxVolume()));
            }
        });
        SFXVolumeGroup.addActor(SFXVolumeDownButton);

        SFXVolumeGroup.addActor(SFXVolumeValueLabel);

        TextButton SFXVolumeUpButton = new TextButton(">", skin, "large");
        SFXVolumeUpButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SfxMusic.changeSFXVolumeBy(10);
                SFXVolumeValueLabel.setText(Long.toString(SfxMusic.getSfxVolume()));
            }
        });
        SFXVolumeGroup.addActor(SFXVolumeUpButton);
        volumeSettingsTable.add(SFXVolumeGroup);

        stage.addActor(volumeSettingsTable);

        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(next);
            }
        });
        stage.addActor(backButton);

        TextButton clearLeaderboardButton = new TextButton("Clear Leaderboard", skin);
        clearLeaderboardButton.setSize(BUTTON_WIDTH * 2, BUTTON_HEIGHT);
        clearLeaderboardButton.setPosition(stage.getWidth() / 2f, 50);
        clearLeaderboardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                EndScreen.leaderboard.deleteLeaderboardData();
            }
        });
        stage.addActor(clearLeaderboardButton);

    }

    /**
     * Render the setting screen, clears background to dark grey before drawing
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.2f, 0.2f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        super.render(delta);
    }
}
