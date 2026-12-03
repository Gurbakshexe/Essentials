package exe.gurbaksh.config;

/**
 * Countdown settings of one teleport command (/spawn or /warp).
 *
 * @param delaySeconds   seconds the player waits, 0 teleports instantly
 * @param display        where the countdown message is shown
 * @param countdownSound played every second of the countdown, may be null
 * @param teleportSound  played after the teleport, may be null
 * @param cancelSound    played when the teleport is cancelled, may be null
 */
public record TeleportProfile(int delaySeconds, DisplayMode display,
                              SoundSpec countdownSound, SoundSpec teleportSound, SoundSpec cancelSound) {

    static TeleportProfile parse(ConfigReader reader, String section) {
        return new TeleportProfile(
                reader.integer(section + ".delay-seconds", 5, 0, 300),
                reader.displayMode(section + ".display", DisplayMode.CHAT),
                reader.sound(section + ".sounds.countdown", "block.note_block.hat"),
                reader.sound(section + ".sounds.teleport", "entity.enderman.teleport"),
                reader.sound(section + ".sounds.cancel", "block.note_block.bass"));
    }
}
