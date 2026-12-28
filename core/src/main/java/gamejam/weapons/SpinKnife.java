package gamejam.weapons;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import gamejam.enemy.Enemy;
import gamejam.terrain.Terrain;
import gamejam.util.SpriteTextures;

public final class SpinKnife extends Weapon {
    private final Animation<TextureRegion> spin;
    private final Array<KnifeProjectile> projectiles = new Array<>();

    public SpinKnife(SpriteTextures sprites) {
        super(1f, 2);
        spin = sprites.animation("spinknife-spritesheet.png", 4, 0.08f);
    }

    @Override
    protected void advance(float deltaTime, double ownerX, double ownerY) {
        for (KnifeProjectile projectile : projectiles) {
            projectile.update(deltaTime);
        }
    }

    @Override
    protected void attack(double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies) {
        Enemy nearest = null;
        double nearestDistanceSquared = Double.POSITIVE_INFINITY;
        for (Enemy enemy : enemies) {
            double dx = enemy.getX() - ownerX;
            double dy = enemy.getY() - ownerY;
            double distanceSquared = dx * dx + dy * dy;
            if (distanceSquared < nearestDistanceSquared) {
                nearest = enemy;
                nearestDistanceSquared = distanceSquared;
            }
        }
        if (nearest == null) return;

        double dx = nearest.getX() - ownerX;
        double dy = nearest.getY() - ownerY;
        double distance = Math.sqrt(nearestDistanceSquared);
        projectiles.add(new KnifeProjectile(spin, ownerX, ownerY,
            distance > 0 ? dx / distance : facing.x, distance > 0 ? dy / distance : facing.y));
    }

    @Override
    public void applyHits(Array<Enemy> enemies, Array<Terrain> terrain, Rectangle view) {
        for (int i = projectiles.size - 1; i >= 0; i--) {
            KnifeProjectile projectile = projectiles.get(i);
            Enemy firstHit = null;
            double earliestHit = Double.POSITIVE_INFINITY;
            for (Terrain obstacle : terrain) {
                earliestHit = Math.min(earliestHit, projectile.hitTime(obstacle));
            }
            for (Enemy enemy : enemies) {
                if (enemy.isDead()) continue;
                double hitTime = projectile.hitTime(enemy);
                if (hitTime < earliestHit && projectile.visibleAt(view, hitTime)) {
                    firstHit = enemy;
                    earliestHit = hitTime;
                }
            }
            if (firstHit != null) hit(firstHit);
            if (earliestHit <= 1 || !projectile.visibleAt(view, 1)) projectiles.removeIndex(i);
        }
    }

    @Override
    public void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        for (KnifeProjectile projectile : projectiles) {
            projectile.draw(batch, viewLeft, viewBottom);
        }
    }
}
