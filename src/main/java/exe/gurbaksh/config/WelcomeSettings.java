package exe.gurbaksh.config;

/**
 * The {@code welcome} section of config.yml.
 *
 * @param enabled        false switches the welcome message (and the replacing of the vanilla join message) off
 * @param replaceVanilla true removes the vanilla "player joined the game" message
 * @param audience       who sees the welcome message
 * @param display        where it is shown (Chat, ActionBar, Title or Subtitle)
 * @param delayTicks     ticks to wait after the join before showing it (0 = immediately)
 */
public record WelcomeSettings(boolean enabled, boolean replaceVanilla, Audience audience, DisplayMode display,
                              int delayTicks, int fadeInTicks, int stayTicks, int fadeOutTicks) {

    /** Who receives the welcome message. */
    public enum Audience {
        /** Every online player sees it, like a join message. */
        EVERYONE,
        /** Only the player who joined sees it. */
        PLAYER
    }

    static WelcomeSettings parse(ConfigReader reader) {
        return new WelcomeSettings(
                reader.bool("welcome.enabled", true),
                reader.bool("welcome.replace-vanilla-join-message", true),
                reader.enumValue("welcome.audience", Audience.class, Audience.EVERYONE),
                reader.displayMode("welcome.display", DisplayMode.CHAT),
                reader.integer("welcome.delay-ticks", 0, 0, 200),
                reader.integer("welcome.title.fade-in-ticks", 10, 0, 200),
                reader.integer("welcome.title.stay-ticks", 60, 1, 1200),
                reader.integer("welcome.title.fade-out-ticks", 20, 0, 200));
    }
}
