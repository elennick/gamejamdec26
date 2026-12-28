package gamejam.terrain;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.util.SpriteTextures;

public final class Castle extends Terrain {
    public Castle(SpriteTextures sprites, World physics, double x, double y) {
        super(x, y);
        initialize(sprites, physics, 2f);
    }

    @Override
    protected String getSpriteFile() {
        return "castle.png";
    }
}
