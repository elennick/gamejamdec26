package gamejam;

import com.badlogic.gdx.graphics.Texture;

final class Spider extends Enemy {
    static final String SPRITE_FILE = "spider.png";
    private static final float WALK_SPEED = 120f;

    Spider(Texture sprite, com.badlogic.gdx.physics.box2d.World physics, double x, double y) {
        super(sprite, physics, x, y, WALK_SPEED);
    }
}
