package exe.gurbaksh.listener;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.manager.VanishManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.Set;
import java.util.UUID;

/**
 * Removes vanished players from the server list: the online count and the hover sample.
 */
public final class VanishPingListener implements Listener {

    private final VanishManager vanishManager;
    private final Settings settings;

    public VanishPingListener(VanishManager vanishManager, Settings settings) {
        this.vanishManager = vanishManager;
        this.settings = settings;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPing(PaperServerListPingEvent event) {
        if (!settings.vanish().hideFromServerList() || !vanishManager.hasVanished()) {
            return;
        }
        Set<UUID> hidden = vanishManager.vanishedIds();
        if (hidden.isEmpty()) {
            return;
        }
        event.getListedPlayers().removeIf(info -> hidden.contains(info.id()));
        event.setNumPlayers(Math.max(0, event.getNumPlayers() - hidden.size()));
    }
}
