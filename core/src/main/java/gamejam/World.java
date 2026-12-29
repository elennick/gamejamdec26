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
import gamejam.audio.GameAudio;
import gamejam.effects.EnemyDeath;
import gamejam.effects.PickupShine;
import gamejam.effects.WhiteFlash;
import gamejam.enemy.Enemy;
import gamejam.enemy.EnemyType;
import gamejam.level.Level;
import gamejam.pickups.ExperiencePickup;
import gamejam.pickups.FirstAidPickup;
import gamejam.pickups.WeaponPickup;
import gamejam.terrain.Terrain;
import gamejam.util.SpriteTextures;
import gamejam.util.WorldSprite;
import gamejam.weapons.WeaponType;

final class World implements Disposable {
    private static final int TILE_SIZE = 48;
    private static final float SPAWN_MARGIN = 32f;
    private static final int PHYSICS_HZ = 60;
    private static final float PHYSICS_STEP = 1f / PHYSICS_HZ;
    private static final float MIN_SPAWN_TRAVEL_SECONDS = 3.5f;
    private static final float MAX_SPAWN_TRAVEL_SECONDS = 4.5f;
    private static final double SPAWN_RATE_MULTIPLIER_PER_LEVEL = 1.20;
    private static final float SPIDER_WAVE_MULTIPLIER_PER_LEVEL = 1.5f;
    private static final float[] GROUND_SHADES = {0.96f, 1f, 1.05f, 0.91f, 1.12f, 0.97f};

    private final Level level;
    private final Color[] groundPalette = new Color[GROUND_SHADES.length];
    private final int[] spawnIntervals;
    private final int[] ticksUntilSpawn;

    private final Texture whitePixel;
    private final Texture firstAidSprite;
    private final ShaderProgram hitFlashShader;
    private final PickupShine pickupShine;
    private final SpriteTextures sprites;
    private final GameAudio audio;
    private final Array<Enemy> enemies = new Array<>();
    private final Array<WeaponPickup> weaponPickups = new Array<>();
    private final Array<FirstAidPickup> firstAidPickups = new Array<>();
    private final Array<ExperiencePickup> pickups = new Array<>();
    private final Array<EnemyDeath> deaths = new Array<>();
    private final Rectangle view = new Rectangle();
    private final Animation<TextureRegion> deathAnimation;
    private final Array<Terrain> terrain = new Array<>();
    private final Array<WorldSprite> drawOrder = new Array<>();
    private final int terrainSeed;
    private final com.badlogic.gdx.physics.box2d.World physics;
    private float physicsTime;
    private long elapsedLevelTicks;

    World(SpriteTextures sprites, Level level, GameAudio audio) {
        this.audio = audio;
        this.level = level;
        spawnIntervals = new int[level.enemySpawns().size];
        ticksUntilSpawn = new int[spawnIntervals.length];
        for (int i = 0; i < spawnIntervals.length; i++) {
            float seconds = level.enemySpawns().get(i).intervalSeconds;
            spawnIntervals[i] = seconds > 0 ? Math.max(1, Math.round(seconds * PHYSICS_HZ)) : 0;
            ticksUntilSpawn[i] = spawnIntervals[i];
        }
        Color groundColor = level.groundColor();
        for (int i = 0; i < groundPalette.length; i++) {
            float shade = GROUND_SHADES[i];
            groundPalette[i] = new Color(groundColor.r * shade, groundColor.g * shade, groundColor.b * shade, 1f);
        }

        this.sprites = sprites;
        firstAidSprite = sprites.get("first-aid.png");
        hitFlashShader = WhiteFlash.createShader();
        pickupShine = level.weaponPickups().size > 0 ? new PickupShine() : null;
        deathAnimation = EnemyDeath.loadAnimation(sprites);
        Box2D.init();
        physics = new com.badlogic.gdx.physics.box2d.World(new Vector2(), false);
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE);
        pixel.fill();
        whitePixel = new Texture(pixel);
        pixel.dispose();
        terrainSeed = MathUtils.random.nextInt();

