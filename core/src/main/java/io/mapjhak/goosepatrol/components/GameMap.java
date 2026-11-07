
package io.mapjhak.goosepatrol.components;


import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;



// GameMap manages information about the map. This includes the tiledMap that
// is displayed, the bounds of the map, the location where the player spawns,
// and an array of collision rectangles as obstacles.

public class GameMap {
    public static final float UNIT_SCALE = 1f;

    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer mapRenderer;
    private Rectangle hitbox = new Rectangle();
    private Rectangle bounds;
    private Vector2 playerSpawn;

    private Array<Rectangle> obstacles = new Array<>();

    public GameMap(float width, float height) {
        bounds = new Rectangle(0, 0, width, height);
    }

    public GameMap(String fileName, SpriteBatch batch) {
        tiledMap = new TmxMapLoader().load(fileName);
        mapRenderer = new OrthogonalTiledMapRenderer(tiledMap, UNIT_SCALE, batch);

        int width = tiledMap.getProperties().get("width", 0, Integer.class);
        int height = tiledMap.getProperties().get("height", 0, Integer.class);
        int tileWidth = tiledMap.getProperties().get("tilewidth", 0, Integer.class);
        int tileHeight = tiledMap.getProperties().get("tileheight", 0, Integer.class);
        bounds = new Rectangle(0, 0, width * tileWidth * UNIT_SCALE, height * tileHeight * UNIT_SCALE);
        playerSpawn = new Vector2(tileWidth * UNIT_SCALE, tileHeight * UNIT_SCALE);

        MapLayer layer = tiledMap.getLayers().get("collision");
        if (layer != null) {
            for (MapObject mapObject : layer.getObjects()) {
                if (mapObject instanceof RectangleMapObject) {
                    Rectangle rectangle = ((RectangleMapObject) mapObject).getRectangle();
                    float rectX = rectangle.x;
                    float rectY = rectangle.y;
                    float rectW = rectangle.width;
                    float rectH = rectangle.height;

                    float boxX = rectX * UNIT_SCALE;
                    float boxY = rectY * UNIT_SCALE;
                    float boxW = rectW * UNIT_SCALE;
                    float boxH = rectH * UNIT_SCALE;

                    Rectangle obstacle = new Rectangle();
                    obstacle.set(boxX, boxY, boxW, boxH);
                    obstacles.add(obstacle);
                }
            }
        }
    }

    public void render(OrthographicCamera camera) {
        if (mapRenderer != null) {
            mapRenderer.setView(camera);
            mapRenderer.render();
        }
    }

    public boolean hitsWall(Sprite sprite) {
        float spriteWidth = sprite.getWidth();
        float spriteHeight = sprite.getHeight();
        hitbox.set(sprite.getX(), sprite.getY(), spriteWidth, spriteHeight);

        for (Rectangle obstacle : obstacles) {
            if (hitbox.overlaps(obstacle)) {
                return true;
            }
        }
        return false;
    }

    public float getWidth() {
        return bounds.width;
    }

    public float getHeight() {
        return bounds.height;
    }

    public Array<Rectangle> getWalls() {
        return obstacles;
    }

    //getterr
    public Vector2 getPlayerSpawn() {
        return playerSpawn;
    }

    // if anything is in bounds?
    public boolean isWithinBounds(Circle hitbox){
        return bounds.contains(hitbox);
    }

    // Check if a given Circle collides with anything in the map
    public boolean collidesWith(Circle hitbox) {

        // is the hitbox outside the map?
        if (!isWithinBounds(hitbox)) {
            return false;
        }

        // check if any obstacle intersects the hitbox?
        for (Rectangle obstacle : obstacles) {
            if (Intersector.overlaps(hitbox, obstacle)) {
                return false;
            }
        }

        return true;
    } 

    //getter
    public TiledMap getTiledMap(){
        return tiledMap;
    }

    //remove the map once we done using it (libGDX said this important)
    public void dispose() {
        if (mapRenderer != null) {
            mapRenderer.dispose();
        }
        if (tiledMap != null) {
            tiledMap.dispose();
        }
    }


}
