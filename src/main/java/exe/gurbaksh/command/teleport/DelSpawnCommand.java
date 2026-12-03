package exe.gurbaksh.command.teleport;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.SpawnManager;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;

/** /delspawn - removes the spawn. */
public final class DelSpawnCommand extends PlayerCommand {

    private final SpawnManager spawnManager;

    public DelSpawnCommand(CommandContext context, SpawnManager spawnManager) {
        super(context, "delspawn", Permissions.DEL_SPAWN);
        this.spawnManager = spawnManager;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        if (!spawnManager.delete()) {
            messages().send(player, Message.SPAWN_NOT_SET);
            return false;
        }
        messages().send(player, Message.SPAWN_DELETED);
        return true;
    }
}
