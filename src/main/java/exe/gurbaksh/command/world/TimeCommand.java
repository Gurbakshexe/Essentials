package exe.gurbaksh.command.world;

import exe.gurbaksh.command.base.BaseCommand;
import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /day and /night - the same as {@code /time set day} and {@code /time set night} in the world you are in
 * (the main world when run from the console).
 */
public final class TimeCommand extends BaseCommand {

    private final String cooldownKey;
    private final String permission;
    private final long time;
    private final Message message;

    public TimeCommand(CommandContext context, String cooldownKey, String permission, long time, Message message) {
        super(context);
        this.cooldownKey = cooldownKey;
        this.permission = permission;
        this.time = time;
        this.message = message;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!checkPermission(sender, permission)) {
            return true;
        }
        Player player = sender instanceof Player p ? p : null;
        if (player != null && context.cooldowns().isBlocked(player, cooldownKey)) {
            return true;
        }
        World world = player != null ? player.getWorld() : Bukkit.getWorlds().get(0);
        // world time belongs to the global region on Folia
        Tasks.runGlobal(context.plugin(), () -> world.setTime(time));
        messages().send(sender, message);
        if (player != null) {
            context.cooldowns().start(player, cooldownKey);
        }
        return true;
    }
}
