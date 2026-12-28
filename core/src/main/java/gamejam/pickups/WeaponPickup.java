package gamejam.pickups;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import gamejam.effects.PickupShine;
import gamejam.util.SpriteTextures;
import gamejam.weapons.WeaponType;

public final class WeaponPickup {
    private static final float GROUND_ICON_SIZE = 40f;
    private static final float SHINE_PERIOD = 2.4f;
    private static final float SHINE_DURATION = 0.55f;
    private static final float PULSE_PERIOD = 1.2f;
    private static final Color BACKGROUND = Color.valueOf("17252aca");

    private final WeaponType type;
    private final TextureRegion icon;
    private final double x;
    private final double y;

    public WeaponPickup(WeaponType type, SpriteTextures sprites, double x, double y) {
        this.type = type;
        this.icon = type.icon(sprites);
        this.x = x;
        this.y = y;
    }

    public WeaponType type() {
        return type;
    }

    public boolean overlaps(double playerX, double playerY, float playerHitboxSize) {
        float reach = (playerHitboxSize + GROUND_ICON_SIZE) / 2f;
        return Math.abs(playerX - x) <= reach && Math.abs(playerY - y) <= reach;
    }

    public void draw(SpriteBatch batch, Texture pixel, PickupShine shine,
                     double viewLeft, double viewBottom, float elapsed) {
        float centerX = (float) (x - viewLeft);
        float centerY = (float) (y - viewBottom);
        float halfSize = GROUND_ICON_SIZE / 2f;
        float iconX = centerX - halfSize;
        float iconY = centerY - halfSize;

        batch.setColor(BACKGROUND);
        batch.draw(pixel, iconX, iconY, GROUND_ICON_SIZE, GROUND_ICON_SIZE);
        drawPulse(batch, pixel, centerX, centerY, elapsed);
        batch.setColor(Color.WHITE);

        float phase = elapsed % SHINE_PERIOD;
        if (phase < SHINE_DURATION) {
            ShaderProgram previousShader = batch.getShader();
            shine.begin(batch, icon, phase / SHINE_DURATION);
            batch.draw(icon, iconX, iconY, GROUND_ICON_SIZE, GROUND_ICON_SIZE);
            batch.setShader(previousShader);
        } else {
            batch.draw(icon, iconX, iconY, GROUND_ICON_SIZE, GROUND_ICON_SIZE);
        }
    }

    private static void drawPulse(SpriteBatch batch, Texture pixel, float x, float y, float elapsed) {
        float progress = (elapsed % PULSE_PERIOD) / PULSE_PERIOD;
        float radius = GROUND_ICON_SIZE / 2f + 3f + 8f * progress;
        float length = 4f - 2f * progress;
        batch.setColor(1f, 1f, 1f, 0.85f * (1f - progress));
        batch.draw(pixel, x + radius, y - 0.5f, length, 1f);
        batch.draw(pixel, x - radius - length, y - 0.5f, length, 1f);
        batch.draw(pixel, x - 0.5f, y + radius, 1f, length);
        batch.draw(pixel, x - 0.5f, y - radius - length, 1f, length);
    }
}
