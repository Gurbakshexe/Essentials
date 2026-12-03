package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/** /disposal (/trash) - opens a chest menu; everything in it is destroyed when it is closed. */
public final class DisposalCommand extends PlayerCommand {

    /** Marks the inventory as a disposal menu. */
    public static final class Holder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    public DisposalCommand(CommandContext context) {
        super(context, "disposal", Permissions.DISPOSAL);
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        Holder holder = new Holder();
        holder.inventory = Bukkit.createInventory(holder, context.settings().disposalRows() * 9,
                TextUtil.colorize(context.settings().disposalTitle()));
        player.openInventory(holder.inventory);
        return true;
    }
}
