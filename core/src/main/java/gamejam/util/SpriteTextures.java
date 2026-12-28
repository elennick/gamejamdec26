package gamejam.util;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

/** Textures returned by this loader remain valid until it is disposed. */
public final class SpriteTextures implements Disposable {
    private final AssetManager assets = new AssetManager();

    public Texture get(String file) {
        if (assets.isLoaded(file, Texture.class)) {
            return assets.get(file, Texture.class);
        }
        assets.load(file, Texture.class);
        return assets.finishLoadingAsset(file);
    }

    public Animation<TextureRegion> animation(String file, int frameCount, float frameDuration) {
        Texture sheet = get(file);
        TextureRegion[] frames = TextureRegion.split(sheet, sheet.getWidth() / frameCount, sheet.getHeight())[0];
        return new Animation<>(frameDuration, frames);
    }

    @Override
    public void dispose() {
        assets.dispose();
    }
}
