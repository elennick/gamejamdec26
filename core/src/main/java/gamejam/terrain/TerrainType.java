package gamejam.terrain;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.util.SpriteTextures;

public enum TerrainType {
    FRUIT_CART(FruitCart::new),
    TAVERN(Tavern::new),
    CASTLE(Castle::new);

    private final Factory factory;

    TerrainType(Factory factory) {
        this.factory = factory;
    }

    public Terrain create(SpriteTextures sprites, World physics, double x, double y) {
        return factory.create(sprites, physics, x, y);
    }

    private interface Factory {
        Terrain create(SpriteTextures sprites, World physics, double x, double y);
    }
}
