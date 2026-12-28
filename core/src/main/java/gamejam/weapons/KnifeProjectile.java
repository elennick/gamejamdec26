package gamejam.weapons;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import gamejam.enemy.Enemy;
import gamejam.physics.Collision;
import gamejam.terrain.Terrain;

final class KnifeProjectile {
    private static final float SIZE = 32f;
    private static final float SPEED = 420f;
    private static final float SPIN_DEGREES_PER_SECOND = 1125f;
    private static final float HITBOX_HALF_SIZE = 8f;

    private final TextureRegion blade;
    private final double velocityX;
    private final double velocityY;
    private double x;
    private double y;
    private double previousX;
    private double previousY;
    private float age;

    KnifeProjectile(TextureRegion blade, double x, double y, double directionX, double directionY) {
        this.blade = blade;
        this.x = previousX = x;
        this.y = previousY = y;
        velocityX = directionX * SPEED;
        velocityY = directionY * SPEED;
    }

    void update(float deltaTime) {
        previousX = x;
        previousY = y;
        x += velocityX * deltaTime;
        y += velocityY * deltaTime;
        age += deltaTime;
    }

    double hitTime(Enemy enemy) {
        double halfSize = enemy.hitboxSize() / 2f + HITBOX_HALF_SIZE;
        return Collision.boxHitTime(previousX, previousY, x, y, enemy.getX(), enemy.getY(), halfSize, halfSize);
    }

    double hitTime(Terrain terrain) {
        return terrain.hitTime(previousX, previousY, x, y, HITBOX_HALF_SIZE);
    }

    boolean visibleAt(Rectangle view, double time) {
        double centerX = previousX + (x - previousX) * time;
        double centerY = previousY + (y - previousY) * time;
        float halfSize = SIZE * 0.70710677f;
        return centerX + halfSize > view.x && centerX - halfSize < view.x + view.width
            && centerY + halfSize > view.y && centerY - halfSize < view.y + view.height;
    }

    void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        float halfSize = SIZE / 2f;
        batch.draw(blade, (float) (x - viewLeft) - halfSize, (float) (y - viewBottom) - halfSize,
            halfSize, halfSize, SIZE, SIZE, 1f, 1f, age * SPIN_DEGREES_PER_SECOND);
    }
}
