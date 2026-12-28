package gamejam;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import gamejam.enemy.Enemy;
import gamejam.physics.Collision;
import gamejam.terrain.Terrain;
import gamejam.util.SpriteTextures;
import gamejam.util.WorldSprite;
import gamejam.weapons.SlashingSword;
import gamejam.weapons.SpinKnife;
import gamejam.weapons.Weapon;

import static gamejam.physics.Collision.PIXELS_PER_METER;

final class Player implements Disposable, WorldSprite {
    private static final int SIZE = 64;
    private static final float HITBOX_SIZE = 44f;
    private static final float WALK_SPEED = 180f;

    private final Vector2 direction = new Vector2();
    private final Vector2 facing = new Vector2(1, 0);
    private final Weapon[] weapons;
    private final Texture sprite;
    private final Body body;
    private boolean facingLeft;

    Player(World physics, SpriteTextures sprites) {
        weapons = new Weapon[] {new SpinKnife(sprites), new SlashingSword(sprites)};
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
        if (!direction.isZero()) facing.set(direction).nor();
        direction.nor().scl(WALK_SPEED / PIXELS_PER_METER);
    }

    void applyMovement() {
        body.setLinearVelocity(direction);
    }

    void updateWeapons(float deltaTime, Array<Enemy> enemies, Array<Terrain> terrain, Rectangle view) {
        for (Weapon weapon : weapons) {
            weapon.update(deltaTime, getX(), getY(), facing, enemies);
            weapon.applyHits(enemies, terrain, view);
        }
    }

    void drawWeapons(SpriteBatch batch, double viewLeft, double viewBottom) {
        for (Weapon weapon : weapons) {
            weapon.draw(batch, viewLeft, viewBottom);
        }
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
