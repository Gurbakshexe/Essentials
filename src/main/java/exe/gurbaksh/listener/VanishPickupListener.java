package exe.gurbaksh.listener;

import com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.manager.VanishManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPickupArrowEvent;

/**
 * Vanished players do not pick up arrows or experience orbs. These two events are version
 * dependent (one is Paper only, the other deprecated), so they live in their own listener that is
 * registered optionally: if a server version lacks one, only this feature is skipped.
 */
public final class VanishPickupListener implements Listener {

    private final VanishManager vanishManager;
    private final Settings settings;

    public VanishPickupListener(VanishManager vanishManager, Settings settings) {
        this.vanishManager = vanishManager;
        this.settings = settings;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onArrowPickup(PlayerPickupArrowEvent event) {
        if (vanishManager.hasVanished() && settings.vanish().preventItemPickup()
                && vanishManager.isVanished(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExperiencePickup(PlayerPickupExperienceEvent event) {
        if (vanishManager.hasVanished() && settings.vanish().preventExperiencePickup()
                && vanishManager.isVanished(event.getPlayer())) {
            event.setCancelled(true);
        }
    }
}
