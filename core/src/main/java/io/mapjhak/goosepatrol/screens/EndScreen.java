package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.components.ItemType;
import io.mapjhak.goosepatrol.components.Leaderboard;
import io.mapjhak.goosepatrol.managers.DebugManager;
import io.mapjhak.goosepatrol.managers.GameManager;
import io.mapjhak.goosepatrol.managers.GameSession;

/**
 * Screen displayed at the end of the game.
 * Shows the player's items used and score and gives the option to
 * Play again or return to the main menu.
 */
public class EndScreen extends ScreenAdapter {

    /**
     * {@link io.mapjhak.goosepatrol.managers.GooseManager} to extract the data from.
     */
    GameManager gameManager;
    static Leaderboard leaderboard;


    /**
     * Constructs the End Screen
     *
     * @param game          The {@link io.mapjhak.goosepatrol.Main} instance, used for screen transitions
     * @param gameManager   The {@link io.mapjhak.goosepatrol.managers.GooseManager} with all the data to show
     */
    public EndScreen(Main game, GameManager gameManager) {
        super(game);
        this.gameManager = gameManager;
        leaderboard = new Leaderboard("data/leaderboard.txt");

    }

    /**
     * Called when this screen becomes the current screen of the game.
     * Initialises the UI stage including game over message, game stats and nav buttons
     */
    @Override
    public void show() {
        super.show();

        if (DebugManager.debugMode) {
            System.out.println("Items used: " + gameManager.getItemsUsed());
            System.out.println("Bread used: " + gameManager.getItemsUsed(ItemType.SLICE_OF_BREAD));
            System.out.println("Rubber chickens used: " + gameManager.getItemsUsed(ItemType.RUBBER_CHICKEN));
            System.out.println("Events found: " + gameManager.getEventsTriggered() + " / " + gameManager.getEventCount());
            System.out.println("Event score: " + gameManager.getEventScore());
            leaderboard.printLeaderboard();
        }


        Label.LabelStyle titleStyle = new Label.LabelStyle(skin.getFont("LilitaOne32px"), Color.WHITE);
        Label titleLabel = new Label(gameManager.getEndMessage(), titleStyle);
        titleLabel.setPosition((stage.getWidth() - titleLabel.getWidth()) / 2f, 800);
        stage.addActor(titleLabel);

        String[] leaderboardNames = leaderboard.getNames();
        int[] leaderboardScores = leaderboard.getScores();

        // BELOW IS A MESS I WILL CLEAN UP LATER

        // Leaderboard
        Label leaderboardLabel = new Label("Leaderboard", titleStyle);

        Table leaderboardTable = new Table(skin);

        float tableX = (stage.getWidth() - leaderboardTable.getMaxWidth()) / 2f;
        leaderboardTable.defaults().width(200).uniform();
        leaderboardTable.defaults().height(50).uniform();
        leaderboardTable.setPosition((tableX - (leaderboardTable.getMaxWidth() / 2f)) ,500);

        // Leaderboard Backing
        Image backgroundImage = new Image(skin, "leaderboard-background");
        backgroundImage.setPosition((tableX - 320), 330);
        backgroundImage.setSize(640, 340);

        stage.addActor(backgroundImage);

        for (int i = 0; i < 6; i++) {
            Image rowImage = new Image(skin, "leaderboard-row");
            rowImage.setPosition(tableX - 300, (355 + i*50));
            rowImage.setSize(600, 45);
            stage.addActor(rowImage);
        }

        ImageTextButton rankColumnLabel = new ImageTextButton("Rank", skin, "default");
        Label nameColumnLabel = new Label("Name", titleStyle);
        Label scoreColumnLabel = new Label("Score", titleStyle);

        leaderboardTable.add(rankColumnLabel);
        leaderboardTable.add(nameColumnLabel);
        leaderboardTable.add(scoreColumnLabel);
        leaderboardTable.row();

        for (int i = 0; i < 5; i++) {

            if (i == 0) {
                leaderboardTable.add(new ImageTextButton(Integer.toString(i+1), skin, "gold"));
            } else if (i == 1) {
                leaderboardTable.add(new ImageTextButton(Integer.toString(i+1), skin, "silver"));
            } else if (i == 2) {
                leaderboardTable.add(new ImageTextButton(Integer.toString(i+1), skin, "bronze"));
            } else{
                leaderboardTable.add(new ImageTextButton(Integer.toString(i+1), skin, "default"));
            }
            leaderboardTable.add(new Label(leaderboardNames[i], titleStyle));
            leaderboardTable.add(new Label(Integer.toString(leaderboardScores[i]), titleStyle)).center();
            leaderboardTable.row();
        }

        stage.addActor(leaderboardTable);


        // Score and posting to leaderboard

        Label scoreLabel = new Label("Total score: " + GameSession.getTotalScore(), titleStyle);
        scoreLabel.setPosition((stage.getWidth() - scoreLabel.getWidth()) / 2f, 150);
        stage.addActor(scoreLabel);


        TextField nameTextField = new TextField("Enter Name", skin);
        nameTextField.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        nameTextField.setPosition(stage.getWidth() / 2f - BUTTON_WIDTH - 10, 50);
        stage.addActor(nameTextField);

        TextButton postToLeaderboardButton = new TextButton("Submit Score", skin);
        postToLeaderboardButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        postToLeaderboardButton.setPosition(stage.getWidth() / 2f  + 10, 50);
        postToLeaderboardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String message = leaderboard.newEntry(nameTextField.getText(), GameSession.getTotalScore());
                game.setScreen(new EndScreen(game, gameManager));

            }
        });
        stage.addActor(postToLeaderboardButton);


        TextButton playAgainButton = new TextButton("Play Again", skin);
        playAgainButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        playAgainButton.setPosition(stage.getWidth() / 2f - BUTTON_WIDTH - 10, 700);
        playAgainButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(playAgainButton);

        TextButton menuButton = new TextButton("Main Menu", skin);
        menuButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        menuButton.setPosition(stage.getWidth() / 2f + 10, 700);
        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new TitleScreen(game));
            }
        });
        stage.addActor(menuButton);
    }

    /**
     * Helper Method to add a horizontally centred label
     * @param text  The Text to display.
     * @param y     The y-cord of the label.
     */
    private void addCentredLabel(String text, float y) {
        Label label = new Label(text, skin);
        label.setPosition((stage.getWidth() - label.getWidth()) / 2f, y);
        stage.addActor(label);
    }

    /**
     * Renders the screen.
     * Clears the background to black before rendering ui
     *
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);
        super.render(delta);
    }
}
