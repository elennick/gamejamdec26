package gamejam;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Disposable;
import gamejam.physics.Collision;
import gamejam.util.WorldSprite;

import static gamejam.physics.Collision.PIXELS_PER_METER;

final class Player implements Disposable, WorldSprite {
    private static final int SIZE = 64;
    private static final float HITBOX_SIZE = 44f;
    private static final float WALK_SPEED = 180f;

    private final Vector2 direction = new Vector2();
    private final Texture sprite;
    private final Body body;
    private boolean facingLeft;

    Player(World physics) {
        body = Collision.createBox(physics, BodyDef.BodyType.DynamicBody, 0, 0,
            HITBOX_SIZE, HITBOX_SIZE, Collision.PLAYER, Collision.TERRAIN);
        sprite = new Texture("knight.png");
        sprite.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        Gdx.input.setCatchKey(Input.Keys.LEFT, true);
        Gdx.input.setCatchKey(Input.Keys.RIGHT, true);
        Gdx.input.setCatchKey(Input.Keys.UP, true);
        Gdx.input.setCatchKey(Input.Keys.DOWN, true);
    }

    void updateInput(float width, float height) {
        direction.setZero();
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) direction.x--;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) direction.x++;
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) direction.y++;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) direction.y--;

        // Holding the playfield also lets touch players steer relative to the knight.
        if (direction.isZero() && Gdx.input.isTouched()) {
            direction.set(Gdx.input.getX() - width / 2f, height / 2f - Gdx.input.getY());
            if (direction.len2() < 16 * 16) direction.setZero();
        }

        if (direction.x != 0) facingLeft = direction.x < 0;
        direction.nor().scl(WALK_SPEED / PIXELS_PER_METER);
    }

    void applyMovement() {
        body.setLinearVelocity(direction);
    }

    double getX() {
        return body.getPosition().x * (double) PIXELS_PER_METER;
    }

    double getY() {
        return body.getPosition().y * (double) PIXELS_PER_METER;
    }

    @Override
    public double getFeetY() {
        return getY() - SIZE / 2f;
    }

    @Override
    public void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        batch.draw(sprite, (float) (getX() - viewLeft) - SIZE / 2f,
            (float) (getFeetY() - viewBottom),
            SIZE, SIZE, 0, 0, sprite.getWidth(), sprite.getHeight(), facingLeft, false);
    }

    @Override
    public void dispose() {
        sprite.dispose();
    }
}
