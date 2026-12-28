package gamejam.effects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import gamejam.util.SpriteTextures;

public final class EnemyDeath {
    private static final float SIZE = 48f;

    private final Animation<TextureRegion> animation;
    private final double x;
    private final double y;
    private float age;

    public EnemyDeath(Animation<TextureRegion> animation, double x, double y) {
        this.animation = animation;
        this.x = x;
        this.y = y;
    }

    public static Animation<TextureRegion> loadAnimation(SpriteTextures sprites) {
        return sprites.animation("enemyexplode-spritesheet.png", 4, 0.09f);
    }

    public boolean advance(float deltaTime) {
        age += deltaTime;
        return animation.isAnimationFinished(age);
    }

    public void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        batch.draw(animation.getKeyFrame(age), (float) (x - viewLeft) - SIZE / 2f,
            (float) (y - viewBottom) - SIZE / 2f, SIZE, SIZE);
    }
}
