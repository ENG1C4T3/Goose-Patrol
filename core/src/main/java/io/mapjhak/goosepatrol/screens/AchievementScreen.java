package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.components.Achievement;
import io.mapjhak.goosepatrol.managers.AchievementManager;
import io.mapjhak.goosepatrol.managers.GameManager;


public class AchievementScreen extends ScreenAdapter {

    /** The Screen to return to when exiting the menu */
    Screen next;
    GameManager gameManager;
    Main game;
    AchievementManager achievementManager;
    Achievement [] achievementList;

    public AchievementScreen (final Main game) {
        super(game);
        this.game = game;
        next = new TitleScreen(game);
        achievementManager = new AchievementManager("data/achievements.json");
        achievementList = achievementManager.getAllAchievements();
    }

    public AchievementScreen (final Main game, GameManager gameManager) {
        super(game);
        this.game = game;
        this.gameManager = gameManager;
        next = new GameScreen(game, gameManager);
        this.achievementManager = gameManager.getAchievementManager();
        achievementList = achievementManager.getAllAchievements();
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
            50,
            (stage.getHeight() - 100)
        );
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(next);
            }
        });
        stage.addActor(backButton);

        // Reset achievements button
        TextButton resetButton = new TextButton("Reset", skin);
        resetButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        resetButton.setPosition(
            50,
            100
        );
        resetButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                achievementManager.resetAchievements();
                if (gameManager != null) {
                    game.setScreen(new AchievementScreen(game, gameManager));
                } else {
                    game.setScreen(new AchievementScreen(game));
                }
            }
        });
        stage.addActor(resetButton);

        // Achievement badge backgrounds
        Table achievementBackgroundTable = new Table();
        achievementBackgroundTable.setPosition(stage.getWidth()/1.7f, stage.getHeight()/2f);
        achievementBackgroundTable.defaults().minWidth(300).minHeight(150);

        // Achievement titles
        Table achievementTitleTable = new Table();
        achievementTitleTable.setPosition(stage.getWidth()/1.7f - 10, stage.getHeight()/2f + 40);
        achievementTitleTable.defaults().minWidth(250).minHeight(50);

        // Achievement descriptions
        Table achievementDescTable = new Table();
        achievementDescTable.setPosition(stage.getWidth()/1.7f, stage.getHeight()/2f - 10);
        achievementDescTable.defaults().minWidth(250).minHeight(50);

        // 4 Rows of 3 achievements
        int achievementNum = 0;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 3; j++) {
                Achievement achievement = achievementManager.getAchievement(achievementNum);
                int rank = achievement.getRank();
                boolean isUnlocked = achievement.isUnlocked();
                String borderStyle;
                String titleStyle;
                if (!isUnlocked) {
                    borderStyle = "achievement-locked";
                    titleStyle = "default";
                } else if (rank == 1) {
                    borderStyle = "achievement-bronze";
                    titleStyle = "bronze";
                } else if (rank == 2) {
                    borderStyle = "achievement-silver";
                    titleStyle = "silver";
                } else {
                    borderStyle = "achievement-gold";
                    titleStyle = "gold";
                }
                achievementNum++;

                Button achievementBackground = new Button(skin, borderStyle);
                achievementBackgroundTable.add(achievementBackground).space(70, 20, 70, 20);

                // Achievement titles are hidden until they are unlocked
                String title;
                float opacity;
                if (!achievement.isUnlocked()) {
                    title = "???";
                    opacity = 0.7f;
                } else {
                    title = achievement.getTitle();
                    opacity = 1;
                }
                ImageTextButton achievementTitle = new ImageTextButton(title, skin, titleStyle);
                achievementTitle.setColor(1, 1, 1, opacity);
                achievementTitleTable.add(achievementTitle).space(170, 70, 170, 70);

                Label achievementDesc = new Label(achievement.getDescription(), skin);
                achievementDesc.setColor(1, 1, 1, opacity);
                achievementDescTable.add(achievementDesc).space(170, 70, 170, 70);
            }
            achievementBackgroundTable.row();
            achievementTitleTable.row();
            achievementDescTable.row();
        }

        //achievementDescTable.setDebug(true);
        stage.addActor(achievementBackgroundTable);
        stage.addActor(achievementTitleTable);
        stage.addActor(achievementDescTable);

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
