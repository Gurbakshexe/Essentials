package exe.gurbaksh.listener;

import exe.gurbaksh.manager.EnderChestManager;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Lidded;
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

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Saves the /enderchest menu while it is used and when it is closed, and opens that same menu
 * (rows and title from config.yml and messages.yml) when a player right-clicks a placed ender chest.
 *
 * <p>Because the menu replaces the vanilla one, the chest's lid animation and sound are played here:
 * the lid opens for the first viewer and closes when the last viewer closes the menu.</p>
 */
public final class EnderChestListener implements Listener {

    private final EnderChestManager manager;
    /** Open chests by block position, with how many players are looking into each. */
    private final Map<Location, OpenChest> openChests = new ConcurrentHashMap<>();
    /** Which chest each player opened. */
    private final Map<UUID, Location> viewing = new ConcurrentHashMap<>();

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
        releaseLid(player); // a chest the player still had open
        manager.open(player);
        if (manager.isMenu(player, player.getOpenInventory().getTopInventory())) {
            openLid(player, block);
        }
    }

    private void openLid(Player player, Block block) {
        Location key = block.getLocation();
        openChests.compute(key, (location, chest) -> {
            if (chest == null) {
                if (!(block.getState() instanceof Lidded lidded)) {
                    return null;
                }
                lidded.open(); // shows the lid opening and plays the vanilla open sound
                chest = new OpenChest(lidded);
            }
            chest.viewers++;
            return chest;
        });
        if (openChests.containsKey(key)) {
            viewing.put(player.getUniqueId(), key);
        }
    }

    private void releaseLid(Player player) {
        Location key = viewing.remove(player.getUniqueId());
        if (key == null) {
            return;
        }
        openChests.computeIfPresent(key, (location, chest) -> {
            if (--chest.viewers > 0) {
                return chest;
            }
            if (location.getBlock().getType() == Material.ENDER_CHEST) {
                chest.lid.close(); // lid closes with the vanilla close sound
            }
            return null;
        });
    }

    private static final class OpenChest {
        private final Lidded lid;
        private int viewers;

        private OpenChest(Lidded lid) {
            this.lid = lid;
        }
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
            releaseLid(player); // also covers menus closed during plugin disable
            manager.handleClose(player, event.getInventory());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        releaseLid(event.getPlayer());
        manager.handleQuit(event.getPlayer());
    }
}
