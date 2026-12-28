package gamejam.enemy;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.util.SpriteTextures;

public enum EnemyType {
    SPIDER(Spider.class, Spider.WALK_SPEED, Spider::new),
    DEVIL(Devil.class, Devil.WALK_SPEED, Devil::new),
    ENT(Ent.class, Ent.WALK_SPEED, Ent::new);

    public final float speed;
    private final Class<? extends Enemy> enemyClass;
    private final Factory factory;

    EnemyType(Class<? extends Enemy> enemyClass, float speed, Factory factory) {
        this.enemyClass = enemyClass;
        this.speed = speed;
        this.factory = factory;
    }

    public boolean matches(Enemy enemy) {
        return enemy.getClass() == enemyClass;
    }

    public Enemy create(SpriteTextures sprites, World physics, double x, double y) {
        return factory.create(sprites, physics, x, y);
    }

    private interface Factory {
        Enemy create(SpriteTextures sprites, World physics, double x, double y);
    }
}
