package exe.gurbaksh.listener;

import exe.gurbaksh.manager.InvseeManager;
import exe.gurbaksh.util.InvseeLayout;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Protects the filler slots of the /invsee menu and tells the manager when the viewer edits it.
 */
public final class InvseeListener implements Listener {

    private final InvseeManager manager;

    public InvseeListener(InvseeManager manager) {
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player viewer) || !manager.isMenu(viewer, event.getInventory())) {
            return;
        }

        // a double click would collect every matching item, including the filler
        if (event.getAction() == InventoryAction.COLLECT_TO_CURSOR) {
            event.setCancelled(true);
            return;
        }

        // raw slots below the menu size are the menu itself, the rest is the viewer's own inventory
        int rawSlot = event.getRawSlot();
        if (rawSlot >= 0 && rawSlot < event.getInventory().getSize() && !InvseeLayout.isEditable(rawSlot)) {
            event.setCancelled(true);
            return;
        }
        // clicks that only change the viewer's own inventory must not write the menu to the target
        boolean touchesMenu = (rawSlot >= 0 && rawSlot < event.getInventory().getSize())
                || event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY;
        if (touchesMenu) {
            manager.markEdited(viewer);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player viewer) || !manager.isMenu(viewer, event.getInventory())) {
            return;
        }
        int menuSize = event.getInventory().getSize();
        boolean touchesMenu = false;
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < menuSize) {
                if (!InvseeLayout.isEditable(rawSlot)) {
                    event.setCancelled(true);
                    return;
                }
                touchesMenu = true;
            }
        }
        if (touchesMenu) {
            manager.markEdited(viewer);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent event) {
        HumanEntity closer = event.getPlayer();
        if (closer instanceof Player viewer) {
            manager.handleClose(viewer, event.getInventory());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        manager.handleQuit(event.getPlayer());
    }
}
