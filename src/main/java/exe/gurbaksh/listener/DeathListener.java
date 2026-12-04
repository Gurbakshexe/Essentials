package exe.gurbaksh.listener;

import exe.gurbaksh.manager.DeathLocationManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Records where players die so that /back can return them there.
 */
public final class DeathListener implements Listener {

    private final DeathLocationManager deathLocations;

    public DeathListener(DeathLocationManager deathLocations) {
        this.deathLocations = deathLocations;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        deathLocations.set(player.getUniqueId(), player.getLocation());
    }
}
