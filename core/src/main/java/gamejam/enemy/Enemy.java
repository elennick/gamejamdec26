package gamejam.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;

import gamejam.util.SpriteTextures;
import gamejam.util.WorldSprite;
import gamejam.physics.Collision;
import gamejam.pickups.ExperiencePickup.Reward;

import static gamejam.physics.Collision.PIXELS_PER_METER;

public abstract class Enemy implements WorldSprite {
    static final float BASE_SIZE = 48f;
    static final float BASE_HITBOX_SIZE = 36f;
    private static final float STOP_DISTANCE = 24f;
    private static final float HIT_HALF_SIZE = BASE_HITBOX_SIZE / 2f;
    private static final float HIT_FLASH_DURATION = 0.2f;
    private static final float HIT_FLASH_INTERVAL = 0.02f;

    private final Polygon hitbox = new Polygon(new float[] {
        -HIT_HALF_SIZE, -HIT_HALF_SIZE,
        HIT_HALF_SIZE, -HIT_HALF_SIZE,
        HIT_HALF_SIZE, HIT_HALF_SIZE,
        -HIT_HALF_SIZE, HIT_HALF_SIZE
    });
    private final World physics;
    private Texture sprite;
    private final Body body;
    private final float drawSize;
    private final float hitboxSize;
    private final float walkSpeed;
    private final int contactDamage;
    private final Reward experienceDrop;
    private int health;
    private long nextContactDamageTick;
    private float hitFlashAge = HIT_FLASH_DURATION;

    protected Enemy(World physics, double x, double y, float walkSpeed, int health, int contactDamage, float scale, Reward experienceDrop) {
        drawSize = BASE_SIZE * scale;
        hitboxSize = BASE_HITBOX_SIZE * scale;
        hitbox.setScale(scale, scale);
        this.walkSpeed = walkSpeed;
        this.health = health;
        this.contactDamage = contactDamage;
        this.experienceDrop = experienceDrop;
        this.physics = physics;

        body = Collision.createBox(physics, BodyDef.BodyType.DynamicBody, x, y,
            hitboxSize, hitboxSize, Collision.ENEMY, (short) (Collision.ENEMY | Collision.TERRAIN));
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
        float stopDistance = STOP_DISTANCE + (hitboxSize - BASE_HITBOX_SIZE) / 2f;
        double remaining = distance - stopDistance / PIXELS_PER_METER;
        if (remaining <= 0) {
            body.setLinearVelocity(0f, 0f);
            return;
        }

        double speed = Math.min(walkSpeed / PIXELS_PER_METER, remaining / timeStep);
        body.setLinearVelocity((float) (dx / distance * speed), (float) (dy / distance * speed));
    }

    public final boolean overlaps(Polygon attack) {
        Vector2 position = body.getPosition();
        hitbox.setPosition(position.x * PIXELS_PER_METER, position.y * PIXELS_PER_METER);
        return Intersector.overlapConvexPolygons(attack, hitbox);
    }

    public final int contactDamageAt(double targetX, double targetY, float targetHitboxSize,
                                     long tick, int ticksPerSecond) {
        if (tick < nextContactDamageTick) return 0;
        float reach = (hitboxSize + targetHitboxSize) / 2f;
        if (Math.abs(getX() - targetX) > reach || Math.abs(getY() - targetY) > reach) return 0;

        nextContactDamageTick = tick + ticksPerSecond;
        return contactDamage;
    }

    public final void takeDamage(int damage) {
        health = Math.max(0, health - damage);
        hitFlashAge = damage > 0 && health > 0 ? 0f : HIT_FLASH_DURATION;
    }

    public final void updateHitFlash(float deltaTime) {
        hitFlashAge = Math.min(hitFlashAge + deltaTime, HIT_FLASH_DURATION);
    }

    public final boolean isHitFlashVisible() {
        return hitFlashAge < HIT_FLASH_DURATION && (int) (hitFlashAge / HIT_FLASH_INTERVAL) % 2 == 0;
    }

    public final boolean isDead() {
        return health == 0;
    }

    public float firstAidDropChance() {
        return 0f;
    }

    public final Reward experienceDrop() {
        return experienceDrop;
    }

    public final void destroy() {
        physics.destroyBody(body);
    }

    public final float hitboxSize() {
        return hitboxSize;
    }

    public final double getX() {
        return body.getPosition().x * (double) PIXELS_PER_METER;
    }

    public final double getY() {
        return body.getPosition().y * (double) PIXELS_PER_METER;
    }

    @Override
    public final double getFeetY() {
        return getY() - drawSize / 2f;
    }

    @Override
    public final void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        batch.draw(sprite, (float) (getX() - viewLeft) - drawSize / 2f,
            (float) (getFeetY() - viewBottom), drawSize, drawSize);
    }
}
