package gamejam.enemy;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.util.SpriteTextures;

public final class Ent extends Enemy {
    private static final int HEALTH = 10;
    public static final float WALK_SPEED = 25f;

    public Ent(SpriteTextures sprites, World physics, double x, double y) {
        super(physics, x, y, WALK_SPEED, HEALTH);
        loadSprite(sprites);
    }

    @Override
    protected String getSpriteFile() {
        return "tree.png";
    }
}
