package gamejam.weapons;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import gamejam.audio.GameAudio;
import gamejam.enemy.Enemy;
import gamejam.terrain.Terrain;

public abstract class Weapon {
    private final float attackInterval;
    private final int damage;
    private final GameAudio audio;
    private float untilAttack;

    protected Weapon(float attackInterval, int damage, GameAudio audio) {
        this.audio = audio;
        this.damage = damage;
        this.attackInterval = attackInterval;
        untilAttack = attackInterval;
    }

    public final void update(float deltaTime, double ownerX, double ownerY, Vector2 facing,
                             Array<Enemy> enemies, int level) {
        advance(deltaTime, ownerX, ownerY, facing, enemies);
        untilAttack -= deltaTime;
        if (untilAttack <= 0f) {
            untilAttack += attackInterval(level);
            attack(ownerX, ownerY, facing, enemies, level);
        }
    }

    protected float attackInterval(int level) {
        return attackInterval;
    }

    protected abstract void advance(float deltaTime, double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies);

    protected abstract void attack(double ownerX, double ownerY, Vector2 facing, Array<Enemy> enemies, int level);

    protected final void hit(Enemy enemy) {
        enemy.takeDamage(damage);
        play(GameAudio.Cue.MONSTER_DAMAGE);
    }

    protected final void play(GameAudio.Cue cue) {
        audio.play(cue);
    }

    public abstract void applyHits(Array<Enemy> enemies, Array<Terrain> terrain, Rectangle view);

    public abstract void draw(SpriteBatch batch, double viewLeft, double viewBottom);
}
