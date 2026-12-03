package exe.gurbaksh.listener;

import exe.gurbaksh.manager.CooldownManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Prevents the cooldown map from growing forever.
 */
public final class CooldownListener implements Listener {

    private final CooldownManager cooldowns;

    public CooldownListener(CooldownManager cooldowns) {
        this.cooldowns = cooldowns;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        cooldowns.cleanup(event.getPlayer().getUniqueId());
    }
}
