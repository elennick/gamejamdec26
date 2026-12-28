package gamejam.physics;

import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;

public final class Collision {
    public static final float PIXELS_PER_METER = 32f;
    public static final short PLAYER = 1;
    public static final short ENEMY = 2;
    public static final short TERRAIN = 4;

    private Collision() {}

    public static Body createBox(World physics, BodyDef.BodyType type, double x, double y,
                                 float width, float height, short category, short mask) {
        BodyDef definition = new BodyDef();
        definition.type = type;
        definition.position.set((float) (x / PIXELS_PER_METER), (float) (y / PIXELS_PER_METER));
        definition.fixedRotation = true;
        Body body = physics.createBody(definition);

        PolygonShape box = new PolygonShape();
        box.setAsBox(width / (2f * PIXELS_PER_METER), height / (2f * PIXELS_PER_METER));
        FixtureDef fixture = new FixtureDef();
        fixture.shape = box;
        fixture.density = 1f;
        fixture.friction = 0f;
        fixture.filter.categoryBits = category;
        fixture.filter.maskBits = mask;
        body.createFixture(fixture);
        box.dispose();
        return body;
    }
}
