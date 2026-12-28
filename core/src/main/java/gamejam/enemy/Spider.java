package gamejam.enemy;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.pickups.ExperiencePickup.Reward;
import gamejam.util.SpriteTextures;

public final class Spider extends Enemy {
    private static final int HEALTH = 1;
    private static final int CONTACT_DAMAGE = 1;
    public static final float WALK_SPEED = 120f;

    public Spider(SpriteTextures sprites, World physics, double x, double y) {
        super(physics, x, y, WALK_SPEED, HEALTH, CONTACT_DAMAGE, Reward.GRAY);
        loadSprite(sprites);
    }

    @Override
    protected String getSpriteFile() {
        return "spider.png";
    }
}
