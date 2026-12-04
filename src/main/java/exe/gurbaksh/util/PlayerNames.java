package exe.gurbaksh.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Locale;

/**
 * Player name handling that works for Java players and for Bedrock players joining through
 * Geyser/Floodgate, whose names start with a prefix (by default ".", e.g. ".Steve").
 *
 * <p>Bedrock players can be typed with or without the prefix: "/msg Steve" finds ".Steve" when no
 * Java player called "Steve" is online. Tab completion matches the name with the prefix removed.</p>
 */
public final class PlayerNames {

    private static volatile String bedrockPrefix = ".";

    private PlayerNames() {
    }

    /**
     * Uses Floodgate's own username prefix when Floodgate is installed (its API is read by reflection,
     * so there is no compile-time dependency), otherwise Floodgate's default ".".
     */
    public static void detectBedrockPrefix() {
        String prefix = ".";
        try {
            Class<?> api = Class.forName("org.geysermc.floodgate.api.FloodgateApi");
            Object instance = api.getMethod("getInstance").invoke(null);
            Object value = api.getMethod("getPlayerPrefix").invoke(instance);
            if (value instanceof String configured) {
                prefix = configured;
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // Floodgate not installed or not ready: keep the default
        }
        bedrockPrefix = prefix;
    }

    public static String bedrockPrefix() {
        return bedrockPrefix;
    }

    /** True if the name carries the Bedrock prefix. */
    public static boolean isBedrockName(String name) {
        String prefix = bedrockPrefix;
        return !prefix.isEmpty() && name != null && name.startsWith(prefix);
    }

    /** The name with the Bedrock prefix added, or null if it already has it or no prefix is set. */
    public static String withBedrockPrefix(String name) {
        String prefix = bedrockPrefix;
        if (prefix.isEmpty() || name == null || name.isEmpty() || name.startsWith(prefix)) {
            return null;
        }
        return prefix + name;
    }

    /** Online player by exact name (case-insensitive), trying the Bedrock prefix as a fallback. */
    public static Player findOnline(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        Player player = Bukkit.getPlayerExact(name);
        if (player == null) {
            String bedrock = withBedrockPrefix(name);
            if (bedrock != null) {
                player = Bukkit.getPlayerExact(bedrock);
            }
        }
        return player;
    }

    /** True if the player's name matches a typed tab-completion prefix, with or without the Bedrock prefix. */
    public static boolean matchesPrefix(String playerName, String typedLowerCase) {
        String lowered = playerName.toLowerCase(Locale.ROOT);
        if (lowered.startsWith(typedLowerCase)) {
            return true;
        }
        return isBedrockName(playerName) && lowered.substring(bedrockPrefix.length()).startsWith(typedLowerCase);
    }
}
