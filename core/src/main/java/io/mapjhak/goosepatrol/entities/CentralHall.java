package io.mapjhak.goosepatrol.entities;

import io.mapjhak.goosepatrol.components.UFOTakeoffAnimation;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;

/**
 * Represents Central Hall by a circular hitbox and the texture of roof.
 * CentralHall
 */
public class CentralHall extends Entity implements Disposable {

    private static final float HITBOX_RADIUS = 120f;
    // Roof extends beyond the hitbox.
    private static final float ROOF_SIZE = 275f;

    private final Texture roofTexture;
    private Texture ufoTexture;

    private final UFOTakeoffAnimation takeoffAnimation = new UFOTakeoffAnimation();

    public CentralHall(Vector2 centre) {
        this(
                new Texture(Gdx.files.internal("FakeCentralHall.png")),
                centre);
    }

    private CentralHall(Texture texture, Vector2 centre) {
        super(texture, centre.cpy(), 0f, HITBOX_RADIUS);
        roofTexture = texture;

        getSprite().setSize(ROOF_SIZE, ROOF_SIZE);
        getSprite().setOriginCenter();
        setCentre(centre.cpy());
    }

    /**
     * Start the takeoff animation.
     */
    public void playTheEnding() {
        if (takeoffAnimation.isStarted()) {
            return;
        }

        if (ufoTexture == null) {
            ufoTexture = new Texture(Gdx.files.internal("UFOCentralHall.png"));
        }

        getSprite().setOriginCenter();
        takeoffAnimation.start(
                getCentre(),
                () -> getSprite().setRegion(ufoTexture));
    }

    @Override
    public void tick(float dt) {
        takeoffAnimation.update(dt);
        takeoffAnimation.applyTo(getSprite());
    }

    public boolean isEndingStarted() {
        return takeoffAnimation.isStarted();
    }

    public boolean isEndingFinished() {
        return takeoffAnimation.isFinished();
    }

    @Override
    public void dispose() {
        roofTexture.dispose();

        if (ufoTexture != null) {
            ufoTexture.dispose();
            ufoTexture = null;
        }
    }
}
