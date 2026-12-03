package exe.gurbaksh.listener;

import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.manager.TeleportService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Cancels a pending /spawn or /warp countdown when the player moves or gets hurt.
 */
public final class TeleportListener implements Listener {

    private final TeleportService teleports;
    private final Settings settings;

    public TeleportListener(TeleportService teleports, Settings settings) {
        this.teleports = teleports;
        this.settings = settings;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!teleports.hasPending() || !settings.teleport().cancelOnMove() || !event.hasChangedBlock()) {
            return;
        }
        Player player = event.getPlayer();
        if (teleports.isPending(player.getUniqueId()) && teleports.hasMoved(player)) {
            teleports.cancel(player, Message.TELEPORT_CANCELLED_MOVED);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!teleports.hasPending()
                || !settings.teleport().cancelOnDamage()
                || !(event.getEntity() instanceof Player player)
                || event.getFinalDamage() <= 0) {
            return;
        }
        teleports.cancel(player, Message.TELEPORT_CANCELLED_DAMAGE);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        teleports.forget(event.getPlayer().getUniqueId());
    }
}
