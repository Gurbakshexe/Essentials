package exe.gurbaksh.command.admin;

import exe.gurbaksh.command.base.BaseCommand;
import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Locale;
import java.util.logging.Level;

/** /essentials reload - reloads config.yml and messages.yml (and applies the changes). */
public final class EssentialsCommand extends BaseCommand {

    private static final String RELOAD = "reload";

    private final Runnable reloadAction;

    public EssentialsCommand(CommandContext context, Runnable reloadAction) {
        super(context);
        this.reloadAction = reloadAction;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!checkPermission(sender, Permissions.RELOAD)) {
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase(RELOAD)) {
            try {
                reloadAction.run();
            } catch (RuntimeException exception) {
                context.plugin().getLogger().log(Level.WARNING, "Reload failed", exception);
                messages().send(sender, Message.RELOAD_FAILED, "%error%", String.valueOf(exception.getMessage()));
                return true;
            }
            messages().send(sender, Message.RELOAD_SUCCESS);
        } else {
            sendUsage(sender, "/" + label + " " + RELOAD);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1
                && CommandUtil.has(sender, Permissions.RELOAD)
                && RELOAD.startsWith(args[0].toLowerCase(Locale.ROOT))) {
            return List.of(RELOAD);
        }
        return List.of();
    }
}
