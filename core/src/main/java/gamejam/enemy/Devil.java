package gamejam.enemy;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.pickups.ExperiencePickup.Reward;
import gamejam.util.SpriteTextures;

public final class Devil extends Enemy {
    private static final int HEALTH = 5;
    private static final int CONTACT_DAMAGE = 3;
    public static final float WALK_SPEED = 70f;

    public Devil(SpriteTextures sprites, World physics, double x, double y) {
        super(physics, x, y, WALK_SPEED, HEALTH, CONTACT_DAMAGE, Reward.BLUE);
        loadSprite(sprites);
    }

    @Override
    protected String getSpriteFile() {
        return "devil.png";
    }
}
