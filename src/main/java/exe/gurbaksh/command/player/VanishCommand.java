package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.VanishManager;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;

/** /vanish (/v) - toggles vanish. */
public final class VanishCommand extends PlayerCommand {

    private final VanishManager vanishManager;

    public VanishCommand(CommandContext context, VanishManager vanishManager) {
        super(context, "vanish", Permissions.VANISH);
        this.vanishManager = vanishManager;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        boolean vanish = !vanishManager.isVanished(player);
        vanishManager.setVanished(player, vanish);
        messages().send(player, vanish ? Message.VANISHED : Message.VISIBLE);
        return true;
    }
}
