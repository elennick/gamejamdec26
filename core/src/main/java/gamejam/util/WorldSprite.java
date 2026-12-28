package gamejam.util;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.Comparator;

public interface WorldSprite {
    Comparator<WorldSprite> BACK_TO_FRONT =
        (first, second) -> Double.compare(second.getFeetY(), first.getFeetY());

    double getFeetY();

    void draw(SpriteBatch batch, double viewLeft, double viewBottom);
}