        for (Level.TerrainPlacement placement : level.terrain()) {
            terrain.add(placement.type.create(sprites, physics, placement.x, placement.y));
        }
        for (Level.WeaponPlacement placement : level.weaponPickups()) {
            weaponPickups.add(new WeaponPickup(placement.type, sprites, placement.x, placement.y));
        }
    }

    Player createPlayer() {
        Player player = new Player(physics, sprites, audio);
        for (WeaponType type : level.startingWeapons()) {
            player.equipWeapon(type);
        }
        return player;
    }

    private void spawnEnemy(EnemyType type, double x, double y, double dx, double dy) {
        // Move blocked positions farther out along their spawn direction.
        while (hitsTerrain(x, y, type.hitboxSize)) {
            x += dx * type.hitboxSize;
            y += dy * type.hitboxSize;
        }
        enemies.add(type.create(sprites, physics, x, y));
    }

    private boolean hitsTerrain(double x, double y, float hitboxSize) {
        for (Terrain obstacle : terrain) {
            if (obstacle.overlaps(x, y, hitboxSize + 2f)) return true;
        }
        return false;
    }

    void update(float deltaTime, Player player, float width, float height) {
        physicsTime += deltaTime;
        while (physicsTime >= PHYSICS_STEP && !player.isDead()) {
            player.advanceLevelUpNotice(PHYSICS_STEP);
            player.applyMovement();
            for (Enemy enemy : enemies) {
                enemy.updateHitFlash(PHYSICS_STEP);
                enemy.steer(PHYSICS_STEP, player.getX(), player.getY());
            }
            physics.step(PHYSICS_STEP, 8, 3);
            advanceDeaths();
            collectWeapons(player);
            view.set((float) (player.getX() - width / 2f), (float) (player.getY() - height / 2f), width, height);
            player.updateWeapons(PHYSICS_STEP, enemies, terrain, view);
            removeDefeatedEnemies();
            collectExperience(player);
            collectFirstAid(player);
            applyContactDamage(player);
            elapsedLevelTicks++;
            if (!player.isDead()) advanceSpawns(player, width, height);
            physicsTime -= PHYSICS_STEP;
        }
    }

    long elapsedSeconds() {
        return elapsedLevelTicks / PHYSICS_HZ;
    }

    private void applyContactDamage(Player player) {
        if (player.getHealth() == 0) return;
        double playerX = player.getX();
        double playerY = player.getY();
        for (Enemy enemy : enemies) {
            int damage = enemy.contactDamageAt(playerX, playerY, Player.HITBOX_SIZE, elapsedLevelTicks, PHYSICS_HZ);
            if (damage > 0) player.takeDamage(damage);
        }
    }

    private void advanceSpawns(Player player, float width, float height) {
        for (int i = 0; i < spawnIntervals.length; i++) {
            if (spawnIntervals[i] == 0 || --ticksUntilSpawn[i] != 0) continue;
            int playerLevel = player.getLevel();
            double spawnRateMultiplier = Math.pow(SPAWN_RATE_MULTIPLIER_PER_LEVEL, playerLevel - 1);
            ticksUntilSpawn[i] = Math.max(1, (int) Math.round(spawnIntervals[i] / spawnRateMultiplier));
            Level.EnemySpawn spawn = level.enemySpawns().get(i);
            int count = spawn.waveSize;
            if (spawn.type == EnemyType.SPIDER) {
                for (int previousLevel = 1; previousLevel < playerLevel; previousLevel++) {
                    count = Math.round(count * SPIDER_WAVE_MULTIPLIER_PER_LEVEL);
                }
            }
            if (spawn.maxAlive != Integer.MAX_VALUE) {
                count = Math.min(count, spawn.maxAlive - countEnemies(spawn.type));
            }
            for (int enemyIndex = 0; enemyIndex < count; enemyIndex++) {
                spawnOffscreen(spawn.type, player, width, height);
            }
        }
    }

    private int countEnemies(EnemyType type) {
        int count = 0;
        for (Enemy enemy : enemies) {
            if (type.matches(enemy)) count++;
        }
        return count;
    }

    private void spawnOffscreen(EnemyType type, Player player, float width, float height) {
        float angle = MathUtils.random(MathUtils.PI2);
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        float padding = type.drawSize / 2f + SPAWN_MARGIN;
        double exitX = (width / 2f + padding) / Math.abs(dx);
        double exitY = (height / 2f + padding) / Math.abs(dy);
        float travelDistance = level.spawnDistanceMultiplier() * type.speed
            * MathUtils.random(MIN_SPAWN_TRAVEL_SECONDS, MAX_SPAWN_TRAVEL_SECONDS);
        double distance = Math.max(travelDistance, Math.min(exitX, exitY));
        spawnEnemy(type, player.getX() + dx * distance, player.getY() + dy * distance, dx, dy);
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
            double x = enemy.getX();
            double y = enemy.getY();
            deaths.add(new EnemyDeath(deathAnimation, x, y));
            pickups.add(new ExperiencePickup(enemy.experienceDrop(), x, y));
            float dropChance = enemy.firstAidDropChance();
            if (dropChance > 0 && MathUtils.random() < dropChance) {
                firstAidPickups.add(new FirstAidPickup(x, y));
            }
            enemy.destroy();
            enemies.removeIndex(i);
        }
    }

    private void collectWeapons(Player player) {
        for (int i = weaponPickups.size - 1; i >= 0; i--) {
            WeaponPickup pickup = weaponPickups.get(i);
            if (pickup.overlaps(player.getX(), player.getY(), Player.HITBOX_SIZE)) {
                player.equipWeapon(pickup.type());
                weaponPickups.removeIndex(i);
                audio.play(GameAudio.Cue.LEVEL_UP);
            }
        }
    }

    private void collectExperience(Player player) {
        double x = player.getX();
        double y = player.getY();
        for (int i = pickups.size - 1; i >= 0; i--) {
            ExperiencePickup pickup = pickups.get(i);
            if (pickup.pullToward(x, y, Player.HITBOX_SIZE, PHYSICS_STEP)) {
                player.collectExperiencePickup();
                pickups.removeIndex(i);
            }
        }
    }

    private void collectFirstAid(Player player) {
        double x = player.getX();
        double y = player.getY();
        for (int i = firstAidPickups.size - 1; i >= 0; i--) {
            if (firstAidPickups.get(i).overlaps(x, y, Player.HITBOX_SIZE)) {
                player.heal(FirstAidPickup.HEAL_AMOUNT);
                firstAidPickups.removeIndex(i);
            }
        }
    }

    void draw(SpriteBatch batch, Player player, float width, float height) {
        double left = player.getX() - width / 2f;
        double bottom = player.getY() - height / 2f;
        drawGround(batch, left, bottom, width, height);
        for (ExperiencePickup pickup : pickups) {
            pickup.draw(batch, whitePixel, left, bottom);
        }
        for (FirstAidPickup pickup : firstAidPickups) {
            pickup.draw(batch, firstAidSprite, left, bottom);
        }
        float elapsed = elapsedLevelTicks / (float) PHYSICS_HZ;
        for (WeaponPickup pickup : weaponPickups) {
            pickup.draw(batch, whitePixel, pickupShine, left, bottom, elapsed);
        }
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
                batch.setColor(groundPalette[(hash & Integer.MAX_VALUE) % groundPalette.length]);
                batch.draw(whitePixel, x, startY, TILE_SIZE, TILE_SIZE);
            }
        }
    }

    @Override
    public void dispose() {
        physics.dispose();
        whitePixel.dispose();
        hitFlashShader.dispose();
        if (pickupShine != null) pickupShine.dispose();
    }
}
