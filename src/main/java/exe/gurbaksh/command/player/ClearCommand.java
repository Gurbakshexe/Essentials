package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.TargetCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.Permissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;

/** /clear [player] - empties the inventory, including armour and the off hand. */
public final class ClearCommand extends TargetCommand {

    public ClearCommand(CommandContext context) {
        super(context, "clear", Permissions.CLEAR, Permissions.CLEAR_OTHERS);
    }

    @Override
    protected void run(CommandSender sender, Player target, boolean self) {
        PlayerInventory inventory = target.getInventory();
        // PlayerInventory.clear() also empties the armour slots and the off hand
        inventory.clear();
        reply(sender, target, self, Message.CLEARED, Message.CLEARED_OTHER);
    }
}
