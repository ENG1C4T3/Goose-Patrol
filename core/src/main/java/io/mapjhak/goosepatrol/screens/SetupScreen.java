package io.mapjhak.goosepatrol.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.mapjhak.goosepatrol.Main;

import io.mapjhak.goosepatrol.components.MapSettings;

public class SetupScreen extends ScreenAdapter{
    Group difficultyMenu;

    public SetupScreen(final Main game) {
        super(game);
        difficultyMenu = new Group();
    }

    @Override
    public void show() {
        super.show();

        TextButton playButton = new TextButton("Play", skin);
        playButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        playButton.setPosition(
            (stage.getWidth() - BUTTON_WIDTH) / 2f,
            (stage.getHeight() - BUTTON_HEIGHT)/ 2f - 100
        );
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(playButton);

        final TextButton lightDarkButton = new TextButton("Day ☀️", skin);
        lightDarkButton.setSize(BUTTON_WIDTH,BUTTON_HEIGHT);
        lightDarkButton.setPosition(

            (stage.getWidth() - BUTTON_WIDTH) / 2f,
            (stage.getHeight() - BUTTON_HEIGHT) / 2f - 100 - BUTTON_HEIGHT - 20

        );

        if (MapSettings.nightMode) {

            lightDarkButton.setText("Night 🌙") ;
        }

        lightDarkButton.addListener(new ClickListener() {
            @Override 
            public void clicked(InputEvent event,float x , float y) {
                if (MapSettings.nightMode) {
                    MapSettings.nightMode=false;
                    lightDarkButton.setText("Day");

                }else{
                    MapSettings.nightMode = true;
                    lightDarkButton.setText("Night");
                }
            }
            
        });
        stage.addActor(lightDarkButton);
        TextButton beginnerButton = new TextButton("Beginner", skin);
        beginnerButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        beginnerButton.setPosition(0, 0);
        beginnerButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Set difficulty to Beginner");
            }
        });
        difficultyMenu.addActor(beginnerButton);

        TextButton normalButton = new TextButton("Normal", skin);
        normalButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        normalButton.setPosition(BUTTON_WIDTH + 20, 0);
        normalButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Set difficulty to Normal");
            }
        });
        difficultyMenu.addActor(normalButton);

        TextButton ExpertButton = new TextButton("Expert", skin);
        ExpertButton.setSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        ExpertButton.setPosition(2*BUTTON_WIDTH+40, 0);
        ExpertButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Set difficulty to Expert");
            }
        });
        difficultyMenu.addActor(ExpertButton);

        difficultyMenu.setPosition(
            stage.getWidth()/2f-1.5f*BUTTON_WIDTH-20,
            stage.getHeight()/2f
        );
        stage.addActor(difficultyMenu);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.2f, 0.2f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        super.render(delta);
    }
}
