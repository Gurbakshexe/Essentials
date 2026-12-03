package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.TargetCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.Permissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /ping [player] - shows latency. The other player is not notified. */
public final class PingCommand extends TargetCommand {

    public PingCommand(CommandContext context) {
        super(context, "ping", Permissions.PING, Permissions.PING_OTHERS);
    }

    @Override
    protected void run(CommandSender sender, Player target, boolean self) {
        String ping = String.valueOf(target.getPing());
        if (self) {
            messages().send(target, Message.PING, "%ping%", ping);
        } else {
            messages().send(sender, Message.PING_OTHER, "%player%", target.getName(), "%ping%", ping);
        }
    }
}
