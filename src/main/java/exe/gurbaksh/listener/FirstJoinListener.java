package exe.gurbaksh.listener;

import exe.gurbaksh.config.Settings;
import exe.gurbaksh.manager.SpawnManager;
import exe.gurbaksh.manager.StoredLocation;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Optional;

/**
 * Teleports a player who joins the server for the very first time to the spawn set with /setspawn
 * (config.yml: first-join-spawn). Nothing happens while no spawn is set.
 */
public final class FirstJoinListener implements Listener {

    private final Settings settings;
    private final SpawnManager spawnManager;

    public FirstJoinListener(Settings settings, SpawnManager spawnManager) {
        this.settings = settings;
        this.spawnManager = spawnManager;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (player.hasPlayedBefore() || !settings.firstJoinSpawn()) {
            return;
        }
        Optional<StoredLocation> spawn = spawnManager.get();
        if (spawn.isEmpty()) {
            return;
        }
        Location destination = spawn.get().toLocation();
        if (destination != null) {
            player.teleportAsync(destination);
        }
    }
}
