package gamejam.terrain;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;
import gamejam.physics.Collision;
import gamejam.util.SpriteTextures;
import gamejam.util.WorldSprite;

public abstract class Terrain implements WorldSprite {
    private static final float HITBOX_INSET = 6f;

    private Texture sprite;
    private final double x;
    private final double y;
    private float width;
    private float height;
    private float hitboxWidth;
    private float hitboxHeight;

    Terrain(double x, double y) {
        this.x = x;
        this.y = y;
    }

    protected abstract String getSpriteFile();

    protected final void initialize(SpriteTextures sprites, World physics, float scale) {
        sprite = sprites.get(getSpriteFile());
        width = sprite.getWidth() * scale;
        height = sprite.getHeight() * scale;
        hitboxWidth = (sprite.getWidth() - 2 * HITBOX_INSET) * scale;
        hitboxHeight = (sprite.getHeight() - 2 * HITBOX_INSET) * scale;
        Collision.createBox(physics, BodyDef.BodyType.StaticBody, x, y, hitboxWidth, hitboxHeight,
            Collision.TERRAIN, (short) (Collision.PLAYER | Collision.ENEMY));
    }

    public final boolean overlaps(double centerX, double centerY, float size) {
        return Math.abs(centerX - x) < (hitboxWidth + size) / 2f
            && Math.abs(centerY - y) < (hitboxHeight + size) / 2f;
    }

    public final double hitTime(double fromX, double fromY, double toX, double toY, float padding) {
        return Collision.boxHitTime(fromX, fromY, toX, toY, x, y,
            hitboxWidth / 2f + padding, hitboxHeight / 2f + padding);
    }

    @Override
    public double getFeetY() {
        return y - height / 2f;
    }

    @Override
    public void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        batch.draw(sprite, (float) (x - viewLeft) - width / 2f,
            (float) (getFeetY() - viewBottom), width, height);
    }
}
