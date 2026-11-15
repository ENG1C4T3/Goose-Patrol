package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.components.ItemType;
import io.mapjhak.goosepatrol.managers.DebugManager;
import io.mapjhak.goosepatrol.managers.GameManager;

public class EndScreen extends ScreenAdapter {
    GameManager gameManager;

    public EndScreen(Main game, GameManager gameManager) {
        super(game);
        this.gameManager = gameManager;
    }

    @Override
    public void show() {
        super.show();

        if (DebugManager.debugMode) {
            System.out.println("Items used: " + gameManager.getItemsUsed());
            System.out.println("Bread used: " + gameManager.getItemsUsed(ItemType.SLICE_OF_BREAD));
            System.out.println("Rubber chickens used: " + gameManager.getItemsUsed(ItemType.RUBBER_CHICKEN));
            System.out.println("Events found: " + gameManager.getEventsTriggered() + " / " + gameManager.getEventCount());
            System.out.println("Event score: " + gameManager.getEventScore());
        }

        Label.LabelStyle titleStyle = new Label.LabelStyle(skin.getFont("LilitaOne32px"), Color.WHITE);
        Label titleLabel = new Label(gameManager.getEndMessage(), titleStyle);
        titleLabel.setPosition((stage.getWidth() - titleLabel.getWidth()) / 2f, 650);
        stage.addActor(titleLabel);

        addCentredLabel("Items used: " + gameManager.getItemsUsed(), 560);
        addCentredLabel("Bread used: " + gameManager.getItemsUsed(ItemType.SLICE_OF_BREAD), 520);
        addCentredLabel("Rubber chickens used: " + gameManager.getItemsUsed(ItemType.RUBBER_CHICKEN), 480);
        addCentredLabel("Events found: " + gameManager.getEventsTriggered() + " / " + gameManager.getEventCount(), 440);
        addCentredLabel("Event score: " + gameManager.getEventScore(), 400);

        TextButton playAgainButton = new TextButton("Play Again", skin);
        playAgainButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        playAgainButton.setPosition(stage.getWidth() / 2f - BUTTON_WIDTH - 10, 280);
        playAgainButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(playAgainButton);

        TextButton menuButton = new TextButton("Main Menu", skin);
        menuButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        menuButton.setPosition(stage.getWidth() / 2f + 10, 280);
        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new TitleScreen(game));
            }
        });
        stage.addActor(menuButton);
    }

    private void addCentredLabel(String text, float y) {
        Label label = new Label(text, skin);
        label.setPosition((stage.getWidth() - label.getWidth()) / 2f, y);
        stage.addActor(label);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);
        super.render(delta);
    }

    @Override
    public void dispose() {
        super.dispose();
    }

}
