package gamejam.enemy;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.pickups.ExperiencePickup.Reward;
import gamejam.util.SpriteTextures;

public final class Ent extends Enemy {
    static final float SCALE = 2f;
    private static final int HEALTH = 10;
    private static final int CONTACT_DAMAGE = 10;
    public static final float WALK_SPEED = 30f;

    public Ent(SpriteTextures sprites, World physics, double x, double y) {
        super(physics, x, y, WALK_SPEED, HEALTH, CONTACT_DAMAGE, SCALE, Reward.GREEN);
        loadSprite(sprites);
    }

    @Override
    protected String getSpriteFile() {
        return "tree.png";
    }

    @Override
    public float firstAidDropChance() {
        return 0.05f;
    }
}
