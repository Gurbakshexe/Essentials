package exe.gurbaksh.command.menu;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.MenuOpener;
import org.bukkit.entity.Player;

/**
 * /anvil, /craft, /grindstone, /smithingtable, /loom, /stonecutter and /cartographytable -
 * opens a virtual workstation menu.
 */
public final class MenuCommand extends PlayerCommand {

    private final MenuOpener.Menu menu;

    public MenuCommand(CommandContext context, String cooldownKey, MenuOpener.Menu menu, String permission) {
        super(context, cooldownKey, permission);
        this.menu = menu;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        if (MenuOpener.open(player, menu)) {
            return true;
        }
        messages().send(player, Message.MENU_FAILED);
        return false;
    }
}
