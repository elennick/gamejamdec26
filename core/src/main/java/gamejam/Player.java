package gamejam;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import gamejam.audio.GameAudio;
import gamejam.enemy.Enemy;
import gamejam.physics.Collision;
import gamejam.terrain.Terrain;
import gamejam.util.SpriteTextures;
import gamejam.util.WorldSprite;
import gamejam.weapons.Weapon;
import gamejam.weapons.WeaponType;

import static gamejam.physics.Collision.PIXELS_PER_METER;

final class Player implements Disposable, WorldSprite {
    private static final int SIZE = 64;
    static final int MAX_HEALTH = 100;
    private static final int FIRST_LEVEL_PICKUPS = 5;
    static final int MAX_LEVEL = 10;
    static final float HITBOX_SIZE = 44f;
    private static final float LEVEL_UP_NOTICE_SECONDS = 1.2f;
    private static final float LEVEL_UP_FLASH_INTERVAL = 0.12f;
    private static final float WALK_SPEED = 185f;

    private final Vector2 direction = new Vector2();
    private final Vector2 facing = new Vector2(1, 0);
    private final Array<EquippedWeapon> weapons = new Array<>();
    private final SpriteTextures sprites;
    private final GameAudio audio;
    private final Texture sprite;
    private final Body body;
    private boolean facingLeft;
    private int health = MAX_HEALTH;
    private int level = 1;
    private int experiencePickups;
    private int pickupsNeeded = FIRST_LEVEL_PICKUPS;
    private float levelUpNoticeTime;

    Player(World physics, SpriteTextures sprites, GameAudio audio) {
        this.audio = audio;
        this.sprites = sprites;
        body = Collision.createBox(physics, BodyDef.BodyType.DynamicBody, 0, 0,
            HITBOX_SIZE, HITBOX_SIZE, Collision.PLAYER, Collision.TERRAIN);
        sprite = new Texture("knight.png");
        sprite.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        Gdx.input.setCatchKey(Input.Keys.LEFT, true);
        Gdx.input.setCatchKey(Input.Keys.RIGHT, true);
        Gdx.input.setCatchKey(Input.Keys.UP, true);
        Gdx.input.setCatchKey(Input.Keys.DOWN, true);
    }

    void updateInput(float width, float height) {
        direction.setZero();
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) direction.x--;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) direction.x++;
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) direction.y++;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) direction.y--;

        // Holding the playfield also lets touch players steer relative to the knight.
        if (direction.isZero() && Gdx.input.isTouched()) {
            direction.set(Gdx.input.getX() - width / 2f, height / 2f - Gdx.input.getY());
            if (direction.len2() < 16 * 16) direction.setZero();
        }

        if (direction.x != 0) facingLeft = direction.x < 0;
        if (!direction.isZero()) facing.set(direction).nor();
        direction.nor().scl(WALK_SPEED / PIXELS_PER_METER);
    }

    void applyMovement() {
        body.setLinearVelocity(direction);
    }

    void equipWeapon(WeaponType type) {
        for (EquippedWeapon equipped : weapons) {
            if (equipped.type == type) return;
        }
        weapons.add(new EquippedWeapon(type, type.create(sprites, audio), type.icon(sprites)));
    }

    int equippedWeaponCount() {
        return weapons.size;
    }

    TextureRegion equippedWeaponIcon(int index) {
        return weapons.get(index).icon;
    }

    void updateWeapons(float deltaTime, Array<Enemy> enemies, Array<Terrain> terrain, Rectangle view) {
        for (EquippedWeapon equipped : weapons) {
            equipped.weapon.update(deltaTime, getX(), getY(), facing, enemies, getLevel());
            equipped.weapon.applyHits(enemies, terrain, view);
        }
    }

    void drawWeapons(SpriteBatch batch, double viewLeft, double viewBottom) {
        for (EquippedWeapon equipped : weapons) {
            equipped.weapon.draw(batch, viewLeft, viewBottom);
        }
    }

    void collectExperiencePickup() {
        if (level == MAX_LEVEL || ++experiencePickups < pickupsNeeded) return;

        level++;
        experiencePickups = 0;
        pickupsNeeded *= 2;
        levelUpNoticeTime = LEVEL_UP_NOTICE_SECONDS;
        audio.play(GameAudio.Cue.LEVEL_UP);
    }

    int getLevel() {
        return level;
    }

    float experienceProgress() {
        return level == MAX_LEVEL ? 1f : experiencePickups / (float) pickupsNeeded;
    }

    void advanceLevelUpNotice(float deltaTime) {
        levelUpNoticeTime = Math.max(0f, levelUpNoticeTime - deltaTime);
    }

    boolean hasLevelUpNotice() {
        return levelUpNoticeTime > 0f;
    }

    boolean levelUpNoticeIsWhite() {
        return (int) ((LEVEL_UP_NOTICE_SECONDS - levelUpNoticeTime) / LEVEL_UP_FLASH_INTERVAL) % 2 == 0;
    }

    boolean isDead() {
        return health == 0;
    }

    int getHealth() {
        return health;
    }

    void heal(int amount) {
        health = Math.min(MAX_HEALTH, health + amount);
    }

    void takeDamage(int damage) {
        if (damage <= 0 || health == 0) return;
        health = Math.max(0, health - damage);
        audio.play(GameAudio.Cue.PLAYER_DAMAGE);
    }

    double getX() {
        return body.getPosition().x * (double) PIXELS_PER_METER;
    }

    double getY() {
        return body.getPosition().y * (double) PIXELS_PER_METER;
    }

    @Override
    public double getFeetY() {
        return getY() - SIZE / 2f;
    }

    @Override
    public void draw(SpriteBatch batch, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        batch.draw(sprite, (float) (getX() - viewLeft) - SIZE / 2f,
            (float) (getFeetY() - viewBottom),
            SIZE, SIZE, 0, 0, sprite.getWidth(), sprite.getHeight(), facingLeft, false);
    }

    @Override
    public void dispose() {
        sprite.dispose();
    }

    private static final class EquippedWeapon {
        private final WeaponType type;
        private final Weapon weapon;
        private final TextureRegion icon;

        EquippedWeapon(WeaponType type, Weapon weapon, TextureRegion icon) {
            this.type = type;
            this.weapon = weapon;
            this.icon = icon;
        }
    }
}
