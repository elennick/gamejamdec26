package gamejam;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;

abstract class Enemy {
    private static final float SIZE = 48f;
    private static final float HITBOX_SIZE = 36f;
    private static final float PIXELS_PER_METER = 32f;
    private static final float STOP_DISTANCE = 24f;

    private final Texture sprite;
    private final Body body;
    private final float walkSpeed;

    Enemy(Texture sprite, com.badlogic.gdx.physics.box2d.World physics, double x, double y, float walkSpeed) {
        this.sprite = sprite;
        this.walkSpeed = walkSpeed;

        BodyDef definition = new BodyDef();
        definition.type = BodyDef.BodyType.DynamicBody;
        definition.position.set((float) (x / PIXELS_PER_METER), (float) (y / PIXELS_PER_METER));
        definition.fixedRotation = true;
        body = physics.createBody(definition);

        PolygonShape box = new PolygonShape();
        float halfSize = HITBOX_SIZE / (2f * PIXELS_PER_METER);
        box.setAsBox(halfSize, halfSize);
        FixtureDef fixture = new FixtureDef();
        fixture.shape = box;
        fixture.density = 1f;
        fixture.friction = 0f;
        body.createFixture(fixture);
        box.dispose();
    }

    void steer(float timeStep, double targetX, double targetY) {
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

    double getFeetY() {
        return body.getPosition().y * (double) PIXELS_PER_METER - SIZE / 2f;
    }

    void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        double x = body.getPosition().x * (double) PIXELS_PER_METER;
        batch.draw(sprite, (float) (x - viewLeft) - SIZE / 2f,
            (float) (getFeetY() - viewBottom), SIZE, SIZE);
    }
}
