package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;
import io.mapjhak.goosepatrol.Main;
import io.mapjhak.goosepatrol.components.ItemType;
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

        // remove this when uve done the full thing
        System.out.println("Items used: " + gameManager.getItemsUsed()); 
        System.out.println("Bread used: " + gameManager.getItemsUsed(ItemType.SLICE_OF_BREAD)); 
        System.out.println("Item 2 used: " + gameManager.getItemsUsed(ItemType.ITEM_2));
        System.out.println("Events found: " + gameManager.getEventsTriggered() + " / " + gameManager.getEventCount()); 
        System.out.println("Event score: " + gameManager.getEventScore()); 

        // TODO: can u please make it so it goes to the screen and not just in debug thging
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
