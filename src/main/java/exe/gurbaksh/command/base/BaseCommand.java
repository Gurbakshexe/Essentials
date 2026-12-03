package exe.gurbaksh.command.base;

import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Messages;
import exe.gurbaksh.util.CommandUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Root of all commands: shared services and the common checks.
 */
public abstract class BaseCommand implements TabExecutor {

    protected final CommandContext context;

    protected BaseCommand(CommandContext context) {
        this.context = context;
    }

    protected final Messages messages() {
        return context.messages();
    }

    /** Returns the sender as a player, or sends the players-only message and returns null. */
    protected final Player requirePlayer(CommandSender sender) {
        if (sender instanceof Player player) {
            return player;
        }
        messages().send(sender, Message.PLAYERS_ONLY);
        return null;
    }

    /** Checks the permission and sends the no-permission message when it is missing. */
    protected final boolean checkPermission(CommandSender sender, String permission) {
        if (CommandUtil.has(sender, permission)) {
            return true;
        }
        messages().send(sender, Message.NO_PERMISSION);
        return false;
    }

    protected final void sendUsage(CommandSender sender, String usage) {
        messages().send(sender, Message.USAGE, "%usage%", usage);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return List.of();
    }
}
