package gamejam.level;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Array;
import gamejam.enemy.EnemyType;
import gamejam.terrain.TerrainType;
import gamejam.weapons.WeaponType;

public abstract class Level {
    public abstract float durationSeconds();

    public abstract Color groundColor();

    public abstract float spawnDistanceMultiplier();

    public abstract Array<EnemySpawn> enemySpawns();

    public abstract Array<TerrainPlacement> terrain();

    public abstract Array<WeaponType> startingWeapons();

    public abstract Array<WeaponPlacement> weaponPickups();

    public static final class WeaponPlacement {
        public final WeaponType type;
        public final float x;
        public final float y;

        WeaponPlacement(WeaponType type, float x, float y) {
            this.type = type;
            this.x = x;
            this.y = y;
        }
    }

    public static final class EnemySpawn {
        public final EnemyType type;
        public final float intervalSeconds;
        public final int maxAlive;
        public final int waveSize;

        EnemySpawn(EnemyType type, float intervalSeconds, int maxAlive, int waveSize) {
            this.type = type;
            this.intervalSeconds = intervalSeconds;
            this.maxAlive = maxAlive;
            this.waveSize = waveSize;
        }
    }

    public static final class TerrainPlacement {
        public final TerrainType type;
        public final float x;
        public final float y;

        TerrainPlacement(TerrainType type, float x, float y) {
            this.type = type;
            this.x = x;
            this.y = y;
        }
    }
}
