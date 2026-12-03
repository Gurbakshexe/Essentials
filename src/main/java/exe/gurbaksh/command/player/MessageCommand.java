package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.MessageManager;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * /message (/msg) &lt;player&gt; &lt;message&gt; - private message. Operators see every private message.
 * Colour codes typed by players are removed so nobody can fake formatting.
 */
public final class MessageCommand extends PlayerCommand {

    private static final Pattern COLOR_CODES = Pattern.compile("(?i)[&\u00A7](#[0-9a-f]{6}|[0-9a-fk-or])");

    private final MessageManager manager;

    public MessageCommand(CommandContext context, MessageManager manager) {
        super(context, "msg", Permissions.MSG);
        this.manager = manager;
    }

    @Override
    protected boolean execute(Player sender, String label, String[] args) {
        if (args.length < 2) {
            sendUsage(sender, "/" + label + " <player> <message>");
            return false;
        }
        Player target = CommandUtil.findVisiblePlayer(sender, args[0]);
        if (target == null) {
            // offline, never joined, or vanished: only online players can be messaged
            messages().send(sender, Message.PLAYER_NOT_FOUND);
            return false;
        }
        if (target.getUniqueId().equals(sender.getUniqueId())) {
            messages().send(sender, Message.MSG_SELF);
            return false;
        }
        if (manager.isDisabled(target.getUniqueId())) {
            messages().send(sender, Message.MSG_DISABLED, "%player%", target.getName());
            return false;
        }

        String text = COLOR_CODES.matcher(String.join(" ", args).substring(args[0].length()).trim()).replaceAll("");
        String senderName = sender.getName();
        String targetName = target.getName();

        messages().send(sender, Message.MSG_SENT, "%player%", targetName, "%message%", text);
        Tasks.runOnEntity(context.plugin(), target,
                () -> messages().send(target, Message.MSG_RECEIVED, "%player%", senderName, "%message%", text));
        for (Player spy : Bukkit.getOnlinePlayers()) {
            if (spy.isOp() && !spy.getUniqueId().equals(sender.getUniqueId()) && !spy.getUniqueId().equals(target.getUniqueId())) {
                Tasks.runOnEntity(context.plugin(), spy, () -> messages().send(spy, Message.MSG_SPY,
                        "%sender%", senderName, "%player%", targetName, "%message%", text));
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && CommandUtil.has(sender, Permissions.MSG)) {
            List<String> names = new ArrayList<>(CommandUtil.onlinePlayerNames(sender, args[0]));
            names.remove(sender.getName());
            return names;
        }
        return List.of();
    }
}
