package exe.gurbaksh.command.teleport;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.WarpManager;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;

/** /setwarp &lt;name&gt; - creates a warp where you stand (or moves an existing one). */
public final class SetWarpCommand extends PlayerCommand {

    private final WarpManager warps;

    public SetWarpCommand(CommandContext context, WarpManager warps) {
        super(context, "setwarp", Permissions.SET_WARP);
        this.warps = warps;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        if (args.length != 1) {
            sendUsage(player, "/" + label + " <name>");
            return false;
        }
        if (!WarpManager.isValidName(args[0])) {
            messages().send(player, Message.WARP_INVALID_NAME);
            return false;
        }
        warps.set(args[0], player.getLocation());
        messages().send(player, Message.WARP_SET, "%warp%", args[0]);
        return true;
    }
}
