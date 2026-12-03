package exe.gurbaksh.listener;

import exe.gurbaksh.command.player.DisposalCommand;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;

/** Destroys whatever is left in a /disposal menu when it is closed. */
public final class DisposalListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder(false) instanceof DisposalCommand.Holder) {
            event.getInventory().clear();
        }
    }
}
