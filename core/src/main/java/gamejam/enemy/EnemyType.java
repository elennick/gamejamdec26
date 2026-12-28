package gamejam.enemy;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.util.SpriteTextures;

public enum EnemyType {
    SPIDER(Spider.class, Spider.WALK_SPEED, Spider.SCALE, Spider::new),
    DEVIL(Devil.class, Devil.WALK_SPEED, Devil.SCALE, Devil::new),
    ENT(Ent.class, Ent.WALK_SPEED, Ent.SCALE, Ent::new);

    public final float speed;
    public final float hitboxSize;
    public final float drawSize;
    private final Class<? extends Enemy> enemyClass;
    private final Factory factory;

    EnemyType(Class<? extends Enemy> enemyClass, float speed, float scale, Factory factory) {
        this.enemyClass = enemyClass;
        this.speed = speed;
        hitboxSize = Enemy.BASE_HITBOX_SIZE * scale;
        drawSize = Enemy.BASE_SIZE * scale;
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
