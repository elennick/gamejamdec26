package gamejam;

import com.badlogic.gdx.graphics.Texture;

final class Ent extends Enemy {
    static final String SPRITE_FILE = "tree.png";
    private static final float WALK_SPEED = 25f;

    Ent(Texture sprite, com.badlogic.gdx.physics.box2d.World physics, double x, double y) {
        super(sprite, physics, x, y, WALK_SPEED);
    }
}
