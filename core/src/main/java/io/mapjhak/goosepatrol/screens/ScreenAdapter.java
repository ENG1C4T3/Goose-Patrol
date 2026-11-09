package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.mapjhak.goosepatrol.Main;
import com.badlogic.gdx.utils.viewport.Viewport;

/** Top Level Screen class. Used so we don't need to implement the empty functions in all other screens
 * Extend this class for new game screens*/
public class ScreenAdapter implements Screen {
    final Main game;
    int BUTTON_WIDTH = 150;
    int BUTTON_HEIGHT = 50;

    // the menus are layed out for a 1200x900 window same as the launcher
    // FitViewport scales that to the size
    static final float UI_WIDTH = 1200f;
    static final float UI_HEIGHT = 900f;

    Stage stage;
    Skin skin;

    public ScreenAdapter(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        // Prepare your screen here.
        stage = new Stage(new FitViewport(UI_WIDTH, UI_HEIGHT));
        Gdx.input.setInputProcessor(stage);
        skin = new Skin(Gdx.files.internal("default_ui/uiskin.json"));
    }

    @Override
    public void render(float delta) {
        // Draw your screen here. "delta" is the time since last render in seconds.
        // with a big lag spike, a delta time of say 1s would break animations, set the max delta to 1/30s
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));

        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;

        // Resize your screen here. The parameters represent the new window size.
        // without this the stage keeps the old window size, so clicks get mapped to the wrong place and buttons stop working
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void hide() {
        // This method is called when another screen replaces this one.
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        // Destroy screen's assets here.
        stage.dispose();
        skin.dispose();
    }
}
