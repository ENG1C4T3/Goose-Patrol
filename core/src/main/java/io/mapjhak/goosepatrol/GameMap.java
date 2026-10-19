
package io.mapjhak.goosepatrol;


import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.maps.tiled.TiledMap;



// GameMap class. implements the Map of the game.
// Note that many other fields could eventually be introduced.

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
    public boolean isWithinBounds(Rectangle hitbox){
        if (bounds.contains(hitbox)) {
            return true;
        } else {
            return false;
        }
    }

    // is hitbox inside map? does hitbox avoid walls n stuff?
    public boolean isWalkable(Rectangle hitbox) {

        // is the hitbox outside the map?
        if (!isWithinBounds(hitbox)) {
            return false;
        }

        // is the hitbox overlapping an obstacle or wall?
        for (Rectangle obstacle : obstacles) {
            if (hitbox.overlaps(obstacle)) {
                return false;
            }
        }

        // if its true it means that the position is walkable 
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
