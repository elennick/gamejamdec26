package gamejam.pickups;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public final class ExperiencePickup {
    public enum Reward {
        GRAY("bac0c4"),
        BLUE("49aaff"),
        GREEN("a4ff43");

        private final Color color;

        Reward(String color) {
            this.color = Color.valueOf(color);
        }
    }

    private static final float SIZE = 9f;
    private static final float ATTRACT_DISTANCE = 25f;
    private static final float PULL_SPEED = 320f;
    private final Reward reward;
    private double x;
    private double y;
    private boolean attracted;

    public ExperiencePickup(Reward reward, double x, double y) {
        this.reward = reward;
        this.x = x;
        this.y = y;
    }

    public boolean pullToward(double playerX, double playerY, float playerHitboxSize, float deltaTime) {
        double dx = playerX - x;
        double dy = playerY - y;
        if (!attracted) {
            float halfHitbox = playerHitboxSize / 2f;
            double gapX = Math.max(0, Math.abs(dx) - halfHitbox);
            double gapY = Math.max(0, Math.abs(dy) - halfHitbox);
            if (gapX * gapX + gapY * gapY > ATTRACT_DISTANCE * ATTRACT_DISTANCE) return false;
            attracted = true;
        }

        double distance = Math.sqrt(dx * dx + dy * dy);
        float step = PULL_SPEED * deltaTime;
        if (distance <= step) return true;
        x += dx * step / distance;
        y += dy * step / distance;
        return false;
    }

    public void draw(SpriteBatch batch, Texture pixel, double viewLeft, double viewBottom) {
        batch.setColor(reward.color);
        batch.draw(pixel, (float) (x - viewLeft) - SIZE / 2f, (float) (y - viewBottom) - SIZE / 2f,
            SIZE, SIZE);
    }
}
