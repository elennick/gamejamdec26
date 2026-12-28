package gamejam.enemy;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.pickups.ExperiencePickup.Reward;
import gamejam.util.SpriteTextures;

public final class Devil extends Enemy {
    static final float SCALE = 1.5f;
    private static final int HEALTH = 5;
    private static final int CONTACT_DAMAGE = 3;
    public static final float WALK_SPEED = 60f;

    public Devil(SpriteTextures sprites, World physics, double x, double y) {
        super(physics, x, y, WALK_SPEED, HEALTH, CONTACT_DAMAGE, SCALE, Reward.BLUE);
        loadSprite(sprites);
    }

    @Override
    protected String getSpriteFile() {
        return "devil.png";
    }

    @Override
    public float firstAidDropChance() {
        return 0.02f;
    }
}
