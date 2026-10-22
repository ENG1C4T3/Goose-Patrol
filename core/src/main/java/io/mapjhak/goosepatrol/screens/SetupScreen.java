package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.ScreenUtils;
import io.mapjhak.goosepatrol.Main;

public class SetupScreen extends ScreenAdapter{

    public SetupScreen(final Main game) {super(game);}

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 1, 0, 1, true);
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.setScreen(new TitleScreen(game));
        }
    }
}
