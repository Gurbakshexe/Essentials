package exe.gurbaksh.command.admin;

import exe.gurbaksh.command.base.BaseCommand;
import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.CooldownManager;
import exe.gurbaksh.manager.InvseeManager;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/** /invsee &lt;player&gt; - view and edit another online player's inventory, armour and off hand. */
public final class InvseeCommand extends BaseCommand {

    private static final String COOLDOWN_KEY = "invsee";

    private final InvseeManager manager;

    public InvseeCommand(CommandContext context, InvseeManager manager) {
        super(context);
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player viewer = requirePlayer(sender);
        if (viewer == null || !checkPermission(viewer, Permissions.INVSEE)) {
            return true;
        }
        CooldownManager cooldowns = context.cooldowns();
        if (cooldowns.isBlocked(viewer, COOLDOWN_KEY)) {
            return true;
        }
        if (args.length != 1) {
            sendUsage(viewer, "/" + label + " <player>");
            return true;
        }

        Player target = CommandUtil.findVisiblePlayer(viewer, args[0]);
        if (target == null) {
            messages().send(viewer, Message.PLAYER_NOT_FOUND);
            return true;
        }
        if (target.getUniqueId().equals(viewer.getUniqueId())) {
            messages().send(viewer, Message.INVSEE_SELF);
            return true;
        }

        cooldowns.start(viewer, COOLDOWN_KEY);
        manager.open(viewer, target);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && CommandUtil.has(sender, Permissions.INVSEE)) {
            return CommandUtil.onlinePlayerNames(sender, args[0]);
        }
        return List.of();
    }
}
