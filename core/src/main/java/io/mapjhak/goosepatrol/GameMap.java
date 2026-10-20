
package io.mapjhak.goosepatrol;


import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.maps.tiled.TiledMap;



// GameMap manages information about the map. This includes the tiledMap that
// is displayed, the bounds of the map, the location where the player spawns,
// and an array of collision rectangles as obstacles.

public class GameMap {
    private TiledMap tiledMap;
    private Rectangle bounds;
    private Vector2 playerSpawn;

    private Array<Rectangle> obstacles = new Array<>();

    public GameMap(float width, float height) {
        bounds = new Rectangle(0, 0, width, height);
    }

    //getterr
    public Vector2 getPlayerSpawn() {
        return playerSpawn;
    }

    // if anything is in bounds?
    public boolean isWithinBounds(Circle hitbox){
        return bounds.contains(hitbox);
    }

    // Check if a given Rectangle is within the
    public boolean isWalkable(Circle hitbox) {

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
        if (tiledMap != null) {
            tiledMap.dispose();
        }
    }


}
