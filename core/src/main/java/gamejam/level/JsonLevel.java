package gamejam.level;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import gamejam.enemy.EnemyType;
import gamejam.terrain.TerrainType;
import gamejam.weapons.WeaponType;

import java.util.Locale;

public final class JsonLevel extends Level {
    private final float durationSeconds;
    private final Color groundColor;
    private final float spawnDistanceMultiplier;
    private final Array<EnemySpawn> enemySpawns = new Array<>();
    private final Array<TerrainPlacement> terrain = new Array<>();

    private final Array<WeaponType> startingWeapons = new Array<>();
    private final Array<WeaponPlacement> weaponPickups = new Array<>();

    private JsonLevel(JsonValue config) {
        durationSeconds = config.getFloat("durationSeconds");
        groundColor = Color.valueOf(config.getString("groundColor"));
        spawnDistanceMultiplier = config.getFloat("spawnDistanceMultiplier", 1f);
        if (!(durationSeconds > 0) || !(spawnDistanceMultiplier > 0)) {
            throw new IllegalArgumentException("Level duration and spawn distance multiplier must be positive.");
        }

        for (JsonValue entry : config.require("enemies")) {
            EnemyType type = EnemyType.valueOf(entry.getString("type").toUpperCase(Locale.ROOT));
            float interval = entry.getFloat("spawnIntervalSeconds", 0f);
            int maxAlive = entry.getInt("maxAlive", Integer.MAX_VALUE);
            if (!(interval >= 0) || maxAlive < 1) {
                throw new IllegalArgumentException("Invalid spawn interval or live cap for " + type);
            }
            for (EnemySpawn spawn : enemySpawns) {
                if (spawn.type == type) throw new IllegalArgumentException("Duplicate enemy type " + type);
            }

            Array<Vector2> initialPositions = new Array<>();
            JsonValue positions = entry.get("initialPositions");
            if (positions != null) {
                for (JsonValue position : positions) {
                    initialPositions.add(new Vector2(position.getFloat(0), position.getFloat(1)));
                }
            }
            enemySpawns.add(new EnemySpawn(type, interval, maxAlive, initialPositions));
        }

        for (JsonValue entry : config.require("terrain")) {
            TerrainType type = TerrainType.valueOf(entry.getString("type").toUpperCase(Locale.ROOT));
            terrain.add(new TerrainPlacement(type, entry.getFloat("x"), entry.getFloat("y")));
        }

        JsonValue starting = config.get("startingWeapons");
        if (starting != null) {
            for (JsonValue entry : starting) {
                startingWeapons.add(WeaponType.valueOf(entry.asString().toUpperCase(Locale.ROOT)));
            }
        }
        JsonValue pickups = config.get("weaponPickups");
        if (pickups != null) {
            for (JsonValue entry : pickups) {
                WeaponType type = WeaponType.valueOf(entry.getString("type").toUpperCase(Locale.ROOT));
                weaponPickups.add(new WeaponPlacement(type, entry.getFloat("x"), entry.getFloat("y")));
            }
        }
    }

    public static Level loadFirst(FileHandle file) {
        try {
            JsonValue levels = new JsonReader().parse(file).require("levels");
            if (!levels.isArray() || levels.size == 0) {
                throw new IllegalArgumentException("Expected at least one entry in the levels array.");
            }
            return new JsonLevel(levels.get(0));
        } catch (RuntimeException exception) {
            throw new GdxRuntimeException("Could not load the first level in " + file.path(), exception);
        }
    }

    @Override
    public float durationSeconds() {
        return durationSeconds;
    }

    @Override
    public Color groundColor() {
        return groundColor;
    }

    @Override
    public float spawnDistanceMultiplier() {
        return spawnDistanceMultiplier;
    }

    @Override
    public Array<EnemySpawn> enemySpawns() {
        return enemySpawns;
    }

    @Override
    public Array<TerrainPlacement> terrain() {
        return terrain;
    }

    @Override
    public Array<WeaponType> startingWeapons() {
        return startingWeapons;
    }

    @Override
    public Array<WeaponPlacement> weaponPickups() {
        return weaponPickups;
    }
}
