package gamejam.weapons;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectSet;
import gamejam.enemy.Enemy;
import gamejam.terrain.Terrain;
import gamejam.util.SpriteTextures;

public final class SlashingSword extends Weapon {
    private static final float ATTACK_INTERVAL = 2f;
    private static final int DAMAGE = 5;
    private static final float ATTACK_DURATION = 0.5f;
    private static final int FRAME_COUNT = 4;
    private static final float DRAW_SIZE = 80f;
    private static final float REACH_OFFSET = 58f;
    private static final float HIT_HALF_LENGTH = 34f;
    private static final float HIT_HALF_WIDTH = 30f;

    private final Animation<TextureRegion> slash;
    private final ObjectSet<Enemy> hitThisSwing = new ObjectSet<>();
    private final Vector2 direction = new Vector2(1, 0);
    private final Polygon hitbox = new Polygon(new float[] {
        -HIT_HALF_LENGTH, -HIT_HALF_WIDTH,
        HIT_HALF_LENGTH, -HIT_HALF_WIDTH,
        HIT_HALF_LENGTH, HIT_HALF_WIDTH,
        -HIT_HALF_LENGTH, HIT_HALF_WIDTH
    });
    private double centerX;
    private double centerY;

    private float attackTime = ATTACK_DURATION;

    public SlashingSword(SpriteTextures sprites) {
        super(ATTACK_INTERVAL, DAMAGE);
        slash = sprites.animation("slash-spritesheet.png", FRAME_COUNT, ATTACK_DURATION / FRAME_COUNT);
    }

    @Override
    protected void advance(float deltaTime, double ownerX, double ownerY) {
        attackTime += deltaTime;
        if (attackTime < ATTACK_DURATION) positionAttack(ownerX, ownerY);
    }

    @Override
    protected void attack(double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies) {
        attackTime = 0f;
        hitThisSwing.clear();
        direction.set(facing);
        hitbox.setRotation(direction.angleDeg());
        positionAttack(ownerX, ownerY);
    }

    private void positionAttack(double ownerX, double ownerY) {
        centerX = ownerX + direction.x * REACH_OFFSET;
        centerY = ownerY + direction.y * REACH_OFFSET;
        hitbox.setPosition((float) centerX, (float) centerY);
    }

    @Override
    public void applyHits(Array<Enemy> enemies, Array<Terrain> terrain, Rectangle view) {
        if (attackTime >= ATTACK_DURATION) return;
        for (Enemy enemy : enemies) {
            if (!enemy.isDead() && !hitThisSwing.contains(enemy) && enemy.overlaps(hitbox)) {
                hitThisSwing.add(enemy);
                hit(enemy);
            }
        }
    }

    @Override
    public void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        if (attackTime >= ATTACK_DURATION) return;
        float halfSize = DRAW_SIZE / 2f;
        boolean flipHorizontally = direction.x >= 0f;
        float rotation = flipHorizontally ? hitbox.getRotation() : hitbox.getRotation() - 180f;
        batch.setColor(Color.WHITE);
        batch.draw(slash.getKeyFrame(attackTime), (float) (centerX - viewLeft) - halfSize,
            (float) (centerY - viewBottom) - halfSize, halfSize, halfSize,
            DRAW_SIZE, DRAW_SIZE, flipHorizontally ? -1f : 1f, 1f, rotation);
    }
}
