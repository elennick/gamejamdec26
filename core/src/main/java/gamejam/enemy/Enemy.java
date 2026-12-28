package gamejam.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;

import gamejam.util.SpriteTextures;
import gamejam.util.WorldSprite;
import gamejam.physics.Collision;

import static gamejam.physics.Collision.PIXELS_PER_METER;

public abstract class Enemy implements WorldSprite {
    private static final float SIZE = 48f;
    public static final float HITBOX_SIZE = 36f;
    private static final float STOP_DISTANCE = 24f;

    private Texture sprite;
    private final Body body;
    private final float walkSpeed;

    protected Enemy(World physics, double x, double y, float walkSpeed) {
        this.walkSpeed = walkSpeed;

        body = Collision.createBox(physics, BodyDef.BodyType.DynamicBody, x, y,
            HITBOX_SIZE, HITBOX_SIZE, Collision.ENEMY, (short) (Collision.ENEMY | Collision.TERRAIN));
    }

    protected abstract String getSpriteFile();

    protected final void loadSprite(SpriteTextures sprites) {
        sprite = sprites.get(getSpriteFile());
    }

    public final void steer(float timeStep, double targetX, double targetY) {
        Vector2 position = body.getPosition();
        double dx = targetX / PIXELS_PER_METER - position.x;
        double dy = targetY / PIXELS_PER_METER - position.y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        double remaining = distance - STOP_DISTANCE / PIXELS_PER_METER;
        if (remaining <= 0) {
            body.setLinearVelocity(0f, 0f);
            return;
        }

        double speed = Math.min(walkSpeed / PIXELS_PER_METER, remaining / timeStep);
        body.setLinearVelocity((float) (dx / distance * speed), (float) (dy / distance * speed));
    }

    @Override
    public final double getFeetY() {
        return body.getPosition().y * (double) PIXELS_PER_METER - SIZE / 2f;
    }

    @Override
    public final void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        double x = body.getPosition().x * (double) PIXELS_PER_METER;
        batch.draw(sprite, (float) (x - viewLeft) - SIZE / 2f,
            (float) (getFeetY() - viewBottom), SIZE, SIZE);
    }
}
