package exe.gurbaksh.listener;

import exe.gurbaksh.config.Settings;
import exe.gurbaksh.manager.VanishManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;


/**
 * Makes sure vanished players do not reveal themselves through join, quit, death and
 * advancement messages (each one can be switched off in config.yml).
 */
public final class VanishListener implements Listener {

    private final VanishManager vanishManager;
    private final Settings settings;

    public VanishListener(VanishManager vanishManager, Settings settings) {
        this.vanishManager = vanishManager;
        this.settings = settings;
    }

    /** Restores vanish first, so every later join handler (ours and other plugins') already sees it. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoinRestore(PlayerJoinEvent event) {
        vanishManager.handleJoin(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (settings.vanish().hideJoinQuit() && vanishManager.isVanished(player)) {
            event.joinMessage(null);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (settings.vanish().hideJoinQuit() && vanishManager.isVanished(player)) {
            event.quitMessage(null);
        }
    }

    /** Forgets the runtime state last, so later quit handlers still know the player was vanished. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuitForget(PlayerQuitEvent event) {
        vanishManager.handleQuit(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        if (settings.vanish().hideDeath() && vanishManager.isVanished(event.getEntity())) {
            event.deathMessage(null);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        if (settings.vanish().hideAdvancements() && vanishManager.isVanished(event.getPlayer())) {
            event.message(null);
        }
    }
}
