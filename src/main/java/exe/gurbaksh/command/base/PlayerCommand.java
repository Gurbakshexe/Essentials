package exe.gurbaksh.command.base;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Base for commands that only players can run and that need one permission.
 * Handles the console check, the permission check and the cooldown, so subclasses only
 * implement the action.
 */
public abstract class PlayerCommand extends BaseCommand {

    private final String cooldownKey;
    private final String permission;

    protected PlayerCommand(CommandContext context, String cooldownKey, String permission) {
        super(context);
        this.cooldownKey = cooldownKey;
        this.permission = permission;
    }

    /**
     * Runs the command. The sender is a player that holds the permission and is not on cooldown.
     *
     * @return true if the command did its job (this starts the cooldown), false if it failed
     */
    protected abstract boolean execute(Player player, String label, String[] args);

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player player = requirePlayer(sender);
        if (player == null || !checkPermission(player, permission)) {
            return true;
        }
        if (context.cooldowns().isBlocked(player, cooldownKey)) {
            return true;
        }
        if (execute(player, label, args)) {
            context.cooldowns().start(player, cooldownKey);
        }
        return true;
    }
}
