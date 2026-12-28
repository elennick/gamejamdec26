package gamejam.weapons;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

final class KnifeProjectile extends Projectile {
    private static final float SIZE = 32f;
    private static final float SPEED = 420f;
    private static final float SPIN_DEGREES_PER_SECOND = 1125f;
    private static final float HITBOX_HALF_SIZE = 8f;
    private static final float DRAW_RADIUS = SIZE * 0.70710677f;

    KnifeProjectile(TextureRegion blade, double x, double y, double directionX, double directionY) {
        super(blade, x, y, directionX * SPEED, directionY * SPEED,
            SIZE, SIZE, HITBOX_HALF_SIZE, Float.POSITIVE_INFINITY, 1);
    }

    @Override
    boolean canHit(Rectangle view, double time) {
        return visibleAt(view, time, DRAW_RADIUS);
    }

    @Override
    boolean shouldRemove(Rectangle view) {
        return !visibleAt(view, 1, DRAW_RADIUS);
    }

    @Override
    protected float rotation(float age) {
        return age * SPIN_DEGREES_PER_SECOND;
    }
}
