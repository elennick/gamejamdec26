package gamejam.weapons;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ObjectSet;
import gamejam.enemy.Enemy;
import gamejam.physics.Collision;
import gamejam.terrain.Terrain;

class Projectile {
    static final int UNLIMITED_HITS = -1;
    private final TextureRegion sprite;
    private final double velocityX;
    private final double velocityY;
    private final float width;
    private final float height;
    private final float hitboxHalfSize;
    private final float lifetime;
    private final ObjectSet<Enemy> hitEnemies;
    private int hitsRemaining;
    private double x;
    private double y;
    private double previousX;
    private double previousY;
    private float age;

    Projectile(TextureRegion sprite, double x, double y, double velocityX, double velocityY,
               float width, float height, float hitboxHalfSize, float lifetime, int maxHits) {
        this.sprite = sprite;
        this.x = previousX = x;
        this.y = previousY = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.width = width;
        this.height = height;
        this.hitboxHalfSize = hitboxHalfSize;
        this.lifetime = lifetime;
        hitsRemaining = maxHits;
        hitEnemies = maxHits == 1 ? null : new ObjectSet<>();
    }

    final void update(float deltaTime) {
        previousX = x;
        previousY = y;
        float step = Math.min(deltaTime, lifetime - age);
        x += velocityX * step;
        y += velocityY * step;
        age += step;
    }

    final double hitTime(Enemy enemy) {
        if (hitEnemies != null && hitEnemies.contains(enemy)) return Double.POSITIVE_INFINITY;
        double halfSize = enemy.hitboxSize() / 2f + hitboxHalfSize;
        return Collision.boxHitTime(previousX, previousY, x, y, enemy.getX(), enemy.getY(), halfSize, halfSize);
    }

    final boolean recordHit(Enemy enemy) {
        if (hitEnemies != null) hitEnemies.add(enemy);
        return hitsRemaining != UNLIMITED_HITS && --hitsRemaining == 0;
    }

    final double hitTime(Terrain terrain) {
        return terrain.hitTime(previousX, previousY, x, y, hitboxHalfSize);
    }

    boolean canHit(Rectangle view, double time) {
        return true;
    }

    boolean shouldRemove(Rectangle view) {
        return age >= lifetime;
    }

    protected final boolean visibleAt(Rectangle view, double time, float halfSize) {
        double centerX = previousX + (x - previousX) * time;
        double centerY = previousY + (y - previousY) * time;
        return centerX + halfSize > view.x && centerX - halfSize < view.x + view.width
            && centerY + halfSize > view.y && centerY - halfSize < view.y + view.height;
    }

    protected float rotation(float age) {
        return 0f;
    }

    final void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        float halfWidth = width / 2f;
        float halfHeight = height / 2f;
        batch.draw(sprite, (float) (x - viewLeft) - halfWidth, (float) (y - viewBottom) - halfHeight,
            halfWidth, halfHeight, width, height, 1f, 1f, rotation(age));
    }
}
