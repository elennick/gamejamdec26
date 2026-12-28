package gamejam.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;

public final class GameAudio implements Disposable {
    public enum Cue {
        SWORD_SWING("sword_swing.wav", 0.35f),
        KNIFE_THROW("knife_throw.wav", 0.28f),
        PLAYER_DAMAGE("player_damage.wav", 0.4f),
        MONSTER_DAMAGE("monster_damage.wav", 0.3f),
        LEVEL_UP("levelup.wav", 0.4f);

        private final String file;
        private final float volume;

        Cue(String file, float volume) {
            this.file = file;
            this.volume = volume;
        }
    }

    private final Music music;
    private final ObjectMap<Cue, Sound> sounds = new ObjectMap<>();
    private boolean started;

    public GameAudio() {
        music = Gdx.audio.newMusic(Gdx.files.internal("audio/music/20 - The Journey.mp3"));
        music.setLooping(true);
        music.setVolume(0.35f);
        for (Cue cue : Cue.values()) {
            sounds.put(cue, Gdx.audio.newSound(Gdx.files.internal("audio/effects/" + cue.file)));
        }
    }

    public void start() {
        if (started) return;
        music.play();
        started = true;
    }

    public void stopMusic() {
        if (started) music.stop();
    }

    public void play(Cue cue) {
        if (started) sounds.get(cue).play(cue.volume);
    }

    @Override
    public void dispose() {
        music.dispose();
        for (Sound sound : sounds.values()) {
            sound.dispose();
        }
    }
}
