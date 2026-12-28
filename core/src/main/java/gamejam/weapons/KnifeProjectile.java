package gamejam.weapons;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import gamejam.enemy.Enemy;
import gamejam.physics.Collision;
import gamejam.terrain.Terrain;

final class KnifeProjectile {
    private static final float SIZE = 32f;
    private static final float SPEED = 420f;
    private static final float HITBOX_HALF_SIZE = 8f;

    private final Animation<TextureRegion> spin;
    private final double velocityX;
    private final double velocityY;
    private double x;
    private double y;
    private double previousX;
    private double previousY;
    private float age;

    KnifeProjectile(Animation<TextureRegion> spin, double x, double y, double directionX, double directionY) {
        this.spin = spin;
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
        double halfSize = Enemy.HITBOX_SIZE / 2f + HITBOX_HALF_SIZE;
        return Collision.boxHitTime(previousX, previousY, x, y, enemy.getX(), enemy.getY(), halfSize, halfSize);
    }

    double hitTime(Terrain terrain) {
        return terrain.hitTime(previousX, previousY, x, y, HITBOX_HALF_SIZE);
    }

    boolean visibleAt(Rectangle view, double time) {
        double centerX = previousX + (x - previousX) * time;
        double centerY = previousY + (y - previousY) * time;
        float halfSize = SIZE / 2f;
        return centerX + halfSize > view.x && centerX - halfSize < view.x + view.width
            && centerY + halfSize > view.y && centerY - halfSize < view.y + view.height;
    }

    void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        batch.draw(spin.getKeyFrame(age, true), (float) (x - viewLeft) - SIZE / 2f,
            (float) (y - viewBottom) - SIZE / 2f, SIZE, SIZE);
    }
}
