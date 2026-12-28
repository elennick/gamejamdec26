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
import gamejam.audio.GameAudio;
import gamejam.enemy.Enemy;
import gamejam.terrain.Terrain;
import gamejam.util.SpriteTextures;

public final class SlashingSword extends Weapon {
    private static final float ATTACK_INTERVAL = 2f;
    private static final int DAMAGE = 5;
    private static final float SLASH_DURATION = 0.5f;
    private static final int FRAME_COUNT = 4;
    private static final float DRAW_SIZE = 80f;
    private static final float REACH_OFFSET = 58f;
    private static final float HIT_HALF_LENGTH = 34f;
    private static final float HIT_HALF_WIDTH = 30f;
    private static final float SLASH_DELAY = 0.08f;
    private static final float EXTRA_REACH = 28f;
    private static final float SIZE_PER_LEVEL = 0.1f;

    private final Animation<TextureRegion> animation;
    private final Array<Slash> slashes = new Array<>();

    public SlashingSword(SpriteTextures sprites, GameAudio audio) {
        super(ATTACK_INTERVAL, DAMAGE, audio);
        animation = sprites.animation("slash-spritesheet.png", FRAME_COUNT, SLASH_DURATION / FRAME_COUNT);
    }

    @Override
    protected void advance(float deltaTime, double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies) {
        for (int i = slashes.size - 1; i >= 0; i--) {
            Slash slash = slashes.get(i);
            boolean waiting = slash.age < 0f;
            slash.age += deltaTime;
            if (waiting && slash.age >= 0f) play(GameAudio.Cue.SWORD_SWING);
            if (slash.age >= SLASH_DURATION) {
                slashes.removeIndex(i);
            } else if (slash.age >= 0f) {
                slash.position(ownerX, ownerY);
            }
        }
    }

    @Override
    protected void attack(double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies, int level) {
        play(GameAudio.Cue.SWORD_SWING);
        float scale = 1f + (level - 1) * SIZE_PER_LEVEL;
        int slashCount = (level + 1) / 2;
        for (int index = 0; index < slashCount; index++) {
            Slash slash = new Slash(facing, index, scale);
            slash.position(ownerX, ownerY);
            slashes.add(slash);
        }
    }

    @Override
    public void applyHits(Array<Enemy> enemies, Array<Terrain> terrain, Rectangle view) {
        for (Slash slash : slashes) {
            if (slash.age < 0f) continue;
            for (Enemy enemy : enemies) {
                if (!enemy.isDead() && !slash.hitEnemies.contains(enemy) && enemy.overlaps(slash.hitbox)) {
                    slash.hitEnemies.add(enemy);
                    hit(enemy);
                }
            }
        }
    }

    @Override
    public void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        for (Slash slash : slashes) {
            if (slash.age < 0f) continue;
            float halfSize = slash.size / 2f;
            batch.draw(animation.getKeyFrame(slash.age), (float) (slash.centerX - viewLeft) - halfSize,
                (float) (slash.centerY - viewBottom) - halfSize, halfSize, halfSize,
                slash.size, slash.size, slash.flipHorizontally ? -1f : 1f, 1f, slash.drawRotation);
        }
    }

    private static final class Slash {
        private final ObjectSet<Enemy> hitEnemies = new ObjectSet<>();
        private final Polygon hitbox = new Polygon(new float[] {
            -HIT_HALF_LENGTH, -HIT_HALF_WIDTH, HIT_HALF_LENGTH, -HIT_HALF_WIDTH,
            HIT_HALF_LENGTH, HIT_HALF_WIDTH, -HIT_HALF_LENGTH, HIT_HALF_WIDTH
        });
        private final double offsetX;
        private final double offsetY;
        private final float size;
        private final boolean flipHorizontally;
        private final float drawRotation;
        private double centerX;
        private double centerY;
        private float age;

        Slash(Vector2 facing, int index, float scale) {
            float reach = REACH_OFFSET + index * EXTRA_REACH;
            offsetX = facing.x * reach;
            offsetY = facing.y * reach;
            age = -index * SLASH_DELAY;
            size = DRAW_SIZE * scale;
            hitbox.setScale(scale, scale);
            float angle = facing.angleDeg();
            hitbox.setRotation(angle);
            flipHorizontally = facing.x >= 0f;
            drawRotation = flipHorizontally ? angle : angle - 180f;
        }

        void position(double ownerX, double ownerY) {
            centerX = ownerX + offsetX;
            centerY = ownerY + offsetY;
            hitbox.setPosition((float) centerX, (float) centerY);
        }
    }
}
