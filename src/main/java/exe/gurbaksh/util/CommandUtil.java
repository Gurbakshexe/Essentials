package exe.gurbaksh.util;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Shared helpers for command implementations.
 */
public final class CommandUtil {

    private CommandUtil() {
    }

    /** Operators can always use every command; everyone else needs the permission node. */
    public static boolean has(CommandSender sender, String permission) {
        return sender.isOp() || sender.hasPermission(permission);
    }

    /** Looks up an online player by exact name (case-insensitive; works for any name, including Bedrock names like ".Steve"), hiding players the sender cannot see. */
    public static Player findVisiblePlayer(CommandSender sender, String name) {
        Player target = Bukkit.getPlayerExact(name);
        if (target == null) {
            return null;
        }
        if (sender instanceof Player viewer && !viewer.canSee(target)) {
            return null;
        }
        return target;
    }

    /** Online player names starting with the given prefix, hiding players the sender cannot see. */
    public static List<String> onlinePlayerNames(CommandSender sender, String prefix) {
        String lowered = prefix.toLowerCase(Locale.ROOT);
        List<String> names = new ArrayList<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (sender instanceof Player viewer && !viewer.canSee(online)) {
                continue;
            }
            if (online.getName().toLowerCase(Locale.ROOT).startsWith(lowered)) {
                names.add(online.getName());
            }
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }
}
