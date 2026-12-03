package exe.gurbaksh.listener;

import exe.gurbaksh.manager.FlyManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/**
 * Keeps flight active across joins, respawns, world changes and game mode changes.
 */
public final class FlyListener implements Listener {

    private final FlyManager flyManager;

    public FlyListener(FlyManager flyManager) {
        this.flyManager = flyManager;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        restore(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        restore(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        restore(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        // the event fires before the abilities are reset, so re-apply on the next tick
        restore(event.getPlayer());
    }

    private void restore(Player player) {
        if (flyManager.isEnabled(player)) {
            flyManager.apply(player);
            flyManager.applyLater(player);
        }
    }
}
