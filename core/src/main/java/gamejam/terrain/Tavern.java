package gamejam.terrain;

import com.badlogic.gdx.physics.box2d.World;
import gamejam.util.SpriteTextures;

public final class Tavern extends Terrain {
    public Tavern(SpriteTextures sprites, World physics, double x, double y) {
        super(x, y);
        initialize(sprites, physics, 1.5f);
    }

    @Override
    protected String getSpriteFile() {
        return "tavern.png";
    }
}
