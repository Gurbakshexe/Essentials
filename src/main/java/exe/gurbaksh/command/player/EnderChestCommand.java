package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.manager.EnderChestManager;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;

/** /enderchest (/ec) - opens your ender chest anywhere (size set in config.yml). */
public final class EnderChestCommand extends PlayerCommand {

    private final EnderChestManager manager;

    public EnderChestCommand(CommandContext context, EnderChestManager manager) {
        super(context, "enderchest", Permissions.ENDER_CHEST);
        this.manager = manager;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        manager.open(player);
        return true;
    }
}
