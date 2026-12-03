package exe.gurbaksh.command.teleport;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.TeleportService;
import exe.gurbaksh.manager.WarpManager;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;

/** /warp [name] - teleports to a warp after the countdown from config.yml; without a name it lists the warps. */
public final class WarpCommand extends PlayerCommand {

    private final WarpManager warps;
    private final TeleportService teleports;

    public WarpCommand(CommandContext context, WarpManager warps, TeleportService teleports) {
        super(context, "warp", Permissions.WARP);
        this.warps = warps;
        this.teleports = teleports;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        if (args.length == 0) {
            List<String> names = warps.names();
            if (names.isEmpty()) {
                messages().send(player, Message.WARP_NONE);
            } else {
                messages().send(player, Message.WARP_LIST, "%warps%", String.join(", ", names));
            }
            return false;
        }
        if (args.length > 1) {
            sendUsage(player, "/" + label + " <name>");
            return false;
        }

        Optional<WarpManager.Warp> warp = warps.get(args[0]);
        if (warp.isEmpty()) {
            messages().send(player, Message.WARP_NOT_FOUND, "%warp%", args[0]);
            return false;
        }
        Location destination = warp.get().location().toLocation();
        if (destination == null) {
            messages().send(player, Message.TELEPORT_WORLD_MISSING);
            return false;
        }
        return teleports.begin(player, TeleportService.Kind.WARP, destination, "%warp%", warp.get().name());
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && CommandUtil.has(sender, Permissions.WARP)) {
            return warps.namesStartingWith(args[0]);
        }
        return List.of();
    }
}
