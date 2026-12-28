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
    private static final int STARTING_ENEMIES = 9;
    private static final float SPAWN_INSET = 32f;
    private static final float PHYSICS_STEP = 1f / 60f;
    private static final Comparator<Enemy> BACK_TO_FRONT =
        (first, second) -> Double.compare(second.getFeetY(), first.getFeetY());
    private static final Color[] GRASS = {
        Color.valueOf("507b40"), Color.valueOf("557e45"), Color.valueOf("59834a"),
        Color.valueOf("4b753d"), Color.valueOf("61884e"), Color.valueOf("537841")
    };

    private final Texture whitePixel;
    private final Texture spiderSprite;
    private final Texture devilSprite;
    private final Texture entSprite;
    private final Array<Enemy> enemies = new Array<>(STARTING_ENEMIES);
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
        spiderSprite = loadSprite(Spider.SPRITE_FILE);
        devilSprite = loadSprite(Devil.SPRITE_FILE);
        entSprite = loadSprite(Ent.SPRITE_FILE);
        terrainSeed = MathUtils.random.nextInt();
    }

    private static Texture loadSprite(String file) {
        Texture sprite = new Texture(file);
        sprite.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return sprite;
    }

    void spawnStartingEnemies(double centerX, double centerY, float width, float height) {
        float halfWidth = Math.max(0f, width / 2f - SPAWN_INSET);
        float halfHeight = Math.max(0f, height / 2f - SPAWN_INSET);
        double left = centerX - halfWidth;
        double right = centerX + halfWidth;
        double top = centerY + halfHeight;
        double bottom = centerY - halfHeight;
        double leftColumn = centerX - halfWidth * 0.55f;
        double rightColumn = centerX + halfWidth * 0.55f;

        enemies.add(new Spider(spiderSprite, physics, leftColumn, top));
        enemies.add(new Spider(spiderSprite, physics, rightColumn, bottom));
        enemies.add(new Spider(spiderSprite, physics, left, centerY));

        enemies.add(new Devil(devilSprite, physics, centerX, top));
        enemies.add(new Devil(devilSprite, physics, leftColumn, bottom));
        enemies.add(new Devil(devilSprite, physics, right, centerY + halfHeight * 0.45f));

        enemies.add(new Ent(entSprite, physics, rightColumn, top));
        enemies.add(new Ent(entSprite, physics, centerX, bottom));
        enemies.add(new Ent(entSprite, physics, right, centerY - halfHeight * 0.45f));
    }

    void update(float deltaTime, Player player) {
        physicsTime += deltaTime;
        while (physicsTime >= PHYSICS_STEP) {
            for (Enemy enemy : enemies) {
                enemy.steer(PHYSICS_STEP, player.getX(), player.getY());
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
        enemies.sort(BACK_TO_FRONT);
        boolean playerDrawn = false;
        for (Enemy enemy : enemies) {
            if (!playerDrawn && enemy.getFeetY() < player.getFeetY()) {
                player.draw(batch, width / 2f, height / 2f);
                playerDrawn = true;
            }
            enemy.draw(batch, left, bottom);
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
        devilSprite.dispose();
        entSprite.dispose();
    }
}
