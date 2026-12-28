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
import gamejam.enemy.Devil;
import gamejam.enemy.Enemy;
import gamejam.enemy.Ent;
import gamejam.enemy.Spider;
import gamejam.terrain.FruitCart;
import gamejam.terrain.Tavern;
import gamejam.terrain.Terrain;
import gamejam.util.SpriteTextures;
import gamejam.util.WorldSprite;

final class World implements Disposable {
    private static final int TILE_SIZE = 48;
    private static final int STARTING_ENEMIES = 9;
    private static final float SPAWN_INSET = 32f;
    private static final float PHYSICS_STEP = 1f / 60f;
    private static final Color[] GRASS = {
        Color.valueOf("507b40"), Color.valueOf("557e45"), Color.valueOf("59834a"),
        Color.valueOf("4b753d"), Color.valueOf("61884e"), Color.valueOf("537841")
    };

    private final Texture whitePixel;
    private final SpriteTextures sprites;
    private final Array<Enemy> enemies = new Array<>(STARTING_ENEMIES);
    private final Array<Terrain> terrain = new Array<>();
    private final Array<WorldSprite> drawOrder = new Array<>();
    private final int terrainSeed;
    private final com.badlogic.gdx.physics.box2d.World physics;
    private float physicsTime;

    World(SpriteTextures sprites) {
        this.sprites = sprites;
        Box2D.init();
        physics = new com.badlogic.gdx.physics.box2d.World(new Vector2(), false);
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE);
        pixel.fill();
        whitePixel = new Texture(pixel);
        pixel.dispose();
        terrainSeed = MathUtils.random.nextInt();

        terrain.add(new FruitCart(sprites, physics, 0, 115));
        terrain.add(new FruitCart(sprites, physics, 180, -85));
        terrain.add(new FruitCart(sprites, physics, -235, 110));
        terrain.add(new Tavern(sprites, physics, 150, 95));
        terrain.add(new Tavern(sprites, physics, -145, -105));
        terrain.add(new Tavern(sprites, physics, 25, -230));
    }

    Player createPlayer() {
        return new Player(physics);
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

        spawnEnemy(Spider::new, leftColumn, top);
        spawnEnemy(Spider::new, rightColumn, bottom);
        spawnEnemy(Spider::new, left, centerY);

        spawnEnemy(Devil::new, centerX, top);
        spawnEnemy(Devil::new, leftColumn, bottom);
        spawnEnemy(Devil::new, right, centerY + halfHeight * 0.45f);

        spawnEnemy(Ent::new, rightColumn, top);
        spawnEnemy(Ent::new, centerX, bottom);
        spawnEnemy(Ent::new, right, centerY - halfHeight * 0.45f);
    }

    private void spawnEnemy(EnemyFactory factory, double x, double y) {
        // Move blocked starting positions away from the level origin.
        double distance = Math.sqrt(x * x + y * y);
        double dx = distance > 0 ? x / distance : 1;
        double dy = distance > 0 ? y / distance : 0;
        while (hitsTerrain(x, y)) {
            x += dx * Enemy.HITBOX_SIZE;
            y += dy * Enemy.HITBOX_SIZE;
        }
        enemies.add(factory.create(sprites, physics, x, y));
    }

    private boolean hitsTerrain(double x, double y) {
        for (Terrain obstacle : terrain) {
            if (obstacle.overlaps(x, y, Enemy.HITBOX_SIZE + 2f)) return true;
        }
        return false;
    }

    private interface EnemyFactory {
        Enemy create(SpriteTextures sprites, com.badlogic.gdx.physics.box2d.World physics, double x, double y);
    }

    void update(float deltaTime, Player player) {
        physicsTime += deltaTime;
        while (physicsTime >= PHYSICS_STEP) {
            player.applyMovement();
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
        drawScene(batch, player, left, bottom);
    }

    private void drawScene(SpriteBatch batch, Player player, double left, double bottom) {
        drawOrder.clear();
        drawOrder.addAll(terrain);
        drawOrder.addAll(enemies);
        drawOrder.add(player);
        drawOrder.sort(WorldSprite.BACK_TO_FRONT);
        for (WorldSprite sprite : drawOrder) {
            sprite.draw(batch, left, bottom);
        }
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
    }
}
