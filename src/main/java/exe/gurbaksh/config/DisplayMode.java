package exe.gurbaksh.config;

import java.util.Locale;

/**
 * Where a countdown message is shown to the player (chosen in config.yml).
 */
public enum DisplayMode {
    /** Config name: Chat. */
    CHAT,
    /** Config name: ActionBar. */
    ACTION_BAR,
    /** Config name: Title. */
    TITLE,
    /** Config name: Subtitle. */
    SUBTITLE;

    /**
     * Reads a config value such as {@code Chat}, {@code ActionBar}, {@code Title} or {@code Subtitle}
     * (also accepted: {@code ACTION_BAR} and {@code action-bar}).
     *
     * @return the mode, or null when the text is not a known mode
     */
    public static DisplayMode parse(String text) {
        if (text == null) {
            return null;
        }
        String normalized = text.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        if (normalized.equals("ACTIONBAR")) {
            return ACTION_BAR;
        }
        for (DisplayMode mode : values()) {
            if (mode.name().equals(normalized)) {
                return mode;
            }
        }
        return null;
    }
}
