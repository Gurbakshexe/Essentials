package exe.gurbaksh.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Fills in the placeholders of the chat format: %player%, %prefix% and %suffix% (Vault chat, when
 * available) and every other placeholder through PlaceholderAPI (for example %eternal_tags%).
 * Neither Vault nor PlaceholderAPI is required.
 */
public final class ChatPlaceholders {

    private ChatPlaceholders() {
    }

    /** Returns the format with everything but %chat% replaced and legacy section signs turned into '&'. */
    public static String apply(Player player, String format) {
        String text = format.replace("%player%", player.getName());
        if (text.contains("%prefix%") || text.contains("%suffix%")) {
            String[] affixes = vaultAffixes(player);
            text = text.replace("%prefix%", affixes[0]).replace("%suffix%", affixes[1]);
        }
        if (text.indexOf('%') >= 0 && Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                text = papi(player, text);
            } catch (LinkageError | RuntimeException ignored) {
                // PlaceholderAPI misbehaved: the raw placeholders stay in the text
            }
        }
        return text.replace('\u00A7', '&');
    }

    private static String papi(Player player, String text) {
        // "%chat%" is not a PlaceholderAPI placeholder and is left untouched
        return me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, text);
    }

    private static String[] vaultAffixes(Player player) {
        String[] result = {"", ""};
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return result;
        }
        try {
            var registration = Bukkit.getServicesManager().getRegistration(net.milkbowl.vault.chat.Chat.class);
            if (registration != null) {
                net.milkbowl.vault.chat.Chat chat = registration.getProvider();
                String prefix = chat.getPlayerPrefix(player);
                String suffix = chat.getPlayerSuffix(player);
                result[0] = prefix == null ? "" : prefix;
                result[1] = suffix == null ? "" : suffix;
            }
        } catch (LinkageError | RuntimeException ignored) {
            // no usable Vault chat provider
        }
        return result;
    }
}
