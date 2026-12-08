package io.mapjhak.goosepatrol.managers;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import io.mapjhak.goosepatrol.entities.Goose;
import io.mapjhak.goosepatrol.entities.Item;

public class GooseBehaviour {
    private static final float MIN_GOOSE_GAP = 18f;

    /**
     * Maintains a certain distance between each goose
     */
    public void maintainGooseGap(Array<Goose> geese) {
        for (int i = 0; i < geese.size; i++) {
            for (int j = i + 1; j < geese.size; j++) {
                Goose goose = geese.get(i);
                Goose other = geese.get(j);

                Vector2 push = goose.getCentre().cpy().sub(other.getCentre());
                float dist = push.len();

                if (dist >= MIN_GOOSE_GAP || dist == 0.0f) {
                    continue;
                }

                // each goose is pushed away by half of the overlap
                push.setLength((MIN_GOOSE_GAP - dist) * 0.5f);
                goose.moveCentre(push);
                other.moveCentre(push.scl(-1.0f));
            }

        }

    }

    /**
     * Makes a goose react to the ground items
     * 
     * @param goose       to react
     * @param groundItems for the goose to reach to
     * @param dt          time since last frame
     * @return tryToEat(goose, groundItems, dt);
     */
    public boolean reactToItems(
            Goose goose,
            Array<Goose> geese,
            Array<Item> groundItems,
            float dt) {

        Item scary = findNearestInRange(goose, groundItems, true);
        if (scary != null) {
            goose.scareFrom(scary.getCentre());
        } else {
            Item food = findNearestInRange(goose, groundItems, false);
            if (food != null) {
                goose.distractTo(food.getCentre());
            }
        }

        return tryToEat(goose, geese, groundItems, dt);
    }

    /**
     * Find either an attracting item within range or a scaring item within
     * range
     * 
     * @param goose the goose to find an item for
     * @param items the list of items on the ground
     * @param scary whether the item is scary or not
     * @return the item, if found, null otherwise
     */
    private Item findNearestInRange(Goose goose, Array<Item> items, boolean scary) {
        Item nearest = null;
        float nearestDist2 = Float.MAX_VALUE;

        for (int i = 0; i < items.size; i++) {
            Item item = items.get(i);
            if (!item.active) {
                continue; // this item doesn't affect geese in this way
            }

            float radius = scary ? item.data.gooseScareRadius : item.data.gooseAttractionRadius;
            if (radius <= 0.0f) {
                continue;
            }

            // squared distances avoid a square root for every check
            float dist2 = goose.getCentre().dst2(item.getCentre());
            if (dist2 <= radius * radius && dist2 < nearestDist2) {
                nearest = item;
                nearestDist2 = dist2;
            }
        }
        return nearest;
    }

    /**
     * Tries for a given goose to eat the food
     * 
     * @param goose
     * @param groundItems the list of items on the floor
     * @param dt          time since last frame
     * @return true if the goose is currently eating
     */
    private boolean tryToEat(
            Goose goose,
            Array<Goose> geese,
            Array<Item> groundItems,
            float dt) {
        if (!goose.wantsFood()) {
            return false;
        }
        for (int i = 0; i < groundItems.size; i++) {
            Item item = groundItems.get(i);
            if (!isFood(item) || !goose.collidesWith(item)) {
                continue;
            }

            // eat() says yes once the goose has finished the food
            if (goose.eat(dt)) {
                // the other geese stood at this food get fed too, feed() ignores the ones that
                // dont want it
                // we can remove this if u dont wanna have this feature i just thought it would
                // make the game wayy
                // more easier cuz rn it is super hard to get em out
                for (int j = 0; j < geese.size; j++) {
                    if (geese.get(j).collidesWith(item)) {
                        geese.get(j).feed();
                    }
                }
                groundItems.removeIndex(i); // geese that were walking to this food lose their targer and look for
                                            // nearest food again
                forgetFoodForAll(geese);
            }
            return true;
        }
        return false;
    }

    // only active items count, not pickups lying on the map
    private boolean isFood(Item item) {
        return item.active && item.data.gooseAttractionRadius > 0.0f;
    }

    /**
     * Makes all geese forget their food
     */
    private void forgetFoodForAll(Array<Goose> geese) {
        for (int i = 0; i < geese.size; i++) {
            geese.get(i).forgetFood();
        }
    }

}
