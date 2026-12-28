package gamejam;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;

final class Player implements Disposable {
    private static final int SIZE = 64;
    private static final float WALK_SPEED = 180f;

    private final Vector2 direction = new Vector2();
    private final Texture sprite;
    private double x;
    private double y;
    private boolean facingLeft;

    Player() {
        sprite = new Texture("knight.png");
        sprite.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        Gdx.input.setCatchKey(Input.Keys.LEFT, true);
        Gdx.input.setCatchKey(Input.Keys.RIGHT, true);
        Gdx.input.setCatchKey(Input.Keys.UP, true);
        Gdx.input.setCatchKey(Input.Keys.DOWN, true);
    }

    void update(float deltaTime, float width, float height) {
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
        direction.nor().scl(WALK_SPEED * Math.min(deltaTime, 0.05f));
        x += direction.x;
        y += direction.y;
    }

    double getX() {
        return x;
    }

    double getY() {
        return y;
    }

    double getFeetY() {
        return y - SIZE / 2f;
    }

    void draw(SpriteBatch batch, float centerX, float centerY) {
        batch.setColor(Color.WHITE);
        batch.draw(sprite, centerX - SIZE / 2f, centerY - SIZE / 2f,
            SIZE, SIZE, 0, 0, sprite.getWidth(), sprite.getHeight(), facingLeft, false);
    }

    @Override
    public void dispose() {
        sprite.dispose();
    }
}
