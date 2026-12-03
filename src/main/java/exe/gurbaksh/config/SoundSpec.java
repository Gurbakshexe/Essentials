package exe.gurbaksh.config;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;

/**
 * A configured sound. Played through Adventure by namespaced key, which works on every
 * server version (the Bukkit Sound type changed between versions).
 */
public record SoundSpec(Key key, float volume, float pitch) {

    /** Plays the sound to the audience (a player) at their own location. */
    public void play(Audience audience) {
        audience.playSound(Sound.sound(key, Sound.Source.MASTER, volume, pitch));
    }
}
