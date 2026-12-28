package gamejam;

import com.badlogic.gdx.graphics.Texture;

final class Devil extends Enemy {
    static final String SPRITE_FILE = "devil.png";
    private static final float WALK_SPEED = 70f;

    Devil(Texture sprite, com.badlogic.gdx.physics.box2d.World physics, double x, double y) {
        super(sprite, physics, x, y, WALK_SPEED);
    }
}
