package exe.gurbaksh.economy.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

/** One listener for every open {@link PayConfirmMenu}. */
public final class PayConfirmListener implements Listener {

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder(false) instanceof PayConfirmMenu menu)) {
            return;
        }
        // Nothing may be moved in or out of the screen, including shift-clicks from the player's inventory.
        event.setCancelled(true);
        if (event.getWhoClicked() instanceof Player player
                && menu.isViewer(player)
                && event.getClickedInventory() == event.getInventory()) {
            menu.click(event.getRawSlot());
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder(false) instanceof PayConfirmMenu) {
            event.setCancelled(true);
        }
    }
}
