package gamejam;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

final class Hud implements Disposable {
    private static final float MARGIN = 12f;
    private static final float WEAPON_ICON_SIZE = 20f;
    private static final float ICON_GAP = 4f;
    private static final float METER_HEIGHT = 22f;
    private static final Color PANEL = new Color(0.07f, 0.09f, 0.07f, 0.87f);
    private static final Color EXPERIENCE_FILL = new Color(0.14f, 0.37f, 0.64f, 1f);
    private static final Color HEALTH_FILL = new Color(0.65f, 0.14f, 0.15f, 1f);

    private final Texture pixel;
    private final BitmapFont font = new BitmapFont();
    private final GlyphLayout timer = new GlyphLayout();
    private final GlyphLayout healthText = new GlyphLayout();
    private final GlyphLayout levelText = new GlyphLayout();
    private int shownLevel = -1;
    private long shownSeconds = -1;
    private int shownHealth = -1;

    Hud() {
        Pixmap source = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        source.setColor(Color.WHITE);
        source.fill();
        pixel = new Texture(source);
        source.dispose();
    }

    void draw(SpriteBatch batch, float width, float height, long elapsedSeconds, Player player) {
        int health = player.getHealth();
        int level = player.getLevel();
        if (elapsedSeconds != shownSeconds) {
            long seconds = elapsedSeconds % 60;
            timer.setText(font, (elapsedSeconds / 60) + (seconds < 10 ? ":0" : ":") + seconds);
            shownSeconds = elapsedSeconds;
        }
        if (health != shownHealth) {
            healthText.setText(font, health + " / " + Player.MAX_HEALTH);
            shownHealth = health;
        }

        if (level != shownLevel) {
            levelText.setText(font, "Level " + level);
            shownLevel = level;
        }

        float meterWidth = Math.min(156f, width * 0.44f);
        float topMeterBottom = height - MARGIN - METER_HEIGHT;
        drawMeter(batch, topMeterBottom, meterWidth, health / (float) Player.MAX_HEALTH,
            HEALTH_FILL, healthText);
        drawMeter(batch, topMeterBottom - METER_HEIGHT - 4f, meterWidth,
            player.experienceTowardNextLevel() / (float) Player.EXPERIENCE_PER_LEVEL,
            EXPERIENCE_FILL, levelText);

        float timerBottom = drawWeaponIcons(batch, width, height, player) - ICON_GAP - METER_HEIGHT;
        batch.setColor(PANEL);
        batch.draw(pixel, width - MARGIN - timer.width - 16f, timerBottom, timer.width + 16f, METER_HEIGHT);
        batch.setColor(Color.WHITE);
        font.draw(batch, timer, width - MARGIN - timer.width - 8f,
            timerBottom + (METER_HEIGHT + timer.height) / 2f);
    }

    private float drawWeaponIcons(SpriteBatch batch, float width, float height, Player player) {
        float size = WEAPON_ICON_SIZE;
        float stride = size + ICON_GAP;
        int count = player.equippedWeaponCount();
        int columns = Math.max(1, (int) ((width / 2f - MARGIN) / stride));
        for (int i = 0; i < count; i++) {
            float x = width - MARGIN - size - (i % columns) * stride;
            float y = height - MARGIN - size - (i / columns) * stride;
            batch.setColor(PANEL);
            batch.draw(pixel, x, y, size, size);
            batch.setColor(Color.WHITE);
            batch.draw(player.equippedWeaponIcon(i), x, y, size, size);
        }
        int rows = Math.max(1, (count + columns - 1) / columns);
        return height - MARGIN - rows * stride + ICON_GAP;
    }

    private void drawMeter(SpriteBatch batch, float bottom, float width, float progress, Color fill, GlyphLayout label) {
        batch.setColor(PANEL);
        batch.draw(pixel, MARGIN, bottom, width, METER_HEIGHT);
        if (progress > 0 && width > 4f) {
            batch.setColor(fill);
            batch.draw(pixel, MARGIN + 2f, bottom + 2f, (width - 4f) * progress, METER_HEIGHT - 4f);
        }
        if (label.width + 4f <= width) {
            batch.setColor(Color.WHITE);
            font.draw(batch, label, MARGIN + (width - label.width) / 2f,
                bottom + (METER_HEIGHT + label.height) / 2f);
        }
    }

    @Override
    public void dispose() {
        font.dispose();
        pixel.dispose();
    }
}
