package exe.gurbaksh.command.teleport;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.WarpManager;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;

/** /delwarp &lt;name&gt; - removes a warp. */
public final class DelWarpCommand extends PlayerCommand {

    private final WarpManager warps;

    public DelWarpCommand(CommandContext context, WarpManager warps) {
        super(context, "delwarp", Permissions.DEL_WARP);
        this.warps = warps;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        if (args.length != 1) {
            sendUsage(player, "/" + label + " <name>");
            return false;
        }
        Optional<WarpManager.Warp> warp = warps.get(args[0]);
        if (warp.isEmpty() || !warps.delete(args[0])) {
            messages().send(player, Message.WARP_NOT_FOUND, "%warp%", args[0]);
            return false;
        }
        messages().send(player, Message.WARP_DELETED, "%warp%", warp.get().name());
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && CommandUtil.has(sender, Permissions.DEL_WARP)) {
            return warps.namesStartingWith(args[0]);
        }
        return List.of();
    }
}
