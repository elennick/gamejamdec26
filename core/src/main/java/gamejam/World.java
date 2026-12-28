package gamejam;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

import java.util.Comparator;

final class World implements Disposable {
    private static final int TILE_SIZE = 48;
    private static final int STARTING_SPIDERS = 10;
    private static final float SPAWN_INSET = 32f;
    private static final float PHYSICS_STEP = 1f / 60f;
    private static final Comparator<Spider> BACK_TO_FRONT =
        (first, second) -> Double.compare(second.getFeetY(), first.getFeetY());
    private static final Color[] GRASS = {
        Color.valueOf("507b40"), Color.valueOf("557e45"), Color.valueOf("59834a"),
        Color.valueOf("4b753d"), Color.valueOf("61884e"), Color.valueOf("537841")
    };

    private final Texture whitePixel;
    private final Texture spiderSprite;
    private final Array<Spider> spiders = new Array<>(STARTING_SPIDERS);
    private final int terrainSeed;
    private final com.badlogic.gdx.physics.box2d.World physics;
    private float physicsTime;

    World() {
        Box2D.init();
        physics = new com.badlogic.gdx.physics.box2d.World(new Vector2(), false);
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE);
        pixel.fill();
        whitePixel = new Texture(pixel);
        pixel.dispose();
        spiderSprite = new Texture("spider.png");
        spiderSprite.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        terrainSeed = MathUtils.random.nextInt();
    }

    void spawnStartingSpiders(double centerX, double centerY, float width, float height) {
        float halfWidth = Math.max(0f, width / 2f - SPAWN_INSET);
        float halfHeight = Math.max(0f, height / 2f - SPAWN_INSET);
        for (int i = 0; i < STARTING_SPIDERS / 2; i++) {
            float fraction = (i + 0.5f) / (STARTING_SPIDERS / 2);
            float x = MathUtils.lerp(-halfWidth, halfWidth, fraction);
            float y = MathUtils.lerp(-halfHeight, halfHeight, fraction);
            if (i % 2 == 0) {
                spiders.add(new Spider(spiderSprite, physics, centerX + x, centerY + halfHeight));
                spiders.add(new Spider(spiderSprite, physics, centerX - x, centerY - halfHeight));
            } else {
                spiders.add(new Spider(spiderSprite, physics, centerX + halfWidth, centerY + y));
                spiders.add(new Spider(spiderSprite, physics, centerX - halfWidth, centerY - y));
            }
        }
    }

    void update(float deltaTime, Player player) {
        physicsTime += deltaTime;
        while (physicsTime >= PHYSICS_STEP) {
            for (Spider spider : spiders) {
                spider.steer(PHYSICS_STEP, player.getX(), player.getY());
            }
            physics.step(PHYSICS_STEP, 8, 3);
            physicsTime -= PHYSICS_STEP;
        }
    }

    void draw(SpriteBatch batch, Player player, float width, float height) {
        double left = player.getX() - width / 2f;
        double bottom = player.getY() - height / 2f;
        drawGround(batch, left, bottom, width, height);
        drawActors(batch, player, left, bottom, width, height);
    }

    private void drawActors(SpriteBatch batch, Player player, double left, double bottom,
                            float width, float height) {
        spiders.sort(BACK_TO_FRONT);
        boolean playerDrawn = false;
        for (Spider spider : spiders) {
            if (!playerDrawn && spider.getFeetY() < player.getFeetY()) {
                player.draw(batch, width / 2f, height / 2f);
                playerDrawn = true;
            }
            spider.draw(batch, left, bottom);
        }
        if (!playerDrawn) player.draw(batch, width / 2f, height / 2f);
    }

    private void drawGround(SpriteBatch batch, double left, double bottom, float width, float height) {
        int firstColumn = (int) Math.floor(left / TILE_SIZE);
        int firstRow = (int) Math.floor(bottom / TILE_SIZE);
        float startX = (float) (firstColumn * (double) TILE_SIZE - left);
        float startY = (float) (firstRow * (double) TILE_SIZE - bottom);

        // Hash world coordinates so a tile keeps its color when revisited.
        for (int row = firstRow; startY < height; row++, startY += TILE_SIZE) {
            float x = startX;
            for (int column = firstColumn; x < width; column++, x += TILE_SIZE) {
                int hash = terrainSeed ^ (column * 73856093) ^ (row * 19349663);
                hash ^= hash >>> 16;
                hash *= 0x7feb352d;
                hash ^= hash >>> 15;
                batch.setColor(GRASS[(hash & Integer.MAX_VALUE) % GRASS.length]);
                batch.draw(whitePixel, x, startY, TILE_SIZE, TILE_SIZE);
            }
        }
    }

    @Override
    public void dispose() {
        physics.dispose();
        whitePixel.dispose();
        spiderSprite.dispose();
    }
}
