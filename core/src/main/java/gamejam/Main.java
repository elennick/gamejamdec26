package gamejam;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import gamejam.audio.GameAudio;
import gamejam.level.JsonLevel;
import gamejam.level.Level;
import gamejam.util.SpriteTextures;

/** Coordinates the shared game lifecycle and frame rendering. */
public class Main extends ApplicationAdapter {
    private final ScreenViewport viewport = new ScreenViewport();
    private SpriteBatch batch;
    private Hud hud;
    private GameAudio audio;
    private SpriteTextures sprites;
    private Player player;
    private World world;
    private boolean started;

    @Override
    public void create() {
        Level level = JsonLevel.loadFirst(Gdx.files.internal("levels.json"));
        batch = new SpriteBatch();
        hud = new Hud();
        sprites = new SpriteTextures();
        audio = new GameAudio();
        world = new World(sprites, level, audio);
        player = world.createPlayer();
        if (Gdx.app.getType() == Application.ApplicationType.WebGL) {
            // Browser music must start in a user-input callback.
            Gdx.input.setInputProcessor(new InputAdapter() {
                @Override
                public boolean keyDown(int keycode) {
                    audio.start();
                    return false;
                }

                @Override
                public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                    audio.start();
                    return false;
                }
            });
        } else {
            audio.start();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        float width = viewport.getWorldWidth();
        float height = viewport.getWorldHeight();
        if (width <= 0 || height <= 0) return;
        if (!started) {
            world.spawnStartingEnemies(player.getX(), player.getY(), width, height);
            started = true;
        }

        float deltaTime = Gdx.graphics.getDeltaTime();
        player.updateInput(width, height);
        world.update(Math.min(deltaTime, 0.05f), player, width, height);

        ScreenUtils.clear(0, 0, 0, 1);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        world.draw(batch, player, width, height);
        hud.draw(batch, width, height, world.elapsedSeconds(), player);
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        hud.dispose();
        player.dispose();
        world.dispose();
        sprites.dispose();
        audio.dispose();
    }
}
