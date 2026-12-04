package exe.gurbaksh.command.base;

import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Tasks;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Base for commands that act on yourself ({@code /cmd}) or on another online player
 * ({@code /cmd <player>}), such as /heal, /feed, /clear, /fly and /ping.
 *
 * <p>Handles permissions, tab completion, player lookup, Folia-safe thread hopping and the
 * cooldown. Subclasses only implement {@link #run}.</p>
 */
public abstract class TargetCommand extends BaseCommand {

    private final String cooldownKey;
    private final String selfPermission;
    private final String othersPermission;

    protected TargetCommand(CommandContext context, String cooldownKey, String selfPermission, String othersPermission) {
        super(context);
        this.cooldownKey = cooldownKey;
        this.selfPermission = selfPermission;
        this.othersPermission = othersPermission;
    }

    /**
     * Performs the action. Always invoked on the thread that owns the target player.
     *
     * @param sender who ran the command
     * @param target the player the action applies to
     * @param self   true if the sender is the target
     */
    protected abstract void run(CommandSender sender, Player target, boolean self);

    /**
     * Sends the "self" message to the target, and when someone else ran the command also
     * sends the "other" message (with the target's name) to the sender.
     */
    protected final void reply(CommandSender sender, Player target, boolean self, Message selfMessage, Message otherMessage) {
        if (!self) {
            messages().send(sender, otherMessage, "%player%", target.getName());
        }
        messages().send(target, selfMessage);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            Player player = requirePlayer(sender);
            if (player == null || !checkPermission(player, selfPermission) || isBlockedByCooldown(player)) {
                return true;
            }
            run(player, player, true);
            return true;
        }

        if (args.length > 1) {
            if (CommandUtil.has(sender, selfPermission) || CommandUtil.has(sender, othersPermission)) {
                sendUsage(sender, "/" + label + " [player]");
            } else {
                messages().send(sender, Message.NO_PERMISSION);
            }
            return true;
        }

        // resolve first so naming yourself (also as a Bedrock player without the prefix) only needs the self permission
        Player target = CommandUtil.findVisiblePlayer(sender, args[0]);
        boolean self = target != null && sender instanceof Player senderPlayer
                && senderPlayer.getUniqueId().equals(target.getUniqueId());
        if (!checkPermission(sender, self ? selfPermission : othersPermission)) {
            return true;
        }
        if (target == null) {
            messages().send(sender, Message.PLAYER_NOT_FOUND);
            return true;
        }
        if (sender instanceof Player senderPlayer && isBlockedByCooldown(senderPlayer)) {
            return true;
        }

        Tasks.runOnEntity(context.plugin(), target, () -> run(sender, target, self));
        return true;
    }

    /** Checks the cooldown and starts it when the command is allowed to run. */
    private boolean isBlockedByCooldown(Player player) {
        if (context.cooldowns().isBlocked(player, cooldownKey)) {
            return true;
        }
        context.cooldowns().start(player, cooldownKey);
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && CommandUtil.has(sender, othersPermission)) {
            return CommandUtil.onlinePlayerNames(sender, args[0]);
        }
        return List.of();
    }
}
