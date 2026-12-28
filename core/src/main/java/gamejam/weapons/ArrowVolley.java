package gamejam.weapons;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import gamejam.audio.GameAudio;
import gamejam.enemy.Enemy;
import gamejam.util.SpriteTextures;

public final class ArrowVolley extends ProjectileWeapon {
    private static final float ATTACK_INTERVAL = 2f;
    private static final float ANGLE_BETWEEN_ARROWS = 12f;
    private static final float[] LIFETIMES = {1.5f, 2f, 2.25f, 2.5f, 3f};
    private static final int[] MAX_HITS = {1, 2, 2, 3, Projectile.UNLIMITED_HITS};
    private final TextureRegion arrow;

    public ArrowVolley(SpriteTextures sprites, GameAudio audio) {
        super(ATTACK_INTERVAL, 5, audio);
        arrow = WeaponType.ARROW.icon(sprites);
    }

    @Override
    protected void attack(double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies, int level) {
        int count = Math.min(level, LIFETIMES.length);
        float firstAngle = facing.angleDeg() - (count - 1) * ANGLE_BETWEEN_ARROWS / 2f;
        for (int i = 0; i < count; i++) {
            float angle = firstAngle + i * ANGLE_BETWEEN_ARROWS;
            launch(new ArrowProjectile(arrow, ownerX, ownerY, angle, LIFETIMES[count - 1], MAX_HITS[count - 1]), 0f);
        }
    }

    private static final class ArrowProjectile extends Projectile {
        private static final float SPEED = 480f;
        private static final float SIZE = 42f;
        private static final float HITBOX_HALF_SIZE = 5f;
        private final float angle;

        ArrowProjectile(TextureRegion arrow, double x, double y, float angle, float lifetime, int maxHits) {
            super(arrow, x, y, MathUtils.cosDeg(angle) * SPEED, MathUtils.sinDeg(angle) * SPEED,
                SIZE * arrow.getRegionWidth() / Math.max(arrow.getRegionWidth(), arrow.getRegionHeight()),
                SIZE * arrow.getRegionHeight() / Math.max(arrow.getRegionWidth(), arrow.getRegionHeight()),
                HITBOX_HALF_SIZE, lifetime, maxHits);
            this.angle = angle;
        }

        @Override
        protected float rotation(float age) {
            return angle;
        }
    }
}
