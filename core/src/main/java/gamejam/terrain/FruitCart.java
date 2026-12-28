package gamejam.terrain;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.util.SpriteTextures;

public final class FruitCart extends Terrain {
    public FruitCart(SpriteTextures sprites, World physics, double x, double y) {
        super(x, y);
        initialize(sprites, physics);
    }

    @Override
    protected String getSpriteFile() {
        return "fruitcart.png";
    }
}
