package gamejam.pickups;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public final class FirstAidPickup {
    public static final int HEAL_AMOUNT = 25;
    private static final float SIZE = 32f;
    private final double x;
    private final double y;

    public FirstAidPickup(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public boolean overlaps(double playerX, double playerY, float playerHitboxSize) {
        float reach = (playerHitboxSize + SIZE) / 2f;
        return Math.abs(playerX - x) <= reach && Math.abs(playerY - y) <= reach;
    }

    public void draw(SpriteBatch batch, Texture sprite, double viewLeft, double viewBottom) {
        batch.setColor(Color.WHITE);
        batch.draw(sprite, (float) (x - viewLeft) - SIZE / 2f, (float) (y - viewBottom) - SIZE / 2f,
            SIZE, SIZE);
    }
}
