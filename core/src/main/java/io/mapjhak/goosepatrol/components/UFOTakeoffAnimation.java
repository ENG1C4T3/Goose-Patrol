package io.mapjhak.goosepatrol.components;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

/**
 * Control the action of UFO takeoff by a sequence of position and motion.
 * 
 * Actor store the motion of UFO, including move position, rotation and scale.
 * UFOTakeoffAnimation
 */
public class UFOTakeoffAnimation {

    // the opsition repersents the object, in this case object is UFO
    private final Actor actor = new Actor();

    private boolean started = false;
    private boolean finished = false;

    /**
     * Starts the takeoff, which is the sequence of motion of the UFO
     * 
     * @param centre         the coordinate of initial centre in the game world.
     * @param transformToUFO change the texture of the central hall into UFO.
     */
    public void start(Vector2 centre, Runnable transformToUFO) {
        if (started) {
            return;
        }
        started = true;
        finished = false;

        actor.clearActions();
        actor.setPosition(centre.x, centre.y);
        actor.setRotation(0f);
        actor.setScale(1f);
        actor.setColor(1, 1, 1, 1);

        actor.addAction(Actions.sequence(
                Actions.moveBy(-2f, 0f, 0.1f),
                Actions.moveBy(4f, 0f, 0.1f),
                Actions.moveBy(-4f, 0f, 0.1f),
                Actions.moveBy(4f, 0f, 0.1f),
                Actions.moveBy(-4f, 0f, 0.1f),
                Actions.moveBy(2f, 0f, 0.1f),
                Actions.run(transformToUFO),

                Actions.parallel(
                        Actions.moveBy(0f, 24f, 1.5f, Interpolation.smooth),
                        Actions.scaleTo(1.05f, 1.05f, 1.5f, Interpolation.smooth)),
                Actions.rotateBy(90f, 1f, Interpolation.smooth),
                Actions.delay(0.4f),

                Actions.parallel(
                        Actions.moveBy(0f, 360f, 2f, Interpolation.pow2In),
                        Actions.scaleTo(0.3f, 0.3f, 2f, Interpolation.smooth),
                        Actions.sequence(Actions.delay(1.3f),
                                Actions.fadeOut(0.7f))),

                Actions.run(() -> {
                    finished = true;
                })

        ));
    }

    /**
     * Update the sequence of action while the animation is active
     * 
     * @param dt time since previous update
     */
    public void update(float dt) {
        if (started && !finished) {
            actor.act(dt);
        }
    }

    /**
     * Copies current animation state to the object.
     * 
     * @param sprite
     */
    public void applyTo(Sprite sprite) {
        if (!started) {
            return;
        }

        sprite.setCenter(actor.getX(), actor.getY());
        sprite.setRotation(actor.getRotation());
        sprite.setScale(actor.getScaleX(), actor.getScaleY());
        sprite.setAlpha(actor.getColor().a);

    }

    /**
     * return whether the takeoff has started.
     * 
     * @return
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * return whether the take of has finished
     * 
     * @return
     */
    public boolean isFinished() {
        return finished;
    }

}
