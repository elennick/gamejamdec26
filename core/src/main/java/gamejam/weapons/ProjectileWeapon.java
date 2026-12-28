package gamejam.weapons;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import gamejam.audio.GameAudio;
import gamejam.enemy.Enemy;
import gamejam.terrain.Terrain;

abstract class ProjectileWeapon extends Weapon {
    private final Array<Projectile> projectiles = new Array<>();

    ProjectileWeapon(float attackInterval, int damage, GameAudio audio) {
        super(attackInterval, damage, audio);
    }

    protected final void launch(Projectile projectile, float elapsed) {
        projectile.update(elapsed);
        projectiles.add(projectile);
    }

    @Override
    protected void advance(float deltaTime, double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies) {
        for (Projectile projectile : projectiles) {
            projectile.update(deltaTime);
        }
    }

    @Override
    public final void applyHits(Array<Enemy> enemies, Array<Terrain> terrain, Rectangle view) {
        for (int i = 0; i < projectiles.size;) {
            Projectile projectile = projectiles.get(i);
            if (resolveImpacts(projectile, enemies, terrain, view) || projectile.shouldRemove(view)) {
                projectiles.removeIndex(i);
            } else {
                i++;
            }
        }
    }

    private boolean resolveImpacts(Projectile projectile, Array<Enemy> enemies, Array<Terrain> terrain, Rectangle view) {
        double terrainHit = Double.POSITIVE_INFINITY;
        for (Terrain obstacle : terrain) {
            terrainHit = Math.min(terrainHit, projectile.hitTime(obstacle));
        }
        while (true) {
            Enemy firstHit = null;
            double earliest = terrainHit;
            for (Enemy enemy : enemies) {
                if (enemy.isDead()) continue;
                double hitTime = projectile.hitTime(enemy);
                if (hitTime < earliest && projectile.canHit(view, hitTime)) {
                    firstHit = enemy;
                    earliest = hitTime;
                }
            }
            if (firstHit == null) return terrainHit <= 1;
            hit(firstHit);
            if (projectile.recordHit(firstHit)) return true;
        }
    }

    @Override
    public final void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        for (Projectile projectile : projectiles) {
            projectile.draw(batch, viewLeft, viewBottom);
        }
    }
}
