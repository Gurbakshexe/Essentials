package exe.gurbaksh.listener;

import exe.gurbaksh.manager.EnderChestManager;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

/**
 * Saves the /enderchest menu while it is used and when it is closed, and opens that same menu
 * (rows and title from config.yml and messages.yml) when a player right-clicks a placed ender chest.
 */
public final class EnderChestListener implements Listener {

    private final EnderChestManager manager;

    public EnderChestListener(EnderChestManager manager) {
        this.manager = manager;
    }

    /** Right-clicking a placed ender chest opens the configured menu instead of the vanilla 3-row one. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.ENDER_CHEST) {
            return;
        }
        if (event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }
        // sneaking with something in a hand places a block instead of opening the chest
        if (player.isSneaking() && (!player.getInventory().getItemInMainHand().getType().isAir()
                || !player.getInventory().getItemInOffHand().getType().isAir())) {
            return;
        }
        // like vanilla, a solid block on top keeps the chest shut
        if (block.getRelative(0, 1, 0).getType().isOccluding()) {
            return;
        }
        event.setCancelled(true);
        manager.open(player);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player && manager.isMenu(player, event.getInventory())) {
            manager.scheduleSave(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player && manager.isMenu(player, event.getInventory())) {
            manager.scheduleSave(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent event) {
        HumanEntity closer = event.getPlayer();
        if (closer instanceof Player player) {
            manager.handleClose(player, event.getInventory());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        manager.handleQuit(event.getPlayer());
    }
}
