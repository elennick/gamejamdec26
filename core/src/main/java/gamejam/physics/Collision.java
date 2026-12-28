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

    public static double boxHitTime(double fromX, double fromY, double toX, double toY,
                                    double centerX, double centerY, double halfWidth, double halfHeight) {
        double offsetX = fromX - centerX;
        double offsetY = fromY - centerY;
        double dx = toX - fromX;
        double dy = toY - fromY;
        if ((dx == 0 && Math.abs(offsetX) > halfWidth) || (dy == 0 && Math.abs(offsetY) > halfHeight)) {
            return Double.POSITIVE_INFINITY;
        }

        // Intersect the segment's entry and exit intervals on the two box axes.
        double entry = Math.max(0, Math.max(axisTime(-halfWidth, offsetX, dx), axisTime(-halfHeight, offsetY, dy)));
        double exit = Math.min(1, Math.min(axisTime(halfWidth, offsetX, dx), axisTime(halfHeight, offsetY, dy)));
        return entry <= exit ? entry : Double.POSITIVE_INFINITY;
    }

    private static double axisTime(double edge, double offset, double travel) {
        if (travel == 0) return edge < 0 ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
        return (edge - Math.signum(travel) * offset) / Math.abs(travel);
    }
}
