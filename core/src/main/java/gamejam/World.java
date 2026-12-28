package gamejam;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import gamejam.effects.EnemyDeath;
import gamejam.effects.WhiteFlash;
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
    private static final float SPAWN_DISTANCE_MULTIPLIER = 3f;
    private static final int PHYSICS_HZ = 60;
    private static final float PHYSICS_STEP = 1f / PHYSICS_HZ;
    private static final int SPAWN_INTERVAL_STEPS = 5 * PHYSICS_HZ;
    private static final int SPIDER_SPAWN_INTERVAL_STEPS = SPAWN_INTERVAL_STEPS / 2;
    private static final int MAX_ENTS = 5;
    private static final float MIN_SPAWN_TRAVEL_SECONDS = 3.5f;
    private static final float MAX_SPAWN_TRAVEL_SECONDS = 4.5f;
    private static final Color[] GRASS = {
        Color.valueOf("507b40"), Color.valueOf("557e45"), Color.valueOf("59834a"),
        Color.valueOf("4b753d"), Color.valueOf("61884e"), Color.valueOf("537841")
    };

    private final Texture whitePixel;
    private final ShaderProgram hitFlashShader;
    private final SpriteTextures sprites;
    private final Array<Enemy> enemies = new Array<>(STARTING_ENEMIES);
    private final Array<EnemyDeath> deaths = new Array<>();
    private final Rectangle view = new Rectangle();
    private final Animation<TextureRegion> deathAnimation;
    private final Array<Terrain> terrain = new Array<>();
    private final Array<WorldSprite> drawOrder = new Array<>();
    private final int terrainSeed;
    private final com.badlogic.gdx.physics.box2d.World physics;
    private float physicsTime;
    private int stepsUntilSpawn = SPAWN_INTERVAL_STEPS;
    private int stepsUntilSpiderSpawn = SPIDER_SPAWN_INTERVAL_STEPS;

    World(SpriteTextures sprites) {
        this.sprites = sprites;
        hitFlashShader = WhiteFlash.createShader();
        deathAnimation = EnemyDeath.loadAnimation(sprites);
        Box2D.init();
        physics = new com.badlogic.gdx.physics.box2d.World(new Vector2(), false);
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE);
        pixel.fill();
        whitePixel = new Texture(pixel);
        pixel.dispose();
        terrainSeed = MathUtils.random.nextInt();

        terrain.add(new FruitCart(sprites, physics, 0, 180));
        terrain.add(new FruitCart(sprites, physics, 290, -140));
        terrain.add(new FruitCart(sprites, physics, -375, 175));
        terrain.add(new FruitCart(sprites, physics, 20, 540));
        terrain.add(new FruitCart(sprites, physics, -460, -290));
        terrain.add(new Tavern(sprites, physics, 240, 155));
        terrain.add(new Tavern(sprites, physics, -230, -170));
        terrain.add(new Tavern(sprites, physics, 40, -370));
        terrain.add(new Tavern(sprites, physics, -240, 420));
        terrain.add(new Tavern(sprites, physics, 490, 300));
    }

    Player createPlayer() {
        return new Player(physics, sprites);
    }

    void spawnStartingEnemies(double centerX, double centerY, float width, float height) {
        float halfWidth = Math.max(0f, width / 2f - SPAWN_INSET) * SPAWN_DISTANCE_MULTIPLIER;
        float halfHeight = Math.max(0f, height / 2f - SPAWN_INSET) * SPAWN_DISTANCE_MULTIPLIER;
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
        double distance = Math.sqrt(x * x + y * y);
        spawnEnemy(factory, x, y, distance > 0 ? x / distance : 1, distance > 0 ? y / distance : 0);
    }

    private void spawnEnemy(EnemyFactory factory, double x, double y, double dx, double dy) {
        // Move blocked positions farther out along their spawn direction.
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

    void update(float deltaTime, Player player, float width, float height) {
        physicsTime += deltaTime;
        while (physicsTime >= PHYSICS_STEP) {
            player.applyMovement();
            for (Enemy enemy : enemies) {
                enemy.updateHitFlash(PHYSICS_STEP);
                enemy.steer(PHYSICS_STEP, player.getX(), player.getY());
            }
            physics.step(PHYSICS_STEP, 8, 3);
            advanceDeaths();
            view.set((float) (player.getX() - width / 2f), (float) (player.getY() - height / 2f), width, height);
            player.updateWeapons(PHYSICS_STEP, enemies, terrain, view);
            removeDefeatedEnemies();
            advanceSpawns(player);
            physicsTime -= PHYSICS_STEP;
        }
    }

    private void advanceSpawns(Player player) {
        if (--stepsUntilSpiderSpawn == 0) {
            stepsUntilSpiderSpawn = SPIDER_SPAWN_INTERVAL_STEPS;
            spawnAwayFromPlayer(Spider::new, Spider.WALK_SPEED, player);
        }
        if (--stepsUntilSpawn == 0) {
            stepsUntilSpawn = SPAWN_INTERVAL_STEPS;
            spawnAwayFromPlayer(Devil::new, Devil.WALK_SPEED, player);
            if (countEnts() < MAX_ENTS) spawnAwayFromPlayer(Ent::new, Ent.WALK_SPEED, player);
        }
    }

    private int countEnts() {
        int count = 0;
        for (Enemy enemy : enemies) {
            if (enemy instanceof Ent) count++;
        }
        return count;
    }

    private void spawnAwayFromPlayer(EnemyFactory factory, float speed, Player player) {
        float angle = MathUtils.random(MathUtils.PI2);
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        float distance = SPAWN_DISTANCE_MULTIPLIER * speed
            * MathUtils.random(MIN_SPAWN_TRAVEL_SECONDS, MAX_SPAWN_TRAVEL_SECONDS);
        spawnEnemy(factory, player.getX() + dx * distance, player.getY() + dy * distance, dx, dy);
    }

    private void advanceDeaths() {
        for (int i = deaths.size - 1; i >= 0; i--) {
            if (deaths.get(i).advance(PHYSICS_STEP)) deaths.removeIndex(i);
        }
    }

    private void removeDefeatedEnemies() {
        for (int i = enemies.size - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            if (!enemy.isDead()) continue;
            deaths.add(new EnemyDeath(deathAnimation, enemy.getX(), enemy.getY()));
            enemy.destroy();
            enemies.removeIndex(i);
        }
    }

    void draw(SpriteBatch batch, Player player, float width, float height) {
        double left = player.getX() - width / 2f;
        double bottom = player.getY() - height / 2f;
        drawGround(batch, left, bottom, width, height);
        drawScene(batch, player, left, bottom);
        player.drawWeapons(batch, left, bottom);
        for (EnemyDeath death : deaths) {
            death.draw(batch, left, bottom);
        }
    }

    private void drawScene(SpriteBatch batch, Player player, double left, double bottom) {
        drawOrder.clear();
        drawOrder.addAll(terrain);
        drawOrder.addAll(enemies);
        drawOrder.add(player);
        drawOrder.sort(WorldSprite.BACK_TO_FRONT);
        ShaderProgram normalShader = batch.getShader();
        for (WorldSprite sprite : drawOrder) {
            boolean flash = sprite instanceof Enemy && ((Enemy) sprite).isHitFlashVisible();
            if (flash) batch.setShader(hitFlashShader);
            sprite.draw(batch, left, bottom);
            if (flash) batch.setShader(normalShader);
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
        hitFlashShader.dispose();
    }
}
