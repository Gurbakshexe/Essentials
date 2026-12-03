package exe.gurbaksh.command.teleport;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.SpawnManager;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;

/** /setspawn - sets the spawn to where you stand. */
public final class SetSpawnCommand extends PlayerCommand {

    private final SpawnManager spawnManager;

    public SetSpawnCommand(CommandContext context, SpawnManager spawnManager) {
        super(context, "setspawn", Permissions.SET_SPAWN);
        this.spawnManager = spawnManager;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        spawnManager.set(player.getLocation());
        messages().send(player, Message.SPAWN_SET);
        return true;
    }
}
