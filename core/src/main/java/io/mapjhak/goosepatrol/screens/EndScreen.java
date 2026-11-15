package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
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
            System.out.println("Item 2 used: " + gameManager.getItemsUsed(ItemType.RUBBER_CHICKEN));
            System.out.println("Events found: " + gameManager.getEventsTriggered() + " / " + gameManager.getEventCount()); 
            System.out.println("Event score: " + gameManager.getEventScore()); 
        }
        

        // TODO:  pls check this stuff adding it in github editor LMAO 
        Label itemsLabel = new Label("Items used: " + gameManager.getItemsUsed(), skin);
        itemsLabel.setPosition(500, 500);
        stage.addActor(itemsLabel);
        
        Label breadLabel = new Label("Bread used: " + gameManager.getItemsUsed(ItemType.SLICE_OF_BREAD), skin);
        breadLabel.setPosition(500, 460);
        stage.addActor(breadLabel);
        
        Label item2Label = new Label("Item 2 used: " + gameManager.getItemsUsed(ItemType.RUBBER_CHICKEN), skin);
        item2Label.setPosition(500, 420);
        stage.addActor(item2Label);
        
        Label eventsLabel = new Label("Events found: " + gameManager.getEventsTriggered() + " / " + gameManager.getEventCount(), skin);
        eventsLabel.setPosition(500, 360);
        stage.addActor(eventsLabel);
        
        Label scoreLabel = new Label("Event score: " + gameManager.getEventScore(), skin);
        scoreLabel.setPosition(500, 320);
        stage.addActor(scoreLabel);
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
