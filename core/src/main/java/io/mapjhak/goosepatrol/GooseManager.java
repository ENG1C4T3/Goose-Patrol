package io.mapjhak.goosepatrol;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class GooseManager {
    private static final int START_GEESE = 3;
    private static final int MAX_GEESE = 8;
    private static final float SPAWN_INTERVAL = 6.0f;
    private static final float MIN_SPAWN_DISTANCE = 200.0f;
    private static final int SPAWN_ATTEMPTS = 10;
    private static final String TEXTURE_PATH = "goose.png";

    private final Array<Goose> geese = new Array<>();
    private final Texture goosTexture;
    private final Student student;
    private final Rectangle bounds;

    private float spawnTimer = 0.0f;
    private int dispersedCount = 0;

    private final Vector2 candidate = new Vector2();
    private final Vector2 bestSpawn = new Vector2();



    

}
