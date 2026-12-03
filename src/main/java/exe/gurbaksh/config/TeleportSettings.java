package exe.gurbaksh.config;

/**
 * The {@code teleport}, {@code spawn} and {@code warp} sections of config.yml.
 */
public record TeleportSettings(boolean cancelOnMove, boolean cancelOnDamage, boolean bypassDelay,
                               int titleFadeInTicks, int titleStayTicks, int titleFadeOutTicks,
                               TeleportProfile spawn, TeleportProfile warp) {

    static TeleportSettings parse(ConfigReader reader) {
        return new TeleportSettings(
                reader.bool("teleport.cancel-on-move", true),
                reader.bool("teleport.cancel-on-damage", true),
                reader.bool("teleport.bypass-delay", false),
                reader.integer("teleport.title.fade-in-ticks", 0, 0, 200),
                reader.integer("teleport.title.stay-ticks", 25, 1, 1200),
                reader.integer("teleport.title.fade-out-ticks", 5, 0, 200),
                TeleportProfile.parse(reader, "spawn"),
                TeleportProfile.parse(reader, "warp"));
    }
}
