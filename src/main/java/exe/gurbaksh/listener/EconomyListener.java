package exe.gurbaksh.listener;

import exe.gurbaksh.economy.EconomyManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Creates the economy account of a player when they join (and keeps the stored name up to date).
 */
public final class EconomyListener implements Listener {

    private final EconomyManager economy;

    public EconomyListener(EconomyManager economy) {
        this.economy = economy;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        economy.accounts().getOrCreate(player.getUniqueId(), player.getName());
    }
}
