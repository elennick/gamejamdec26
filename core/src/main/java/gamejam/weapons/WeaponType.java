package gamejam.weapons;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import gamejam.audio.GameAudio;
import gamejam.util.SpriteTextures;

public enum WeaponType {
    SLASHING_SWORD("slash-spritesheet.png", 4, SlashingSword::new),
    SPIN_KNIFE("spinknife-spritesheet.png", 4, SpinKnife::new),
    ARROW("arrow.png", 1, ArrowVolley::new);

    private final String iconFile;
    private final int iconColumns;
    private final Factory factory;

    WeaponType(String iconFile, int iconColumns, Factory factory) {
        this.iconFile = iconFile;
        this.iconColumns = iconColumns;
        this.factory = factory;
    }

    public Weapon create(SpriteTextures sprites, GameAudio audio) {
        return factory.create(sprites, audio);
    }

    public TextureRegion icon(SpriteTextures sprites) {
        String file = this == ARROW && !Gdx.files.internal(iconFile).exists()
            ? "arrow-placeholder.png" : iconFile;
        Texture sheet = sprites.get(file);
        return new TextureRegion(sheet, 0, 0, sheet.getWidth() / iconColumns, sheet.getHeight());
    }

    private interface Factory {
        Weapon create(SpriteTextures sprites, GameAudio audio);
    }
}
