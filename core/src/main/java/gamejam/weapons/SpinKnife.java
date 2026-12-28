package gamejam.weapons;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import gamejam.audio.GameAudio;
import gamejam.enemy.Enemy;
import gamejam.terrain.Terrain;
import gamejam.util.SpriteTextures;

public final class SpinKnife extends Weapon {
    private static final float BASE_ATTACK_INTERVAL = 1.5f;
    private static final float COOLDOWN_REDUCTION = 0.2f;
    private static final float SHOT_DELAY = 0.1f;

    private final TextureRegion blade;
    private final Array<KnifeProjectile> projectiles = new Array<>();
    private int shotsRemaining;
    private float timeUntilShot;

    public SpinKnife(SpriteTextures sprites, GameAudio audio) {
        super(BASE_ATTACK_INTERVAL, 2, audio);
        blade = WeaponType.SPIN_KNIFE.icon(sprites);
    }

    @Override
    protected float attackInterval(int level) {
        return BASE_ATTACK_INTERVAL - (level / 2) * COOLDOWN_REDUCTION;
    }

    @Override
    protected void advance(float deltaTime, double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies) {
        for (KnifeProjectile projectile : projectiles) {
            projectile.update(deltaTime);
        }
        if (shotsRemaining == 0) return;
        timeUntilShot -= deltaTime;
        // Advance new knives by the portion of this physics tick after their scheduled start.
        while (shotsRemaining > 0 && timeUntilShot <= 0f) {
            fire(ownerX, ownerY, facing, enemies, -timeUntilShot);
            shotsRemaining--;
            timeUntilShot += SHOT_DELAY;
        }
    }

    @Override
    protected void attack(double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies, int level) {
        if (enemies.size == 0) return;
        fire(ownerX, ownerY, facing, enemies, 0f);
        shotsRemaining = (level - 1) / 2;
        timeUntilShot = SHOT_DELAY;
    }

    private void fire(double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies, float elapsed) {
        Enemy nearest = null;
        double nearestDistanceSquared = Double.POSITIVE_INFINITY;
        for (Enemy enemy : enemies) {
            if (enemy.isDead()) continue;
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
        KnifeProjectile projectile = new KnifeProjectile(blade, ownerX, ownerY,
            distance > 0 ? dx / distance : facing.x, distance > 0 ? dy / distance : facing.y);
        projectile.update(elapsed);
        projectiles.add(projectile);
        play(GameAudio.Cue.KNIFE_THROW);
    }

    @Override
    public void applyHits(Array<Enemy> enemies, Array<Terrain> terrain, Rectangle view) {
        for (int i = 0; i < projectiles.size;) {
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
            if (earliestHit <= 1 || !projectile.visibleAt(view, 1)) {
                projectiles.removeIndex(i);
            } else {
                i++;
            }
        }
    }

    @Override
    public void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        for (KnifeProjectile projectile : projectiles) {
            projectile.draw(batch, viewLeft, viewBottom);
        }
    }
}
