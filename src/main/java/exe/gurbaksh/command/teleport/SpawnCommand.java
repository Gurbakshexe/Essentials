package exe.gurbaksh.command.teleport;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.SpawnManager;
import exe.gurbaksh.manager.StoredLocation;
import exe.gurbaksh.manager.TeleportService;
import exe.gurbaksh.util.Permissions;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Optional;

/** /spawn - teleports to the spawn set with /setspawn, after the countdown from config.yml. */
public final class SpawnCommand extends PlayerCommand {

    private final SpawnManager spawnManager;
    private final TeleportService teleports;

    public SpawnCommand(CommandContext context, SpawnManager spawnManager, TeleportService teleports) {
        super(context, "spawn", Permissions.SPAWN);
        this.spawnManager = spawnManager;
        this.teleports = teleports;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        Optional<StoredLocation> spawn = spawnManager.get();
        if (spawn.isEmpty()) {
            messages().send(player, Message.SPAWN_NOT_SET);
            return false;
        }
        Location destination = spawn.get().toLocation();
        if (destination == null) {
            messages().send(player, Message.TELEPORT_WORLD_MISSING);
            return false;
        }
        return teleports.begin(player, TeleportService.Kind.SPAWN, destination);
    }
}
